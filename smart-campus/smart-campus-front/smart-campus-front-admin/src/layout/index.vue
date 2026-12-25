<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { adminLogout } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import AdminProfileDialog from './components/AdminProfileDialog.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 个人中心以弹窗形式展示
const profileVisible = ref(false)
// 头像加载失败时回退为文字头像
const avatarError = ref(false)
watch(
  () => userStore.avatarUrl,
  () => {
    avatarError.value = false
  }
)

// 导航菜单由后端按当前登录角色下发，不再使用静态配置
const menus = computed(() => userStore.menus || [])

const activeMenuIndex = ref(0)
const activeChildPath = ref('')

// 根据路由路径同步选中态
function syncActive() {
  const index = menus.value.findIndex((menu) =>
    (menu.children || []).some((child) => child.path === route.path)
  )
  activeMenuIndex.value = index >= 0 ? index : 0
  activeChildPath.value = route.path
}

watch(menus, () => syncActive(), { immediate: true })

watch(
  () => route.path,
  () => syncActive()
)

// 当前选中的一级菜单
const activeMenu = computed(() => menus.value[activeMenuIndex.value] || menus.value[0])

// 当前一级菜单下的二级菜单
const asideChildren = computed(() => activeMenu.value?.children || [])

function handleMenuClick(index) {
  const firstChild = menus.value[index]?.children?.[0]
  if (!firstChild?.path) {
    return
  }
  activeMenuIndex.value = index
  router.push(firstChild.path)
}

function handleChildClick(child) {
  if (!child.path) {
    return
  }
  activeChildPath.value = child.path
  router.push(child.path)
}

async function handleUserCommand(command) {
  if (command === 'profile') {
    profileVisible.value = true
    return
  }
  if (command === 'logout') {
    try {
      await adminLogout()
    } catch (e) {
      // token 已失效时仍清除本地登录态
    } finally {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.replace('/login')
    }
  }
}
</script>

<template>
  <div class="app-layout">
    <!-- 顶部：logo + 一级菜单 + 用户信息 -->
    <header class="app-header">
      <div class="header-logo">
        <div class="logo-icon">
          <el-icon :size="20"><Reading /></el-icon>
        </div>
        <span class="logo-title">智慧校园后台</span>
      </div>

      <nav class="header-menu">
        <div
          v-for="(menu, index) in menus"
          :key="menu.menuId"
          class="header-menu-item"
          :class="{ 'is-active': activeMenuIndex === index }"
          @click="handleMenuClick(index)"
        >
          {{ menu.menuName }}
        </div>
      </nav>

      <div class="header-user">
        <el-dropdown trigger="click" @command="handleUserCommand">
          <span class="user-info">
            <el-avatar
              :size="32"
              :src="avatarError ? undefined : userStore.avatarUrl || undefined"
              class="user-avatar"
              @error="avatarError = true"
            >
              {{ userStore.avatarText }}
            </el-avatar>
            <span class="user-name">{{ userStore.userInfo.realName || userStore.userInfo.username || '管理员' }}</span>
            <el-icon class="user-caret"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <!-- 内容区：左侧二级菜单 + 右侧功能页面 -->
    <main class="app-main">
      <aside class="app-aside">
        <div class="aside-title">
          <span class="aside-title-bar"></span>
          <span class="aside-title-text">{{ activeMenu?.menuName || '导航菜单' }}</span>
        </div>
        <div class="aside-menu">
          <div
            v-for="child in asideChildren"
            :key="child.menuId"
            class="aside-menu-item"
            :class="{ 'is-active': activeChildPath === child.path }"
            @click="handleChildClick(child)"
          >
            {{ child.menuName }}
          </div>
        </div>
      </aside>

      <section class="app-content">
        <el-empty
          v-if="!menus.length"
          description="暂无可用菜单，请联系管理员分配权限"
        />
        <router-view v-else />
      </section>
    </main>

    <AdminProfileDialog v-model="profileVisible" />
  </div>
</template>

<style scoped lang="scss">
.app-layout {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.app-header {
  position: relative;
  z-index: 10;
  display: flex;
  align-items: center;
  height: var(--header-height);
  padding: 0 20px;
  background: var(--color-white);
  box-shadow: var(--shadow-base);
}

.header-logo {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 10px;

  .logo-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 34px;
    height: 34px;
    border-radius: 8px;
    background: var(--gradient-primary);
    color: var(--color-white);
  }

  .logo-title {
    font-size: 18px;
    font-weight: 700;
    letter-spacing: 1px;
    color: var(--color-primary-dark);
  }
}

.header-menu {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  flex: 1;
  height: 100%;
  gap: 8px;
  margin-left: 40px;

  .header-menu-item {
    display: flex;
    align-items: center;
    height: 100%;
    padding: 0 22px;
    font-size: 15px;
    color: var(--color-text-regular);
    cursor: pointer;
    user-select: none;
    -webkit-user-select: none;
    transition: color 0.2s;

    &:hover {
      color: var(--color-primary);
    }

    &.is-active {
      position: relative;
      color: var(--color-primary);
      font-weight: 600;

      // 选中状态：蓝色下边框
      &::after {
        content: '';
        position: absolute;
        left: 50%;
        bottom: 0;
        transform: translateX(-50%);
        width: 32px;
        height: 3px;
        border-radius: 2px 2px 0 0;
        background: var(--color-primary);
      }
    }
  }
}

.header-user {
  flex-shrink: 0;

  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    outline: none;
    user-select: none;
    -webkit-user-select: none;

    .user-avatar {
      background: var(--color-primary);
      color: var(--color-white);
      font-weight: 600;
    }

    .user-name {
      font-size: 14px;
      color: var(--color-text-main);
    }

    .user-caret {
      color: var(--color-text-placeholder);
    }
  }
}

.app-main {
  display: flex;
  flex: 1;
  gap: 16px;
  padding: 16px 20px;
  overflow: hidden;
}

.app-aside {
  flex-shrink: 0;
  width: 220px;
  padding: 18px 12px;
  background: var(--color-white);
  border-radius: var(--radius-base);
  box-shadow: var(--shadow-base);
  overflow-y: auto;

  .aside-title {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 0 8px 14px;
    border-bottom: 1px solid var(--color-border);

    .aside-title-bar {
      width: 4px;
      height: 16px;
      border-radius: 2px;
      background: var(--gradient-primary);
    }

    .aside-title-text {
      font-size: 16px;
      font-weight: 700;
      color: var(--color-text-main);
    }
  }

  .aside-menu {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-top: 14px;

    .aside-menu-item {
      display: flex;
      align-items: center;
      padding: 11px 14px;
      font-size: 14px;
      color: var(--color-text-regular);
      border-radius: 6px;
      cursor: pointer;
      user-select: none;
      -webkit-user-select: none;
      transition: all 0.2s;

      &:hover {
        color: var(--color-primary);
        background: var(--color-primary-bg);
      }

      // 选中状态：RGB(199,222,255) 蓝色渐变
      &.is-active {
        color: var(--color-primary);
        font-weight: 600;
        background: linear-gradient(90deg, #c7deff 0%, #e4efff 100%);
      }
    }
  }
}

.app-content {
  flex: 1;
  padding: 18px;
  background: var(--color-white);
  border-radius: var(--radius-base);
  box-shadow: var(--shadow-base);
  overflow-y: auto;
}
</style>
