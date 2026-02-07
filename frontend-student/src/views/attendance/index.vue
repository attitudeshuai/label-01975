<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>考勤记录</span></template>
      <el-table :data="attendances" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="attendanceDate" label="日期" min-width="120" />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="['success', 'warning', 'info', 'primary', 'danger'][row.status]">
              {{ ['出勤', '迟到', '早退', '请假', '旷课'][row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" />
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

const fetchList = async () => {
  if (!userStore.studentInfo?.id) return
  loading.value = true
  try {
    const res = await request.get('/attendance/list', { params: { studentId: userStore.studentInfo.id, pageNum: 1, pageSize: 50 } })
    attendances.value = res.data.records
  } finally {
    loading.value = false
  }
}

onMounted(() => fetchList())
</script>
