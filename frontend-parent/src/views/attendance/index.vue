<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>考勤记录</span></template>
      <div class="search-form">
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" @change="fetchList" />
      </div>
      <el-table :data="attendances" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="attendanceDate" label="日期" min-width="120" />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" />
        <el-table-column prop="createTime" label="记录时间" min-width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const loading = ref(false)
const attendances = ref([])
const dateRange = ref([])

const getStatusType = (s) => ['success', 'warning', 'info', 'primary', 'danger'][s] || ''
const getStatusName = (s) => ['出勤', '迟到', '早退', '请假', '旷课'][s] || ''

const fetchList = async () => {
  if (!userStore.studentInfo?.id) return
  loading.value = true
  try {
    const params = { studentId: userStore.studentInfo.id, pageNum: 1, pageSize: 50 }
    if (dateRange.value?.length) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await request.get('/attendance/list', { params })
    attendances.value = res.data.records
  } finally {
    loading.value = false
  }
}

onMounted(() => fetchList())
</script>

<style scoped>
.search-form { margin-bottom: 20px; }
</style>
