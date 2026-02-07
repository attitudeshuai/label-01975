<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>校历</span></template>
      <el-timeline v-if="calendarItems.length">
        <el-timeline-item v-for="item in calendarItems" :key="item.id" :timestamp="item.eventDate" placement="top" :type="['primary', 'warning', 'success', 'danger', 'info'][item.eventType]">
          <el-card>
            <h4>{{ item.title }}</h4>
            <p>{{ item.description }}</p>
            <el-tag size="small">{{ ['教学', '考试', '放假', '活动', '其他'][item.eventType] }}</el-tag>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无校历信息" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const calendarItems = ref([])

const fetchCalendar = async () => {
  const res = await request.get('/calendar/list', { params: { semester: '2025-2026-1' } })
  calendarItems.value = res.data
}

onMounted(() => fetchCalendar())
</script>

<style scoped>
h4 { margin: 0 0 8px; }
p { margin: 0 0 8px; color: #606266; }
</style>
