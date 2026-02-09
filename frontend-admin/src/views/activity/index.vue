<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>校园活动</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增活动
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="活动标题">
            <el-input v-model="searchForm.title" placeholder="请输入标题" clearable @keyup.enter="fetchList" />
          </el-form-item>
          <el-form-item label="活动类型">
            <el-select v-model="searchForm.activityType" placeholder="全部类型" clearable>
              <el-option label="文体活动" :value="0" />
              <el-option label="学术活动" :value="1" />
              <el-option label="社会实践" :value="2" />
              <el-option label="其他" :value="3" />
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
        <el-table-column prop="title" label="活动标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="activityType" label="活动类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.activityType)">{{ getTypeName(row.activityType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="活动地点" min-width="120" />
        <el-table-column prop="startTime" label="开始时间" min-width="160" />
        <el-table-column prop="endTime" label="结束时间" min-width="160" />
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0" link type="success" @click="handlePublish(row)">发布</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动类型" prop="activityType">
          <el-radio-group v-model="form.activityType">
            <el-radio :value="0">文体活动</el-radio>
            <el-radio :value="1">学术活动</el-radio>
            <el-radio :value="2">社会实践</el-radio>
            <el-radio :value="3">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="活动内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入活动内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm(0)" :loading="submitLoading">保存草稿</el-button>
        <el-button type="success" @click="submitForm(1)" :loading="submitLoading">保存并发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getActivityList, createActivity, updateActivity, deleteActivity, publishActivity } from '@/api/activity'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const searchForm = ref({
  title: '',
  activityType: null
})

const pagination = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = ref({})

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  activityType: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  content: [{ required: true, message: '请输入活动内容', trigger: 'blur' }]
}

const getTypeColor = (type) => {
  const colors = ['primary', 'success', 'warning', 'info']
  return colors[type] || ''
}

const getTypeName = (type) => {
  const names = ['文体活动', '学术活动', '社会实践', '其他']
  return names[type] || ''
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getActivityList({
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
  searchForm.value = { title: '', activityType: null }
  pagination.value.pageNum = 1
  fetchList()
}

const handleAdd = () => {
  dialogTitle.value = '新增活动'
  form.value = { activityType: 0 }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑活动'
  form.value = { ...row }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handlePublish = (row) => {
  ElMessageBox.confirm(`确定要发布活动"${row.title}"吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await publishActivity(row.id)
    ElMessage.success('发布成功')
    fetchList()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除活动"${row.title}"吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteActivity(row.id)
    ElMessage.success('删除成功')
    fetchList()
  })
}

const submitForm = async (publishStatus) => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const data = { ...form.value }
    if (publishStatus === 1) {
      data.status = 1
    }
    
    if (form.value.id) {
      await updateActivity(form.value.id, data)
      if (publishStatus === 1 && form.value.status !== 1) {
        await publishActivity(form.value.id)
      }
    } else {
      await createActivity(data)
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
