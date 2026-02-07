<template>
  <div class="home-container">
    <!-- 学生信息卡片 -->
    <el-card class="student-card">
      <div class="student-info">
        <el-avatar :size="80" class="student-avatar">{{ studentInfo?.name?.charAt(0) || 'S' }}</el-avatar>
        <div class="student-detail">
          <h2>{{ studentInfo?.name || '加载中...' }}</h2>
          <p><el-tag>{{ studentInfo?.className }}</el-tag> <span>学号: {{ studentInfo?.studentNo }}</span></p>
          <p>班主任: {{ studentInfo?.teacherName || '暂无' }}</p>
        </div>
      </div>
    </el-card>

    <!-- 快捷功能 -->
    <el-row :gutter="20" class="quick-cards">
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/score')">
          <el-icon class="card-icon" style="color: #409eff"><DataLine /></el-icon>
          <p>成绩查询</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/attendance')">
          <el-icon class="card-icon" style="color: #67c23a"><Clock /></el-icon>
          <p>考勤记录</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/schedule')">
          <el-icon class="card-icon" style="color: #e6a23c"><Calendar /></el-icon>
          <p>课表查询</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/notice')">
          <el-icon class="card-icon" style="color: #f56c6c"><Bell /></el-icon>
          <p>通知公告</p>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新公告 -->
    <el-card class="notice-card">
      <template #header>
        <div class="card-header">
          <span><el-icon><Bell /></el-icon> 最新通知</span>
          <el-button link type="primary" @click="$router.push('/notice')">更多</el-button>
        </div>
      </template>
      <div class="notice-list">
        <div v-for="item in notices" :key="item.id" class="notice-item">
          <el-tag size="small" :type="item.type === 1 ? 'warning' : ''">{{ item.type === 0 ? '通知' : '公告' }}</el-tag>
          <span class="notice-title">{{ item.title }}</span>
          <span class="notice-time">{{ formatDate(item.publishTime) }}</span>
        </div>
        <el-empty v-if="notices.length === 0" description="暂无通知" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import dayjs from 'dayjs'

const userStore = useUserStore()
const studentInfo = computed(() => userStore.studentInfo)
const notices = ref([])

const fetchNotices = async () => {
  const res = await request.get('/notice/list', { params: { pageNum: 1, pageSize: 5, status: 1 } })
  notices.value = res.data.records
}

const formatDate = (date) => date ? dayjs(date).format('MM-DD HH:mm') : ''

onMounted(() => {
  fetchNotices()
})
</script>

<style lang="scss" scoped>
.home-container { padding: 20px; }

.student-card {
  margin-bottom: 20px;
  .student-info {
    display: flex;
    align-items: center;
    .student-avatar { background: linear-gradient(135deg, #67c23a, #5daf34); color: #fff; font-size: 32px; }
    .student-detail {
      margin-left: 20px;
      h2 { margin: 0 0 8px; font-size: 24px; }
      p { margin: 4px 0; color: #606266; span { margin-left: 12px; } }
    }
  }
}

.quick-cards { margin-bottom: 20px; }

.quick-card {
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
  &:hover { transform: translateY(-4px); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
  .card-icon { font-size: 40px; margin-bottom: 12px; }
  p { margin: 0; font-size: 14px; color: #606266; }
}

.notice-card {
  .card-header { display: flex; justify-content: space-between; align-items: center; span { display: flex; align-items: center; gap: 8px; } }
  .notice-item {
    display: flex;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    &:last-child { border-bottom: none; }
    .notice-title { flex: 1; margin: 0 12px; }
    .notice-time { color: #909399; font-size: 12px; }
  }
}
</style>
