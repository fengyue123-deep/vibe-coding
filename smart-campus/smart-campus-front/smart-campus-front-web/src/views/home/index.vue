<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { getStudyAnalysis } from '@/api/analysis'
import { getCourseCover, loadCourseInfoList } from '@/api/course'
import { loadExamInfoList } from '@/api/exam'
import { loadMessageList } from '@/api/message'
import { loadStudyPlanList } from '@/api/plan'
import { useMessageStore } from '@/stores/message'
import { useUserStore } from '@/stores/user'
import { getMessageMeta } from '@/utils/messageType'
import { toDateString } from '@/utils/planDate'
import homeBanner from '@/assets/1.jpg'

const router = useRouter()
const userStore = useUserStore()
const messageStore = useMessageStore()

const WEEKDAYS = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
const coverThemes = ['cover-blue', 'cover-green', 'cover-purple']
const coverIcons = ['icon-chapter', 'icon-play-cover', 'icon-courses']

const loading = ref(false)
const analysis = ref(null)
const allCourses = ref([])
const exams = ref([])
const notices = ref([])
const todayPlans = ref([])
const today = toDateString()
const todayWeekday = WEEKDAYS[new Date().getDay()]

// 课程封面二进制流 -> blob URL 缓存
const coverMap = reactive({})
let coverToken = 0

const continuousDays = computed(() => Number(analysis.value?.continuousDays || 0))

const stats = computed(() => {
  const data = analysis.value || {}
  const studyingCount = data.studyingCourseCount
    ?? allCourses.value.filter((item) => item.progress > 0 && item.progress < 100).length
  const pendingExamCount = exams.value.filter((item) => item.status === 'pending').length
  return [
    { label: '在学课程', value: studyingCount, unit: '门', icon: 'icon-courses', theme: 'blue' },
    { label: '累计学习', value: Number(data.totalLearnHours || 0).toFixed(1), unit: '小时', icon: 'icon-time', theme: 'green' },
    { label: '待参加考试', value: pendingExamCount, unit: '场', icon: 'icon-menu-exam', theme: 'orange' },
    { label: '未读消息', value: messageStore.unreadCount, unit: '条', icon: 'icon-menu-message', theme: 'red' }
  ]
})

// 继续学习：有学习记录（进度>0 且未完成）的课程按最近学习时间倒序，最多展示 3 门
const courses = computed(() => {
  const progressMap = new Map(
    (analysis.value?.courseProgressList || []).map((item) => [item.courseId, item])
  )
  return allCourses.value
    .filter((course) => course.progress > 0 && course.progress < 100)
    .map((course) => ({ ...course, lastStudyTime: progressMap.get(course.courseId)?.lastStudyTime || '' }))
    .sort((a, b) => String(b.lastStudyTime).localeCompare(String(a.lastStudyTime)))
    .slice(0, 3)
    .map((course, index) => ({
      ...course,
      cover: coverThemes[index % coverThemes.length],
      icon: coverIcons[index % coverIcons.length],
      lesson: course.chapterCount || course.lessonCount
        ? `共 ${course.chapterCount || 0} 章 · ${course.lessonCount || 0} 课时`
        : '暂无章节信息',
      duration: `已学 ${Number(course.learnHours || 0).toFixed(1)} 小时`
    }))
})

function planTitle(plan) {
  return plan.chapterName || '课程整体学习'
}

// 解析后端 "yyyy-MM-dd HH:mm:ss" 字符串，避免时区转换偏差
function parseDateTime(value) {
  if (!value) {
    return null
  }
  const [datePart, timePart = ''] = String(value).split(' ')
  const [year, month, day] = datePart.split('-').map(Number)
  const [hour, minute] = timePart.split(':').map(Number)
  if ([year, month, day].some((item) => Number.isNaN(item))) {
    return null
  }
  return { year, month, day, hour: hour || 0, minute: minute || 0 }
}

function pad(value) {
  return String(value).padStart(2, '0')
}

