<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>成绩查询</span></template>
      <el-table :data="scores" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="examType" label="考试类型" min-width="120" />
        <el-table-column prop="score" label="成绩" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getScoreType(row.score)">{{ row.score }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="semester" label="学期" min-width="150" />
        <el-table-column prop="createTime" label="录入时间" min-width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const loading = ref(false)
const scores = ref([])

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 60) return 'primary'
  return 'danger'
}

const fetchScores = async () => {
  if (!userStore.studentInfo?.id) return
  loading.value = true
  try {
    const res = await request.get(`/score/student/${userStore.studentInfo.id}`)
    scores.value = res.data
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchScores()
})
</script>
