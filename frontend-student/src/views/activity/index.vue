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
        <el-table-column prop="location" label="地点" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="['info', 'success', 'primary'][row.status]">{{ ['未开始', '进行中', '已结束'][row.status] }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const activities = ref([])

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/activity/list', { params: { pageNum: 1, pageSize: 20 } })
    activities.value = res.data.records
  } finally {
    loading.value = false
  }
}

onMounted(() => fetchList())
</script>