// 消息时间展示：今天 / 昨天 显示时分，更早显示月日
function formatMessageTime(value) {
  const dt = parseDateTime(value)
  if (!dt) {
    return ''
  }
  const dateStr = `${dt.year}-${pad(dt.month)}-${pad(dt.day)}`
  const timeStr = `${pad(dt.hour)}:${pad(dt.minute)}`
  const now = new Date()
  const todayStr = toDateString(now)
  const yesterday = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 1)
  const yesterdayStr = toDateString(yesterday)
  if (dateStr === todayStr) {
    return `今天 ${timeStr}`
  }
  if (dateStr === yesterdayStr) {
    return `昨天 ${timeStr}`
  }
  return `${pad(dt.month)}-${pad(dt.day)}`
}

async function loadAnalysis() {
  try {
    analysis.value = await getStudyAnalysis()
  } catch (e) {
    analysis.value = null
  }
}

async function loadCourses() {
  try {
    const data = await loadCourseInfoList()
    allCourses.value = Array.isArray(data) ? data : []
  } catch (e) {
    allCourses.value = []
  }
}

async function loadExams() {
  try {
    const data = await loadExamInfoList()
    exams.value = Array.isArray(data) ? data : []
  } catch (e) {
    exams.value = []
  }
}

async function loadNotices() {
  try {
    const data = await loadMessageList({ pageNo: 1, pageSize: 4 })
    notices.value = data.list.map((item) => ({
      id: item.id,
      title: item.title,
      tag: getMessageMeta(item.messageType).label,
      time: formatMessageTime(item.createTime)
    }))
  } catch (e) {
    notices.value = []
  }
}

async function loadTodayPlans() {
  try {
    const data = await loadStudyPlanList()
    const list = Array.isArray(data) ? data : []
    todayPlans.value = list
      .filter((plan) => plan.planDate === today)
      .sort((a, b) => a.startTime.localeCompare(b.startTime))
  } catch (e) {
    todayPlans.value = []
  }
}

async function loadCovers() {
  coverToken += 1
  const token = coverToken
  await Promise.all(courses.value.map(async (course) => {
    if (!course.coverResourceId) {
      return
    }
    try {
      const response = await getCourseCover(course.coverResourceId)
      if (token !== coverToken) {
        return
      }
      const contentType = response.headers?.['content-type'] || ''
      if (!contentType.startsWith('image/')) {
        return
      }
      const url = URL.createObjectURL(response.data)
      revokeCover(course.courseId)
      coverMap[course.courseId] = url
    } catch (e) {
      // 封面加载失败时保留渐变占位
    }
  }))
}

function revokeCover(courseId) {
  const url = coverMap[courseId]
  if (url) {
    URL.revokeObjectURL(url)
    delete coverMap[courseId]
  }
}

async function loadPage() {
  loading.value = true
  try {
    await Promise.all([
      loadAnalysis(),
      loadCourses(),
      loadExams(),
      loadNotices(),
      loadTodayPlans(),
      messageStore.refreshUnreadCount()
    ])
    await loadCovers()
  } finally {
    loading.value = false
  }
}

function goCourse(courseId) {
  router.push(`/courses/${courseId}`)
}

function goMessages() {
  router.push('/messages')
}

onMounted(loadPage)

onBeforeUnmount(() => {
  coverToken += 1
  Object.keys(coverMap).forEach(revokeCover)
})
</script>

