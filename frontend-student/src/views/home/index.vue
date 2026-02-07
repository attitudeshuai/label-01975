<template>
  <div class="home-container">
    <el-card class="welcome-card">
      <div class="welcome-content">
        <el-avatar :size="80" class="student-avatar">{{ studentInfo?.name?.charAt(0) || 'S' }}</el-avatar>
        <div class="welcome-text">
          <h2>欢迎回来，{{ studentInfo?.name || '同学' }}！</h2>
          <p><el-tag>{{ studentInfo?.className }}</el-tag> <span>学号: {{ studentInfo?.studentNo }}</span></p>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="quick-cards">
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/score')">
          <el-icon class="card-icon" style="color: #409eff"><DataLine /></el-icon>
          <p>我的成绩</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/schedule')">
          <el-icon class="card-icon" style="color: #67c23a"><Calendar /></el-icon>
          <p>我的课表</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/attendance')">
          <el-icon class="card-icon" style="color: #e6a23c"><Clock /></el-icon>
          <p>考勤记录</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="quick-card" @click="$router.push('/activity')">
          <el-icon class="card-icon" style="color: #f56c6c"><Flag /></el-icon>
          <p>校园活动</p>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header><span><el-icon><Bell /></el-icon> 最新通知</span></template>
          <div class="notice-list">
            <div v-for="item in notices" :key="item.id" class="notice-item">
              <span class="notice-title">{{ item.title }}</span>
              <span class="notice-time">{{ formatDate(item.publishTime) }}</span>
            </div>
            <el-empty v-if="notices.length === 0" description="暂无通知" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span><el-icon><Flag /></el-icon> 近期活动</span></template>
          <div class="notice-list">
            <div v-for="item in activities" :key="item.id" class="notice-item">
              <span class="notice-title">{{ item.title }}</span>
              <el-tag size="small" :type="['info', 'success'][item.status]">{{ ['未开始', '进行中'][item.status] }}</el-tag>
            </div>
            <el-empty v-if="activities.length === 0" description="暂无活动" />
          </div>
        </el-card>
      </el-col>
    </el-row>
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
const activities = ref([])

const formatDate = (date) => date ? dayjs(date).format('MM-DD') : ''

onMounted(async () => {
  const [noticeRes, activityRes] = await Promise.all([
    request.get('/notice/list', { params: { pageNum: 1, pageSize: 5, status: 1 } }),
    request.get('/activity/list', { params: { pageNum: 1, pageSize: 5 } })
  ])
  notices.value = noticeRes.data.records
  activities.value = activityRes.data.records
})
</script>

<style lang="scss" scoped>
.home-container { padding: 20px; }

.welcome-card {
  margin-bottom: 20px;
  background: linear-gradient(135deg, #e6a23c, #d69c38);
  .welcome-content {
    display: flex;
    align-items: center;
    color: #fff;
    .student-avatar { background: rgba(255,255,255,0.2); color: #fff; font-size: 32px; }
    .welcome-text {
      margin-left: 20px;
      h2 { margin: 0 0 8px; }
      p { margin: 0; span { margin-left: 12px; } }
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

.notice-list {
  .notice-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;
    &:last-child { border-bottom: none; }
    .notice-title { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .notice-time { color: #909399; font-size: 12px; margin-left: 12px; }
  }
}
</style>
