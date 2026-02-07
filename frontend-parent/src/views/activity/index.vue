<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>校园活动</span></template>
      <el-table :data="activities" v-loading="loading" stripe>
        <el-table-column prop="title" label="活动名称" min-width="200" />
        <el-table-column prop="activityType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ ['文艺', '体育', '学术', '社会实践', '其他'][row.activityType] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="150" />
        <el-table-column prop="endTime" label="结束时间" width="150" />
        <el-table-column prop="location" label="地点" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="['info', 'success', 'primary'][row.status]">{{ ['未开始', '进行中', '已结束'][row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewActivity(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="pageNum" :page-size="10" :total="total" layout="prev, pager, next" @current-change="fetchList" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="currentActivity?.title" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="活动类型">{{ ['文艺', '体育', '学术', '社会实践', '其他'][currentActivity?.activityType] }}</el-descriptions-item>
        <el-descriptions-item label="活动地点">{{ currentActivity?.location }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentActivity?.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentActivity?.endTime }}</el-descriptions-item>
        <el-descriptions-item label="活动内容" :span="2">{{ currentActivity?.content }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const activities = ref([])
const pageNum = ref(1)
const total = ref(0)
const dialogVisible = ref(false)
const currentActivity = ref(null)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/activity/list', { params: { pageNum: pageNum.value, pageSize: 10, status: null } })
    activities.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const viewActivity = (row) => {
  currentActivity.value = row
  dialogVisible.value = true
}

onMounted(() => fetchList())
</script>

<style scoped>
.pagination-wrapper { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
