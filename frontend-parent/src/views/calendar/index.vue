<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>校历查询</span>
          <el-select v-model="selectedSemester" placeholder="选择学期" style="width: 200px" @change="fetchCalendar">
            <el-option label="2025-2026学年第一学期" value="2025-2026-1" />
            <el-option label="2025-2026学年第二学期" value="2025-2026-2" />
          </el-select>
        </div>
      </template>
      
      <el-timeline v-if="calendarItems.length">
        <el-timeline-item v-for="item in calendarItems" :key="item.id" :timestamp="item.eventDate" placement="top" :type="getEventType(item.eventType)">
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

const selectedSemester = ref('2025-2026-1')
const calendarItems = ref([])

const getEventType = (type) => ['primary', 'warning', 'success', 'danger', 'info'][type] || 'info'

const fetchCalendar = async () => {
  const res = await request.get('/calendar/list', { params: { semester: selectedSemester.value } })
  calendarItems.value = res.data
}

onMounted(() => fetchCalendar())
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
h4 { margin: 0 0 8px; }
p { margin: 0 0 8px; color: #606266; }
</style>