<template>
  <div v-loading="loading" class="home-page">
    <section class="hero">
      <img class="hero-image" :src="homeBanner" alt="在线学习" />
      <div class="hero-mask"></div>
      <div class="hero-content">
        <p class="hero-greeting">欢迎回来</p>
        <h1>{{ userStore.userInfo.realName || '同学' }}，今天也要加油学习哦</h1>
        <p class="hero-desc">
          <template v-if="continuousDays > 0">
            {{ userStore.userInfo.className || '智慧校园' }} · 已连续学习 {{ continuousDays }} 天，继续保持
          </template>
          <template v-else>
            {{ userStore.userInfo.className || '智慧校园' }} · 开启今天的学习之旅
          </template>
        </p>
        <div class="hero-tags">
          <span><i class="iconfont icon-calendar"></i> {{ today }} {{ todayWeekday }}</span>
          <span><i class="iconfont icon-medal"></i> 连续学习 {{ continuousDays }} 天</span>
        </div>
      </div>
    </section>

    <section class="stats">
      <div v-for="item in stats" :key="item.label" class="stat-card">
        <div class="stat-icon" :class="`theme-${item.theme}`">
          <i class="iconfont" :class="item.icon"></i>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ item.value }}<span class="stat-unit">{{ item.unit }}</span></p>
          <p class="stat-label">{{ item.label }}</p>
        </div>
      </div>
    </section>

    <div class="content-grid">
      <section class="panel course-panel">
        <div class="panel-header">
          <h2>继续学习</h2>
          <router-link to="/courses" class="panel-more">全部课程 <i class="iconfont icon-arrow-right"></i></router-link>
        </div>
        <div v-if="courses.length" class="course-list">
          <article v-for="course in courses" :key="course.courseId" class="course-item">
            <div class="course-cover" :class="course.cover">
              <img
                v-if="coverMap[course.courseId]"
                class="course-cover-image"
                :src="coverMap[course.courseId]"
                :alt="course.courseName"
              />
              <i v-else class="iconfont" :class="course.icon"></i>
            </div>
            <div class="course-main">
              <div class="course-top">
                <h3>{{ course.courseName }}</h3>
                <span class="course-teacher">{{ course.teacherName }}</span>
              </div>
              <p class="course-lesson">{{ course.lesson }}</p>
              <el-progress :percentage="course.progress" :stroke-width="8" />
              <div class="course-bottom">
                <span>{{ course.duration }}</span>
                <span>进度 {{ course.progress }}%</span>
              </div>
            </div>
            <el-button type="primary" round class="course-btn" @click="goCourse(course.courseId)">继续学习</el-button>
          </article>
        </div>
        <p v-else class="course-empty">暂无正在学习的课程，去课程列表看看吧</p>
      </section>

      <div class="side-column">
        <section class="panel">
          <div class="panel-header">
            <h2>最新公告</h2>
            <router-link to="/messages" class="panel-more">更多</router-link>
          </div>
          <ul v-if="notices.length" class="notice-list">
            <li v-for="notice in notices" :key="notice.id" class="notice-item" @click="goMessages">
              <span class="notice-tag">{{ notice.tag }}</span>
              <span class="notice-title">{{ notice.title }}</span>
              <span class="notice-time">{{ notice.time }}</span>
            </li>
          </ul>
          <p v-else class="notice-empty">暂无公告消息</p>
        </section>

        <section class="panel">
          <div class="panel-header">
            <h2>今日学习计划</h2>
            <router-link to="/plan" class="panel-more">全部计划</router-link>
          </div>
          <ul v-if="todayPlans.length" class="plan-list">
            <li
              v-for="plan in todayPlans"
              :key="plan.planId"
              :class="{ 'is-done': plan.completed === 1 }"
            >
              <i class="iconfont" :class="plan.completed === 1 ? 'icon-completed' : 'icon-pending'"></i>
              <div class="plan-info">
                <p class="plan-name">{{ planTitle(plan) }}</p>
                <p class="plan-time">{{ plan.courseName }} · {{ plan.startTime }} - {{ plan.endTime }}</p>
              </div>
            </li>
          </ul>
          <p v-else class="plan-empty">今日暂无学习计划</p>
        </section>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hero {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 200px;
  padding: 0 44px;
  overflow: hidden;
  border-radius: 18px;
  background: linear-gradient(120deg, #2f6bff 0%, #1f4e99 100%);
  box-shadow: 0 16px 36px rgba(31, 78, 153, 0.2);
}

.hero-image {
  position: absolute;
  top: 0;
  right: 0;
  width: 66%;
  height: 100%;
  object-fit: cover;
  object-position: right center;
  opacity: 0.92;
  mask-image: linear-gradient(90deg, transparent 0%, #000 42%);
  -webkit-mask-image: linear-gradient(90deg, transparent 0%, #000 42%);
}

.hero-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(23, 58, 116, 0.9) 0%, rgba(23, 58, 116, 0.45) 50%, rgba(23, 58, 116, 0) 72%);
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 520px;
  color: #ffffff;
}

.hero-greeting {
  margin: 0 0 8px;
  font-size: 14px;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.78);
}

.hero-content h1 {
  margin: 0 0 12px;
  font-size: 27px;
  line-height: 1.35;
}

.hero-desc {
  margin: 0 0 18px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.82);
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.hero-tags span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  font-size: 13px;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.16);
  border-radius: 20px;
}

.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 22px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 52px;
  height: 52px;
  border-radius: 14px;
}

.stat-icon .iconfont {
  font-size: 24px;
}

.theme-blue {
  color: #2f6bff;
  background: #eaf1ff;
}

