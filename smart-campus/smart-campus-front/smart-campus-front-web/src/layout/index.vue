<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { studentLogout } from '@/api/auth'
import { useMessageStore } from '@/stores/message'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const messageStore = useMessageStore()

// 学生端导航菜单（图标使用 src/assets/icon 下的字体图标）
const menus = [
  { path: '/home', name: '首页', icon: 'icon-menu-home' },
  { path: '/courses', name: '我的课程', icon: 'icon-courses' },
  { path: '/exams', name: '在线考试', icon: 'icon-menu-exam' },
  { path: '/plan', name: '学习计划', icon: 'icon-menu-plan' },
  { path: '/analysis', name: '学习分析', icon: 'icon-analysis' },
  { path: '/messages', name: '消息中心', icon: 'icon-menu-message' },
  { path: '/profile', name: '个人中心', icon: 'icon-menu-user' }
]

const activePath = computed(() => route.path)
const pageTitle = computed(() => route.meta?.title || '首页')

// 顶栏头像加载失败时回退为姓名首字
const avatarError = ref(false)
watch(
  () => userStore.avatarUrl,
  () => {
    avatarError.value = false
  }
)

async function handleUserCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command !== 'logout') {
    return
  }
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning',
      confirmButtonText: '退出登录',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await studentLogout()
  } catch (e) {
    // 退出接口失败不阻断本地退出
  }
  userStore.logout()
  messageStore.reset()
  ElMessage.success('已退出登录')
  router.replace('/login')
}

// 进入布局后拉取一次未读消息统计，用于侧边栏角标
onMounted(() => {
  messageStore.refreshUnreadCount()
})
</script>

<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="logo">
        <div class="logo-badge">
          <i class="iconfont icon-courses"></i>
        </div>
        <div class="logo-text">
          <h1>智慧校园</h1>
          <p>学生学习中心</p>
        </div>
      </div>

      <nav class="menu">
        <router-link
          v-for="item in menus"
          :key="item.path"
          :to="item.path"
          class="menu-item"
          :class="{ 'is-active': activePath === item.path }"
        >
          <i class="iconfont" :class="item.icon"></i>
          <span class="menu-label">{{ item.name }}</span>
          <span
            v-if="item.path === '/messages' && messageStore.unreadCount > 0"
            class="menu-badge"
          >
            {{ messageStore.unreadCount > 99 ? '99+' : messageStore.unreadCount }}
          </span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <i class="iconfont icon-collection"></i>
        <span>让学习更简单</span>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="topbar-title">
          <span class="title-bar"></span>
          <span>{{ pageTitle }}</span>
        </div>

        <el-dropdown trigger="click" @command="handleUserCommand">
          <div class="topbar-user">
            <el-avatar
              :size="36"
              :src="avatarError ? undefined : userStore.avatarUrl || undefined"
              @error="avatarError = true"
            >
              {{ userStore.avatarText }}
            </el-avatar>
            <div class="user-meta">
              <span class="user-name">{{ userStore.userInfo.realName || '同学' }}</span>
              <span class="user-class">{{ userStore.userInfo.className || '学生' }}</span>
            </div>
            <el-icon class="user-caret"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <i class="iconfont icon-menu-user dropdown-icon"></i>个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.layout {
  display: flex;
  height: 100%;
  background: #f4f7fc;
}

.sidebar {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  width: 232px;
  padding: 24px 16px 18px;
  color: #ffffff;
  background: linear-gradient(180deg, #1f4e99 0%, #163a72 55%, #10294f 100%);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 8px 24px;
}

.logo-badge {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.16);
}

.logo-badge .iconfont {
  font-size: 22px;
  color: #ffffff;
}

.logo-text h1 {
  margin: 0 0 2px;
  font-size: 19px;
  font-weight: 700;
  letter-spacing: 1px;
}

.logo-text p {
  margin: 0;
  font-size: 12px;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.62);
}

.menu {
  display: flex;
  flex-direction: column;
  flex: 1;
  gap: 6px;
}

.menu-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  height: 46px;
  padding: 0 14px;
  font-size: 15px;
  color: rgba(255, 255, 255, 0.78);
  text-decoration: none;
  border-radius: 10px;
  transition: all 0.2s;
}

.menu-item .iconfont {
  font-size: 18px;
}

.menu-item:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.1);
}

.menu-item.is-active {
  color: #ffffff;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.18);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 20px;
  border-radius: 0 3px 3px 0;
  background: #8ec5ff;
}

.menu-badge {
  position: absolute;
  top: 7px;
  right: 10px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  font-size: 11px;
  font-weight: 600;
  line-height: 18px;
  color: #ffffff;
  text-align: center;
  background: #f03e3e;
  border-radius: 9px;
}

.sidebar-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding-top: 16px;
  font-size: 12px;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.4);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.main {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  height: 66px;
  padding: 0 28px;
  background: #ffffff;
  box-shadow: 0 1px 12px rgba(31, 78, 153, 0.06);
}

.topbar-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #24304a;
}

.title-bar {
  width: 4px;
  height: 18px;
  border-radius: 2px;
  background: linear-gradient(180deg, #2f6bff, #1f4e99);
}

.topbar-user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 10px;
  border-radius: 10px;
  cursor: pointer;
  outline: none;
  transition: background 0.2s;
}

.topbar-user:hover {
  background: #f4f7fc;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #24304a;
}

.user-class {
  font-size: 12px;
  color: #8a94a6;
}

.user-caret {
  color: #a0a8b8;
}

.dropdown-icon {
  margin-right: 6px;
  font-size: 15px;
}

.content {
  flex: 1;
  padding: 24px 28px 36px;
  overflow-y: auto;
}

@media (max-width: 900px) {
  .sidebar {
    width: 76px;
    padding: 24px 10px 18px;
  }

  .logo {
    justify-content: center;
    padding: 0 0 24px;
  }

  .logo-text,
  .menu-label,
  .sidebar-footer span {
    display: none;
  }

  .menu-item {
    justify-content: center;
    padding: 0;
  }

  .menu-badge {
    top: 4px;
    right: 4px;
    min-width: 16px;
    height: 16px;
    padding: 0 3px;
    font-size: 10px;
    line-height: 16px;
  }

  .topbar {
    padding: 0 16px;
  }

  .user-meta {
    display: none;
  }

  .content {
    padding: 16px;
  }
}
</style>
