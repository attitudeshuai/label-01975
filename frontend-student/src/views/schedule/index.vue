<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>我的课表</span></template>
      <div class="schedule-table" v-if="scheduleList.length">
        <table class="timetable">
          <thead>
            <tr>
              <th width="80">节次</th>
              <th v-for="day in weekDays" :key="day.value">{{ day.label }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="section in 8" :key="section">
              <td class="section-cell">
                <div class="section-no">第{{ section }}节</div>
                <div class="section-time">{{ getSectionTime(section) }}</div>
              </td>
              <td v-for="day in weekDays" :key="day.value" class="course-cell">
                <div v-if="getScheduleItem(day.value, section)" class="course-item">
                  <div class="course-name">{{ getScheduleItem(day.value, section).courseName }}</div>
                  <div class="teacher-name">{{ getScheduleItem(day.value, section).teacherName }}</div>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <el-empty v-else description="暂无课表信息" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const scheduleList = ref([])
const weekDays = [
  { value: 1, label: '星期一' },
  { value: 2, label: '星期二' },
  { value: 3, label: '星期三' },
  { value: 4, label: '星期四' },
  { value: 5, label: '星期五' }
]

const getSectionTime = (s) => ['08:00-08:40', '08:50-09:30', '09:50-10:30', '10:40-11:20', '14:00-14:40', '14:50-15:30', '15:50-16:30', '16:40-17:20'][s - 1] || ''
const getScheduleItem = (weekDay, section) => scheduleList.value.find(item => item.weekDay === weekDay && item.section === section)

const fetchSchedule = async () => {
  if (!userStore.studentInfo?.classId) return
  const res = await request.get(`/schedule/class/${userStore.studentInfo.classId}`)
  scheduleList.value = res.data
}

onMounted(() => fetchSchedule())
</script>

<style lang="scss" scoped>
.timetable {
  width: 100%;
  border-collapse: collapse;
  th, td { border: 1px solid #ebeef5; padding: 12px; text-align: center; }
  th { background: #f5f7fa; font-weight: 500; }
  .section-cell { background: #fafafa; .section-no { font-weight: 500; } .section-time { font-size: 12px; color: #909399; } }
  .course-cell { height: 80px; .course-item { .course-name { font-weight: 500; color: #e6a23c; } .teacher-name { font-size: 12px; color: #909399; } } }
}
</style>
