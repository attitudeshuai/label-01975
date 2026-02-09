<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>校历管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增事件
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="学期">
            <el-input v-model="searchForm.semester" placeholder="如：2025-2026-1" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item label="事件类型">
            <el-select v-model="searchForm.eventType" placeholder="全部类型" clearable>
              <el-option label="开学/放假" :value="0" />
              <el-option label="考试" :value="1" />
              <el-option label="节假日" :value="2" />
              <el-option label="活动" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="title" label="事件名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="eventType" label="事件类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.eventType)">{{ getTypeName(row.eventType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="eventDate" label="事件日期" min-width="120" />
        <el-table-column prop="semester" label="所属学期" min-width="120" />
        <el-table-column prop="description" label="事件描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="事件名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入事件名称" />
        </el-form-item>
        <el-form-item label="事件类型" prop="eventType">
          <el-radio-group v-model="form.eventType">
            <el-radio :value="0">开学/放假</el-radio>
            <el-radio :value="1">考试</el-radio>
            <el-radio :value="2">节假日</el-radio>
            <el-radio :value="3">活动</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="事件日期" prop="eventDate">
              <el-date-picker v-model="form.eventDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属学期" prop="semester">
              <el-input v-model="form.semester" placeholder="如：2025-2026-1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="事件描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入事件描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getCalendarList, createCalendar, updateCalendar, deleteCalendar } from '@/api/calendar'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const searchForm = ref({
  semester: '',
  eventType: null
})

const pagination = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = ref({})

const rules = {
  title: [{ required: true, message: '请输入事件名称', trigger: 'blur' }],
  eventType: [{ required: true, message: '请选择事件类型', trigger: 'change' }],
  eventDate: [{ required: true, message: '请选择事件日期', trigger: 'change' }],
  semester: [{ required: true, message: '请输入所属学期', trigger: 'blur' }]
}

const getTypeColor = (type) => {
  const colors = ['primary', 'danger', 'warning', 'success']
  return colors[type] || ''
}

const getTypeName = (type) => {
  const names = ['开学/放假', '考试', '节假日', '活动']
  return names[type] || ''
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getCalendarList({
      pageNum: pagination.value.pageNum,
      pageSize: pagination.value.pageSize,
      ...searchForm.value
    })
    tableData.value = res.data.records
    pagination.value.total = res.data.total
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = { semester: '', eventType: null }
  pagination.value.pageNum = 1
  fetchList()
}

const handleAdd = () => {
  dialogTitle.value = '新增事件'
  form.value = { eventType: 0, semester: '2025-2026-1' }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑事件'
  form.value = { ...row }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除事件"${row.title}"吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteCalendar(row.id)
    ElMessage.success('删除成功')
    fetchList()
  })
}

const submitForm = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.value.id) {
      await updateCalendar(form.value.id, form.value)
    } else {
      await createCalendar(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.page-container {
  padding: 16px;
  height: 100%;
  
  .page-card {
    height: 100%;
    
    :deep(.el-card__body) {
      display: flex;
      flex-direction: column;
    }
  }
  
  .el-table {
    flex: 1;
  }
}
</style>
