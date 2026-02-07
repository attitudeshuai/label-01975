<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>通知公告</span></template>
      <el-table :data="notices" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'warning' : ''">{{ ['通知', '公告', '新闻'][row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewNotice(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="pageNum" :page-size="10" :total="total" layout="prev, pager, next" @current-change="fetchList" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="currentNotice?.title" width="600px">
      <div class="notice-meta">
        <el-tag size="small">{{ ['通知', '公告', '新闻'][currentNotice?.type] }}</el-tag>
        <span>发布时间: {{ currentNotice?.publishTime }}</span>
      </div>
      <div class="notice-content">{{ currentNotice?.content }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const notices = ref([])
const pageNum = ref(1)
const total = ref(0)
const dialogVisible = ref(false)
const currentNotice = ref(null)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/notice/list', { params: { pageNum: pageNum.value, pageSize: 10, status: 1 } })
    notices.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const viewNotice = async (row) => {
  const res = await request.get(`/notice/${row.id}`)
  currentNotice.value = res.data
  dialogVisible.value = true
}

onMounted(() => fetchList())
</script>

<style scoped>
.pagination-wrapper { margin-top: 20px; display: flex; justify-content: flex-end; }
.notice-meta { display: flex; gap: 20px; padding-bottom: 16px; border-bottom: 1px solid #ebeef5; margin-bottom: 16px; color: #909399; }
.notice-content { line-height: 1.8; white-space: pre-wrap; }
</style>
