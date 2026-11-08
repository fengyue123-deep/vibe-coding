import { createRouter, createWebHistory } from 'vue-router'

import Layout from '@/layout/index.vue'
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
      redirect: '/home/dashboard',
      children: childRoutes
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/home/dashboard'
    }
  ]
})

// 路由守卫：未登录跳转登录页，已登录访问登录页回到首页
router.beforeEach((to) => {
  const token = getToken()
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && token) {
    return { path: '/' }
  }
  document.title = to.meta.title ? `${to.meta.title} - 智慧校园管理后台` : '智慧校园管理后台'
  return true
})

export default router
