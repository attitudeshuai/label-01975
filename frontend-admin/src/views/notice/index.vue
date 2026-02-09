<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>通知公告</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 发布公告
          </el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="标题">
            <el-input v-model="searchForm.title" placeholder="请输入标题" clearable @keyup.enter="fetchList" />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.type" placeholder="全部类型" clearable>
              <el-option label="通知" :value="0" />
              <el-option label="公告" :value="1" />
              <el-option label="新闻" :value="2" />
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
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" min-width="100" />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" min-width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="0">通知</el-radio>
            <el-radio :value="1">公告</el-radio>
            <el-radio :value="2">新闻</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm(0)" :loading="submitLoading">保存草稿</el-button>
        <el-button type="success" @click="submitForm(1)" :loading="submitLoading">保存并发布</el-button>
      </template>
    </el-dialog>

    <!-- 查看对话框 -->
    <el-dialog v-model="viewDialogVisible" :title="viewNotice?.title" width="700px">
      <div class="notice-meta">
        <span><el-tag :type="getTypeColor(viewNotice?.type)" size="small">{{ getTypeName(viewNotice?.type) }}</el-tag></span>
        <span>发布人：{{ viewNotice?.publisherName }}</span>
        <span>发布时间：{{ viewNotice?.publishTime }}</span>
      </div>
      <div class="notice-content">{{ viewNotice?.content }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getNoticeList, createNotice, updateNotice, deleteNotice, publishNotice, getNoticeById } from '@/api/notice'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const viewNotice = ref(null)

const searchForm = ref({
  title: '',
  type: null,
  status: null
})

const pagination = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = ref({})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const getTypeColor = (type) => {
  const colors = ['', 'warning', 'success']
  return colors[type] || ''
}

const getTypeName = (type) => {
  const names = ['通知', '公告', '新闻']
  return names[type] || ''
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getNoticeList({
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
  searchForm.value = { title: '', type: null, status: null }
  pagination.value.pageNum = 1
  fetchList()
}

const handleAdd = () => {
  dialogTitle.value = '发布公告'
  form.value = { type: 0 }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑公告'
  form.value = { ...row }
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleView = async (row) => {
  const res = await getNoticeById(row.id)
  viewNotice.value = res.data
  viewDialogVisible.value = true
}

const handlePublish = (row) => {
  ElMessageBox.confirm(`确定要发布公告"${row.title}"吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await publishNotice(row.id)
    ElMessage.success('发布成功')
    fetchList()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除公告"${row.title}"吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteNotice(row.id)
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
      await updateNotice(form.value.id, data)
      if (publishStatus === 1 && form.value.status !== 1) {
        await publishNotice(form.value.id)
      }
    } else {
      await createNotice(data)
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

.notice-meta {
  display: flex;
  gap: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 16px;
  color: #909399;
  font-size: 14px;
}

.notice-content {
  line-height: 1.8;
  white-space: pre-wrap;
  color: #606266;
}
</style>
