<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header><span>我的信息</span></template>
      <el-descriptions :column="2" border v-if="studentInfo">
        <el-descriptions-item label="学号">{{ studentInfo.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ studentInfo.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ studentInfo.gender === 1 ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ studentInfo.birthDate }}</el-descriptions-item>
        <el-descriptions-item label="民族">{{ studentInfo.nation }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ studentInfo.className }}</el-descriptions-item>
        <el-descriptions-item label="入学日期">{{ studentInfo.enrollDate }}</el-descriptions-item>
        <el-descriptions-item label="班主任">{{ studentInfo.teacherName || '暂无' }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="加载中..." />
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const studentInfo = computed(() => userStore.studentInfo)
</script>
