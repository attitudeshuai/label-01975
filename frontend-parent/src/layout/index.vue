<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="aside">
      <div class="logo">
        <img src="@/assets/logo.svg" alt="logo" class="logo-img" />
        <span v-if="!isCollapse" class="logo-text">家长端</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        class="menu"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/student-info">
          <el-icon><User /></el-icon>
          <span>学生信息</span>
        </el-menu-item>
        <el-menu-item index="/score">
          <el-icon><DataLine /></el-icon>
          <span>成绩查询</span>
        </el-menu-item>
        <el-menu-item index="/attendance">
          <el-icon><Clock /></el-icon>
          <span>考勤记录</span>
        </el-menu-item>
        <el-menu-item index="/schedule">
          <el-icon><Calendar /></el-icon>
          <span>课表查询</span>
        </el-menu-item>
        <el-menu-item index="/notice">
          <el-icon><Bell /></el-icon>
          <span>通知公告</span>
        </el-menu-item>
        <el-menu-item index="/activity">
          <el-icon><Flag /></el-icon>
          <span>校园活动</span>
        </el-menu-item>
        <el-menu-item index="/calendar">
          <el-icon><Calendar /></el-icon>
          <span>校历查询</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Expand v-if="isCollapse" /><Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title !== '首页'">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="avatar">{{ userStore.userInfo?.realName?.charAt(0) || 'U' }}</el-avatar>
              <span class="username">{{ userStore.userInfo?.realName || '家长' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const isCollapse = ref(false)

onMounted(() => {
  userStore.fetchUserInfo()
  userStore.fetchStudentInfo()
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
      .then(() => userStore.doLogout())
  }
}
</script>

<style lang="scss" scoped>
.layout-container { height: 100vh; }

.aside {
  background: linear-gradient(180deg, #2d8c4e 0%, #1a5c32 100%);
  transition: width 0.3s;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    .logo-img { width: 32px; height: 32px; }
    .logo-text { margin-left: 10px; font-size: 16px; font-weight: 600; color: #fff; }
  }

  .menu {
    border-right: none;
    background: transparent;
    :deep(.el-menu-item) {
      color: rgba(255, 255, 255, 0.7);
      &:hover { background: rgba(255, 255, 255, 0.1); color: #fff; }
      &.is-active { background: linear-gradient(90deg, #67c23a 0%, #5daf34 100%); color: #fff; }
    }
  }
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;
    .collapse-btn { font-size: 20px; cursor: pointer; margin-right: 20px; color: #606266; &:hover { color: #67c23a; } }
  }

  .header-right .user-info {
    display: flex;
    align-items: center;
    cursor: pointer;
    .avatar { background: linear-gradient(135deg, #67c23a, #5daf34); color: #fff; }
    .username { margin: 0 8px; color: #303133; }
  }
}

.main { background: #f5f7fa; padding: 0; overflow: auto; }
</style>
