import { createRouter, createWebHistory } from 'vue-router'

import Layout from '@/layout/index.vue'
import { getAdminMenus } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { getToken } from '@/utils/token'
import menuList from './menu'

// 叶子菜单路径 → 视图组件（懒加载）
const viewMap = {
  '/home/dashboard': () => import('@/views/dashboard/index.vue'),
  '/base-data/department': () => import('@/views/base-data/department/index.vue'),
  '/base-data/major': () => import('@/views/base-data/major/index.vue'),
  '/base-data/class': () => import('@/views/base-data/class/index.vue'),
  '/base-data/student': () => import('@/views/base-data/student/index.vue'),
  '/base-data/teacher': () => import('@/views/base-data/teacher/index.vue'),
  '/resource-center/resource': () => import('@/views/resource/resource/index.vue'),
  '/teach-business/course': () => import('@/views/teach/course/index.vue'),
  '/teach-business/exercise': () => import('@/views/teach/exercise/index.vue'),
  '/teach-business/paper': () => import('@/views/teach/paper/index.vue'),
  '/teach-business/exam': () => import('@/views/teach/exam/index.vue'),
  '/system-manage/announcement': () => import('@/views/system/announcement/index.vue'),
  '/system-manage/permission': () => import('@/views/system/permission/index.vue')
}

// 由菜单配置生成子路由
const childRoutes = menuList.flatMap((menu) =>
  menu.children.map((child) => ({
    path: child.path,
    name: child.code,
    component: viewMap[child.path],
    meta: {
      title: child.name,
      menuCode: child.code,
      requiresAuth: true
    }
  }))
)

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录', requiresAuth: false }
    },
    {
      path: '/',
      component: Layout,
      children: [
        ...childRoutes,
        // 考试批阅页（非菜单项，依附考试管理权限）
        {
          path: '/teach-business/exam/grade/:examId',
          name: 'ExamGrade',
          component: () => import('@/views/teach/exam/grade/index.vue'),
          meta: { title: '考试批阅', menuCode: 'teachExam', requiresAuth: true }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ]
})

// 拉取当前登录用户的菜单（每个会话只拉取一次）
async function ensureMenus(userStore) {
  if (userStore.menusLoaded) {
    return
  }
  const data = await getAdminMenus()
  userStore.setMenus(data)
}

// 路由守卫：未登录跳转登录页；已登录先加载菜单，再按菜单编码校验访问权限
router.beforeEach(async (to) => {
  const token = getToken()
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && token) {
    return { path: '/' }
  }

  document.title = to.meta.title ? `${to.meta.title} - 智慧校园管理后台` : '智慧校园管理后台'

  if (!token) {
    return true
  }

  const userStore = useUserStore()
  try {
    await ensureMenus(userStore)
  } catch (e) {
    userStore.logout()
    return { path: '/login' }
  }

  // 根路径跳转到第一个可访问菜单
  if (to.path === '/') {
    return userStore.firstMenuPath ? { path: userStore.firstMenuPath } : true
  }

  // 无该菜单权限时回到第一个可访问菜单（无菜单则停留在占位页）
  if (to.meta.requiresAuth && to.meta.menuCode && !userStore.hasMenuCode(to.meta.menuCode)) {
    if (userStore.firstMenuPath && userStore.firstMenuPath !== to.path) {
      return { path: userStore.firstMenuPath }
    }
    return { path: '/' }
  }

  return true
})

export default router