.theme-green {
  color: #12b886;
  background: #e6f8f1;
}

.theme-orange {
  color: #f59f00;
  background: #fff5e0;
}

.theme-red {
  color: #f76707;
  background: #fff0e6;
}

.stat-value {
  margin: 0 0 4px;
  font-size: 24px;
  font-weight: 700;
  color: #24304a;
}

.stat-unit {
  margin-left: 2px;
  font-size: 13px;
  font-weight: 400;
  color: #8a94a6;
}

.stat-label {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.content-grid {
  display: grid;
  grid-template-columns: 1.55fr 1fr;
  gap: 20px;
  align-items: stretch;
}

.panel {
  padding: 22px 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.panel-header h2 {
  margin: 0;
  font-size: 17px;
  color: #24304a;
}

.panel-more {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #2f6bff;
  text-decoration: none;
}

.course-panel {
  display: flex;
  flex-direction: column;
}

.course-panel .course-list {
  flex: 1;
}

.course-panel .course-item {
  flex: 1;
}

.course-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.course-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px;
  border: 1px solid #eef2f8;
  border-radius: 14px;
  transition: all 0.2s;
}

.course-item:hover {
  border-color: #d6e2f7;
  box-shadow: 0 8px 20px rgba(47, 107, 255, 0.08);
}

.course-cover {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 84px;
  height: 84px;
  color: #ffffff;
  border-radius: 12px;
}

.course-cover .iconfont {
  font-size: 30px;
}

.course-cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}

.course-empty,
.notice-empty {
  margin: 0;
  padding: 40px 0;
  font-size: 13px;
  text-align: center;
  color: #a0a8b8;
}

.cover-blue {
  background: linear-gradient(135deg, #4d8bff, #1f4e99);
}

.cover-green {
  background: linear-gradient(135deg, #38d9a9, #0ca678);
}

.cover-purple {
  background: linear-gradient(135deg, #9775fa, #6741d9);
}

.course-main {
  flex: 1;
  min-width: 0;
}

.course-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.course-top h3 {
  margin: 0;
  font-size: 15px;
  color: #24304a;
}

.course-teacher {
  font-size: 12px;
  color: #8a94a6;
}

.course-lesson {
  margin: 6px 0 10px;
  font-size: 13px;
  color: #6b7688;
}

.course-bottom {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-size: 12px;
  color: #a0a8b8;
}

.course-btn {
  flex-shrink: 0;
}

.side-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.notice-list,
.plan-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.notice-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 0;
  border-bottom: 1px dashed #eef2f8;
}

.notice-list li:last-child {
  border-bottom: none;
}

.notice-list li.notice-item {
  cursor: pointer;
}

.notice-list li.notice-item:hover .notice-title {
  color: #2f6bff;
}

.notice-tag {
  flex-shrink: 0;
  padding: 2px 8px;
  font-size: 11px;
  color: #2f6bff;
  background: #eaf1ff;
  border-radius: 6px;
}

.notice-title {
  flex: 1;
  overflow: hidden;
  font-size: 13px;
  color: #3c4657;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-time {
  flex-shrink: 0;
  font-size: 12px;
  color: #a0a8b8;
}

.plan-list li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
}

.plan-list li .iconfont {
  margin-top: 2px;
  font-size: 18px;
  color: #f59f00;
}

.plan-list li.is-done .iconfont {
  color: #12b886;
}

.plan-name {
  margin: 0 0 4px;
  font-size: 13px;
  color: #3c4657;
}

.plan-list li.is-done .plan-name {
  color: #a0a8b8;
  text-decoration: line-through;
}

.plan-time {
  margin: 0;
  font-size: 12px;
  color: #a0a8b8;
}

.plan-empty {
  margin: 0;
  padding: 18px 0;
  font-size: 13px;
  text-align: center;
  color: #a0a8b8;
}

@media (max-width: 1100px) {
  .stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 700px) {
  .hero {
    min-height: 180px;
    padding: 24px;
  }

  .hero-image {
    width: 100%;
    opacity: 0.3;
  }

  .hero-content h1 {
    font-size: 21px;
  }

  .stats {
    grid-template-columns: 1fr;
  }

  .course-item {
    flex-wrap: wrap;
  }

  .course-btn {
    width: 100%;
  }
}
</style>
