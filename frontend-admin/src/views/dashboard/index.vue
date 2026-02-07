<template>
  <div class="dashboard">
    <!-- 欢迎卡片 -->
    <div class="welcome-card">
      <div class="welcome-content">
        <h2>欢迎回来，{{ userStore.userInfo?.realName || '用户' }}！</h2>
        <p>{{ currentDate }}</p>
      </div>
      <img src="@/assets/welcome.svg" alt="welcome" class="welcome-img" />
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card stat-student">
          <div class="stat-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.studentCount }}</p>
            <p class="stat-label">学生总数</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-teacher">
          <div class="stat-icon">
            <el-icon><Avatar /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.teacherCount }}</p>
            <p class="stat-label">教师总数</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-class">
          <div class="stat-icon">
            <el-icon><School /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.classCount }}</p>
            <p class="stat-label">班级总数</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-course">
          <div class="stat-icon">
            <el-icon><Reading /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.courseCount }}</p>
            <p class="stat-label">课程总数</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <!-- 最新公告 -->
      <el-col :span="12">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><Bell /></el-icon> 最新公告</span>
              <el-button link type="primary" @click="$router.push('/notice')">更多</el-button>
            </div>
          </template>
          <div class="notice-list">
            <div v-for="item in notices" :key="item.id" class="notice-item">
              <el-tag :type="getNoticeType(item.type)" size="small">
                {{ getNoticeTypeName(item.type) }}
              </el-tag>
              <span class="notice-title">{{ item.title }}</span>
              <span class="notice-time">{{ formatDate(item.publishTime) }}</span>
            </div>
            <el-empty v-if="notices.length === 0" description="暂无公告" />
          </div>
        </el-card>
      </el-col>

      <!-- 快捷入口 -->
      <el-col :span="12">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><Grid /></el-icon> 快捷入口</span>
            </div>
          </template>
          <div class="quick-links">
            <div class="quick-link" @click="$router.push('/student')">
              <div class="link-icon" style="background: linear-gradient(135deg, #409eff, #2d6dbd)">
                <el-icon><User /></el-icon>
              </div>
              <span>学生管理</span>
            </div>
            <div class="quick-link" @click="$router.push('/teacher')">
              <div class="link-icon" style="background: linear-gradient(135deg, #67c23a, #5daf34)">
                <el-icon><Avatar /></el-icon>
              </div>
              <span>教师管理</span>
            </div>
            <div class="quick-link" @click="$router.push('/score')">
              <div class="link-icon" style="background: linear-gradient(135deg, #e6a23c, #d69c38)">
                <el-icon><DataLine /></el-icon>
              </div>
              <span>成绩管理</span>
            </div>
            <div class="quick-link" @click="$router.push('/attendance')">
              <div class="link-icon" style="background: linear-gradient(135deg, #f56c6c, #e45656)">
                <el-icon><Clock /></el-icon>
              </div>
              <span>考勤管理</span>
            </div>
            <div class="quick-link" @click="$router.push('/schedule')">
              <div class="link-icon" style="background: linear-gradient(135deg, #909399, #7d7d7d)">
                <el-icon><Calendar /></el-icon>
              </div>
              <span>课表查询</span>
            </div>
            <div class="quick-link" @click="$router.push('/notice')">
              <div class="link-icon" style="background: linear-gradient(135deg, #b37feb, #9c64e0)">
                <el-icon><Bell /></el-icon>
              </div>
              <span>发布公告</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { getStudentList } from '@/api/student'
import { getTeacherList } from '@/api/teacher'
import { getClassList } from '@/api/class'
import { getCourseList } from '@/api/course'
import { getNoticeList } from '@/api/notice'
import dayjs from 'dayjs'

const userStore = useUserStore()

const currentDate = computed(() => {
  return dayjs().format('YYYY年MM月DD日 dddd')
})

const stats = ref({
  studentCount: 0,
  teacherCount: 0,
  classCount: 0,
  courseCount: 0
})

const notices = ref([])

const fetchStats = async () => {
  const [studentRes, teacherRes, classRes, courseRes] = await Promise.all([
    getStudentList({ pageNum: 1, pageSize: 1 }),
    getTeacherList({ pageNum: 1, pageSize: 1 }),
    getClassList({ pageNum: 1, pageSize: 1 }),
    getCourseList({ pageNum: 1, pageSize: 1 })
  ])
  stats.value = {
    studentCount: studentRes.data.total,
    teacherCount: teacherRes.data.total,
    classCount: classRes.data.total,
    courseCount: courseRes.data.total
  }
}

const fetchNotices = async () => {
  const res = await getNoticeList({ pageNum: 1, pageSize: 5, status: 1 })
  notices.value = res.data.records
}

const getNoticeType = (type) => {
  const types = ['', 'warning', 'success']
  return types[type] || ''
}

const getNoticeTypeName = (type) => {
  const names = ['通知', '公告', '新闻']
  return names[type] || '通知'
}

const formatDate = (date) => {
  return date ? dayjs(date).format('MM-DD') : ''
}

onMounted(() => {
  fetchStats()
  fetchNotices()
})
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 20px;
}

.welcome-card {
  background: linear-gradient(135deg, #409eff 0%, #2d6dbd 100%);
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .welcome-content {
    h2 {
      color: #fff;
      font-size: 24px;
      margin: 0 0 10px;
    }
    
    p {
      color: rgba(255, 255, 255, 0.8);
      margin: 0;
    }
  }
  
  .welcome-img {
    width: 120px;
    height: 120px;
  }
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16px;
    
    .el-icon {
      font-size: 28px;
      color: #fff;
    }
  }
  
  .stat-info {
    .stat-value {
      font-size: 28px;
      font-weight: 600;
      margin: 0 0 4px;
      color: #303133;
    }
    
    .stat-label {
      font-size: 14px;
      color: #909399;
      margin: 0;
    }
  }
  
  &.stat-student .stat-icon {
    background: linear-gradient(135deg, #409eff, #2d6dbd);
  }
  
  &.stat-teacher .stat-icon {
    background: linear-gradient(135deg, #67c23a, #5daf34);
  }
  
  &.stat-class .stat-icon {
    background: linear-gradient(135deg, #e6a23c, #d69c38);
  }
  
  &.stat-course .stat-icon {
    background: linear-gradient(135deg, #f56c6c, #e45656);
  }
}

.panel-card {
  height: 100%;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    span {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 500;
    }
  }
}

.notice-list {
  .notice-item {
    display: flex;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .notice-title {
      flex: 1;
      margin: 0 12px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .notice-time {
      color: #909399;
      font-size: 12px;
    }
  }
}

.quick-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  
  .quick-link {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      background: #f5f7fa;
    }
    
    .link-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 8px;
      
      .el-icon {
        font-size: 24px;
        color: #fff;
      }
    }
    
    span {
      font-size: 14px;
      color: #606266;
    }
  }
}
</style>
