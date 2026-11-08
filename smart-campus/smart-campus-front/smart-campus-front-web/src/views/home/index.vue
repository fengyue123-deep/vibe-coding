<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { studentLogout } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

async function handleLogout() {
  try {
    await studentLogout()
  } catch (e) {
    // 退出接口失败不阻断本地退出
  }
  userStore.logout()
  ElMessage.success('已退出登录')
  router.replace('/login')
}
</script>

<template>
  <div class="home-page">
    <header class="home-header">
      <span class="home-title">智慧校园 · 学生端</span>
      <div class="home-user">
        <el-avatar :size="32">{{ userStore.avatarText }}</el-avatar>
        <span class="home-name">{{ userStore.userInfo.realName || '同学' }}</span>
        <el-button link type="primary" @click="handleLogout">退出登录</el-button>
      </div>
    </header>
    <main class="home-main">
      <el-card shadow="never" class="welcome-card">
        <h2>欢迎回来，{{ userStore.userInfo.realName || '同学' }}</h2>
        <p v-if="userStore.userInfo.studentNo">学号：{{ userStore.userInfo.studentNo }}</p>
        <p v-if="userStore.userInfo.className">班级：{{ userStore.userInfo.className }}</p>
      </el-card>
    </main>
  </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f5f7fb;
}

.home-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 24px;
  background: #ffffff;
  box-shadow: 0 1px 6px rgba(31, 78, 153, 0.08);
}

.home-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f4e99;
}

.home-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.home-name {
  font-size: 14px;
  color: #3c4657;
}

.home-main {
  flex: 1;
  padding: 24px;
}

.welcome-card h2 {
  margin: 0 0 12px;
  font-size: 20px;
  color: #2b3444;
}

.welcome-card p {
  margin: 6px 0;
  font-size: 14px;
  color: #6b7688;
}
</style>
