import { createRouter, createWebHistory } from 'vue-router'

import { getLoginInfo } from '@/api/auth'
import Layout from '@/layout/index.vue'
import { useUserStore } from '@/stores/user'
import { getToken } from '@/utils/token'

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
      redirect: '/home',
      meta: { requiresAuth: true },
      children: [
        {
          path: 'home',
          name: 'Home',
          component: () => import('@/views/home/index.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'courses',
          name: 'MyCourse',
          component: () => import('@/views/course/index.vue'),
          meta: { title: '我的课程' }
        },
        {
          path: 'courses/:courseId',
          name: 'CourseDetail',
          component: () => import('@/views/course/detail.vue'),
          meta: { title: '课程学习' }
        },
        {
          path: 'courses/:courseId/homework/:courseResourceId',
          name: 'HomeworkTake',
          component: () => import('@/views/course/homework/take.vue'),
          meta: { title: '课后习题' }
        },
        {
          path: 'courses/:courseId/homework/:courseResourceId/result',
          name: 'HomeworkResult',
          component: () => import('@/views/course/homework/result.vue'),
          meta: { title: '习题结果' }
        },
        {
          path: 'exams',
          name: 'ExamList',
          component: () => import('@/views/exam/index.vue'),
          meta: { title: '在线考试' }
        },
        {
          path: 'exams/:examId',
          name: 'ExamTake',
          component: () => import('@/views/exam/take.vue'),
          meta: { title: '在线考试' }
        },
        {
          path: 'exams/:examId/result',
          name: 'ExamResult',
          component: () => import('@/views/exam/result.vue'),
          meta: { title: '考试成绩' }
        },
        {
          path: 'plan',
          name: 'StudyPlan',
          component: () => import('@/views/plan/index.vue'),
          meta: { title: '学习计划' }
        },
        {
          path: 'analysis',
          name: 'StudyAnalysis',
          component: () => import('@/views/analysis/index.vue'),
          meta: { title: '学习分析' }
        },
        {
          path: 'messages',
          name: 'MessageCenter',
          component: () => import('@/views/message/index.vue'),
          meta: { title: '消息中心' }
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/profile/index.vue'),
          meta: { title: '个人中心' }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ]
})

// 有 token 但本地无用户信息时，向服务端拉取一次当前登录学生信息
async function ensureUserInfo(userStore) {
  if (userStore.userInfo?.userId) {
    return
  }
  const info = await getLoginInfo()
  userStore.setUserInfo(info)
}

router.beforeEach(async (to) => {
  const token = getToken()
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && token) {
    return { path: '/' }
  }

  document.title = to.meta.title ? `${to.meta.title} - 智慧校园` : '智慧校园'

  if (!token || !to.meta.requiresAuth) {
    return true
  }

  const userStore = useUserStore()
  try {
    await ensureUserInfo(userStore)
  } catch (e) {
    // 拉取失败说明登录态不可用，清空后回登录页
    userStore.logout()
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
