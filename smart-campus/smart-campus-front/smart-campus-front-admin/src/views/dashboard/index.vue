<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { getDashboardData } from '@/api/dashboard'
import { useUserStore } from '@/stores/user'
import DashboardDonut from './components/DashboardDonut.vue'
import DashboardStatCard from './components/DashboardStatCard.vue'
import DashboardTrendChart from './components/DashboardTrendChart.vue'

const router = useRouter()
const userStore = useUserStore()

const WEEKDAYS = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
const SCOPE_LABELS = { 1: '全部用户', 2: '学生', 3: '指定班级', 4: '指定专业' }

const loading = ref(false)
const dashboard = ref(null)

const now = new Date()
const todayText = `${now.getFullYear()} 年 ${now.getMonth() + 1} 月 ${now.getDate()} 日 ${WEEKDAYS[now.getDay()]}`

const greeting = computed(() => {
  const hour = now.getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

// ---------- 统计卡片 ----------
const stats = computed(() => {
  const data = dashboard.value || {}
  return [
    {
      label: '学生总数',
      value: data.studentCount ?? 0,
      unit: '人',
      icon: 'User',
      theme: 'blue',
      tip: `本月新增 ${data.studentMonthAdd ?? 0} 人`
    },
    {
      label: '教师总数',
      value: data.teacherCount ?? 0,
      unit: '人',
      icon: 'Avatar',
      theme: 'green',
      tip: `本月新增 ${data.teacherMonthAdd ?? 0} 人`
    },
    {
      label: '课程总数',
      value: data.courseCount ?? 0,
      unit: '门',
      icon: 'Reading',
      theme: 'purple',
      tip: `必修 ${data.requiredCourseCount ?? 0} · 选修 ${data.electiveCourseCount ?? 0}`
    },
    {
      label: '班级总数',
      value: data.classCount ?? 0,
      unit: '个',
      icon: 'Collection',
      theme: 'cyan',
      tip: `本月新增课程 ${data.courseMonthAdd ?? 0} 门`
    },
    {
      label: '资源总数',
      value: data.resourceCount ?? 0,
      unit: '个',
      icon: 'FolderOpened',
      theme: 'orange',
      tip: `视频 ${data.videoResourceCount ?? 0} · 文档 ${data.docResourceCount ?? 0}`
    },
    {
      label: '考试总数',
      value: data.examCount ?? 0,
      unit: '场',
      icon: 'DocumentChecked',
      theme: 'red',
      tip: `进行中 ${data.ongoingExamCount ?? 0} 场`
    }
  ]
})

// ---------- 近 7 天学习活跃度 ----------
const trendItems = computed(() =>
  (dashboard.value?.weekLearnList || []).map((item) => ({
    date: item.date,
    label: String(item.date || '').slice(5),
    value: Number(item.value || 0)
  }))
)

// ---------- 分布图 ----------
const courseTypeItems = computed(() => {
  const data = dashboard.value || {}
  return [
    { name: '必修课程', value: data.requiredCourseCount ?? 0, color: '#3a7cf6' },
    { name: '选修课程', value: data.electiveCourseCount ?? 0, color: '#f5a623' }
  ]
})

const resourceTypeItems = computed(() => {
  const data = dashboard.value || {}
  return [
    { name: '视频资源', value: data.videoResourceCount ?? 0, color: '#12b886' },
    { name: '文档资源', value: data.docResourceCount ?? 0, color: '#9775fa' }
  ]
})

// ---------- 待办事项（按菜单权限过滤） ----------
const todoItems = computed(() => {
  const data = dashboard.value || {}
  return [
    {
      label: '待批阅课后习题',
      count: data.pendingHomeworkCount ?? 0,
      unit: '份',
      icon: 'EditPen',
      theme: 'orange',
      path: '/teach-business/course',
      menuCode: 'teachCourse'
    },
    {
      label: '待批阅考试答卷',
      count: data.pendingExamSubmitCount ?? 0,
      unit: '份',
      icon: 'DocumentChecked',
      theme: 'red',
      path: '/teach-business/exam',
      menuCode: 'teachExam'
    },
    {
      label: '未发布的公告',
      count: data.unpublishedNoticeCount ?? 0,
      unit: '条',
      icon: 'Bell',
      theme: 'blue',
      path: '/system-manage/announcement',
      menuCode: 'systemAnnouncement'
    },
    {
      label: '录制中的课程',
      count: data.recordingCourseCount ?? 0,
      unit: '门',
      icon: 'Reading',
      theme: 'purple',
      path: '/teach-business/course',
      menuCode: 'teachCourse'
    }
  ].filter((item) => userStore.hasMenuCode(item.menuCode))
})

// ---------- 快捷入口（按菜单权限过滤） ----------
const quickEntries = computed(() =>
  [
    { name: '学生管理', desc: '维护学生档案与账号', icon: 'User', theme: 'blue', path: '/base-data/student', menuCode: 'baseStudent' },
    { name: '教师管理', desc: '维护教师档案与账号', icon: 'Avatar', theme: 'green', path: '/base-data/teacher', menuCode: 'baseTeacher' },
    { name: '班级管理', desc: '维护班级与专业归属', icon: 'Collection', theme: 'cyan', path: '/base-data/class', menuCode: 'baseClass' },
    { name: '课程管理', desc: '维护课程与章节编排', icon: 'Reading', theme: 'purple', path: '/teach-business/course', menuCode: 'teachCourse' },
    { name: '资源管理', desc: '上传与管理教学资源', icon: 'FolderOpened', theme: 'orange', path: '/resource-center/resource', menuCode: 'resourceManage' },
    { name: '考试管理', desc: '安排考试与在线批阅', icon: 'DocumentChecked', theme: 'red', path: '/teach-business/exam', menuCode: 'teachExam' },
    { name: '公告管理', desc: '发布系统与班级公告', icon: 'Bell', theme: 'blue', path: '/system-manage/announcement', menuCode: 'systemAnnouncement' },
    { name: '权限管理', desc: '维护角色与菜单权限', icon: 'Setting', theme: 'green', path: '/system-manage/permission', menuCode: 'systemPermission' }
  ].filter((item) => userStore.hasMenuCode(item.menuCode))
)

// ---------- 最近课程动态 ----------
function pad(value) {
  return String(value).padStart(2, '0')
}

// 解析后端 "yyyy-MM-dd HH:mm:ss" 字符串，避免时区转换偏差
function parseDateTime(value) {
  if (!value) {
    return ''
  }
  const [datePart, timePart = ''] = String(value).split(' ')
  const [year, month, day] = datePart.split('-').map(Number)
  if ([year, month, day].some((item) => Number.isNaN(item))) {
    return ''
  }
  const [hour, minute] = timePart.split(':').map(Number)
  return { year, month, day, hour: hour || 0, minute: minute || 0 }
}

function formatShortTime(value, withTime = true) {
  const dt = parseDateTime(value)
  if (!dt) {
    return ''
  }
  const nowDate = new Date()
  const todayStr = `${nowDate.getFullYear()}-${pad(nowDate.getMonth() + 1)}-${pad(nowDate.getDate())}`
  const yesterday = new Date(nowDate.getFullYear(), nowDate.getMonth(), nowDate.getDate() - 1)
  const yesterdayStr = `${yesterday.getFullYear()}-${pad(yesterday.getMonth() + 1)}-${pad(yesterday.getDate())}`
  const dateStr = `${dt.year}-${pad(dt.month)}-${pad(dt.day)}`
  const timeStr = withTime ? ` ${pad(dt.hour)}:${pad(dt.minute)}` : ''
  if (dateStr === todayStr) {
    return `今天${timeStr}`
  }
  if (dateStr === yesterdayStr) {
    return `昨天${timeStr}`
  }
  return `${pad(dt.month)}-${pad(dt.day)}${withTime ? timeStr : ''}`
}

const recentCourses = computed(() =>
  (dashboard.value?.recentCourses || []).map((item) => ({
    ...item,
    typeLabel: item.courseType === 1 ? '必修' : '选修',
    statusLabel: item.status === 1 ? '启用' : '停用',
    timeText: formatShortTime(item.updateTime)
  }))
)

// ---------- 最新公告 ----------
const latestNotices = computed(() =>
  (dashboard.value?.latestNotices || []).map((item) => ({
    ...item,
    scopeLabel: SCOPE_LABELS[item.publishScope] || '',
    published: item.status === 1,
    timeText: formatShortTime(item.publishTime || item.createTime, false)
  }))
)

async function loadDashboard() {
  loading.value = true
  try {
    dashboard.value = await getDashboardData()
  } catch (e) {
    dashboard.value = null
  } finally {
    loading.value = false
  }
}

function go(path) {
  router.push(path)
}

onMounted(loadDashboard)
</script>

<template>
  <div v-loading="loading" class="dashboard-page">
    <!-- 欢迎横幅 -->
    <section class="welcome-banner">
      <div class="banner-content">
        <p class="banner-greeting">{{ greeting }}，{{ userStore.userInfo.realName || '管理员' }}</p>
        <h1>欢迎回到智慧校园管理后台</h1>
        <p class="banner-desc">{{ todayText }} · 平台运行正常，祝你工作顺利</p>
      </div>
      <div class="banner-stats">
        <div class="banner-stat">
          <span class="banner-stat-value">{{ dashboard?.studentCount ?? 0 }}</span>
          <span class="banner-stat-label">注册学生</span>
        </div>
        <div class="banner-stat">
          <span class="banner-stat-value">{{ dashboard?.courseCount ?? 0 }}</span>
          <span class="banner-stat-label">在线课程</span>
        </div>
        <div class="banner-stat">
          <span class="banner-stat-value">{{ dashboard?.todayLearnCount ?? 0 }}</span>
          <span class="banner-stat-label">今日学习人次</span>
        </div>
      </div>
    </section>

    <!-- 统计卡片 -->
    <section class="stat-grid">
      <DashboardStatCard
        v-for="item in stats"
        :key="item.label"
        :label="item.label"
        :value="item.value"
        :unit="item.unit"
        :icon="item.icon"
        :theme="item.theme"
        :tip="item.tip"
      />
    </section>

    <!-- 趋势 + 分布 -->
    <div class="main-grid">
      <section class="panel chart-panel">
        <div class="panel-header">
          <h2>近 7 天学习活跃度</h2>
          <span class="panel-tip">平台累计学习人次</span>
        </div>
        <DashboardTrendChart v-if="trendItems.length" :items="trendItems" unit="人次" />
        <p v-else class="empty-tip">暂无学习活跃数据</p>
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>课程类型分布</h2>
        </div>
        <DashboardDonut :items="courseTypeItems" center-label="门课程" />
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>资源类型分布</h2>
        </div>
        <DashboardDonut :items="resourceTypeItems" center-label="个资源" />
      </section>
    </div>

    <div class="secondary-grid">
      <!-- 待办事项 -->
      <section class="panel">
        <div class="panel-header">
          <h2>待办事项</h2>
        </div>
        <ul v-if="todoItems.length" class="todo-list">
          <li v-for="item in todoItems" :key="item.label" @click="go(item.path)">
            <div class="todo-icon" :class="`theme-${item.theme}`">
              <el-icon :size="20"><component :is="item.icon" /></el-icon>
            </div>
            <div class="todo-info">
              <p class="todo-label">{{ item.label }}</p>
              <p class="todo-count">{{ item.count }} {{ item.unit }}待处理</p>
            </div>
            <el-icon class="todo-arrow"><ArrowRight /></el-icon>
          </li>
        </ul>
        <p v-else class="empty-tip">暂无待办事项</p>
      </section>

      <!-- 最近课程动态 -->
      <section class="panel">
        <div class="panel-header">
          <h2>最近课程动态</h2>
          <router-link v-if="userStore.hasMenuCode('teachCourse')" to="/teach-business/course" class="panel-more">
            全部课程 <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <ul v-if="recentCourses.length" class="course-list">
          <li v-for="course in recentCourses" :key="course.courseId">
            <div class="course-main">
              <p class="course-name">
                {{ course.courseName }}
                <el-tag :type="course.courseType === 1 ? 'primary' : 'warning'" size="small" effect="light">
                  {{ course.typeLabel }}
                </el-tag>
              </p>
              <p class="course-meta">
                {{ course.teacherName || '未分配教师' }} · {{ course.chapterCount }} 章 {{ course.lessonCount }} 课时
              </p>
            </div>
            <div class="course-side">
              <el-tag :type="course.status === 1 ? 'success' : 'info'" size="small" effect="light">
                {{ course.statusLabel }}
              </el-tag>
              <span class="course-time">{{ course.timeText }}</span>
            </div>
          </li>
        </ul>
        <p v-else class="empty-tip">暂无课程动态</p>
      </section>

      <!-- 最新公告 -->
      <section class="panel">
        <div class="panel-header">
          <h2>最新公告</h2>
          <router-link v-if="userStore.hasMenuCode('systemAnnouncement')" to="/system-manage/announcement" class="panel-more">
            全部公告 <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <ul v-if="latestNotices.length" class="notice-list">
          <li v-for="notice in latestNotices" :key="notice.noticeId">
            <span class="notice-dot" :class="{ 'is-unpublished': !notice.published }"></span>
            <span class="notice-title">{{ notice.noticeTitle }}</span>
            <span class="notice-scope">{{ notice.scopeLabel }}</span>
            <span class="notice-time">{{ notice.timeText }}</span>
          </li>
        </ul>
        <p v-else class="empty-tip">暂无公告</p>
      </section>
    </div>

    <!-- 快捷入口 -->
    <section v-if="quickEntries.length" class="panel">
      <div class="panel-header">
        <h2>快捷入口</h2>
      </div>
      <div class="entry-grid">
        <div v-for="entry in quickEntries" :key="entry.path" class="entry-item" @click="go(entry.path)">
          <div class="entry-icon" :class="`theme-${entry.theme}`">
            <el-icon :size="22"><component :is="entry.icon" /></el-icon>
          </div>
          <div class="entry-info">
            <p class="entry-name">{{ entry.name }}</p>
            <p class="entry-desc">{{ entry.desc }}</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

/* 欢迎横幅 */
.welcome-banner {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 26px 32px;
  overflow: hidden;
  color: #ffffff;
  background: linear-gradient(120deg, #2a63e0 0%, #3a7cf6 55%, #6ba1ff 100%);
  border-radius: 14px;
  box-shadow: 0 10px 28px rgba(58, 124, 246, 0.25);
}

.welcome-banner::after {
  position: absolute;
  top: -60px;
  right: -40px;
  width: 220px;
  height: 220px;
  content: '';
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.banner-content {
  position: relative;
  z-index: 1;
}

.banner-greeting {
  margin: 0 0 6px;
  font-size: 13px;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.82);
}

.banner-content h1 {
  margin: 0 0 8px;
  font-size: 23px;
  line-height: 1.3;
}

.banner-desc {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.banner-stats {
  position: relative;
  z-index: 1;
  display: flex;
  flex-shrink: 0;
  gap: 12px;
}

.banner-stat {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 104px;
  padding: 12px 16px;
  text-align: center;
  background: rgba(255, 255, 255, 0.14);
  border-radius: 10px;
}

.banner-stat-value {
  font-size: 20px;
  font-weight: 700;
}

.banner-stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
}

/* 统计卡片 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

/* 通用面板 */
.panel {
  padding: 20px 22px;
  background: var(--color-white);
  border-radius: 12px;
  box-shadow: var(--shadow-base);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.panel-header h2 {
  margin: 0;
  font-size: 16px;
  color: var(--color-text-main);
}

.panel-tip {
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.panel-more {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
}

.main-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr;
  gap: 18px;
}

.chart-panel {
  display: flex;
  flex-direction: column;
}

.secondary-grid {
  display: grid;
  grid-template-columns: 1fr 1.3fr 1.3fr;
  gap: 18px;
}

/* 待办事项 */
.todo-list,
.course-list,
.notice-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.todo-list li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  cursor: pointer;
  border-radius: 10px;
  transition: background 0.2s;
}

.todo-list li:hover {
  background: #f5f8fd;
}

.todo-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: 10px;
}

.todo-info {
  flex: 1;
  min-width: 0;
}

.todo-label {
  margin: 0 0 2px;
  font-size: 13px;
  color: var(--color-text-main);
}

.todo-count {
  margin: 0;
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.todo-arrow {
  color: var(--color-text-placeholder);
}

/* 主题色（与统计卡片保持一致） */
.theme-blue {
  color: #3a7cf6;
  background: #eaf2ff;
}

.theme-green {
  color: #12b886;
  background: #e6f8f1;
}

.theme-orange {
  color: #f5a623;
  background: #fff5e0;
}

.theme-purple {
  color: #9775fa;
  background: #f1ecff;
}

.theme-cyan {
  color: #22b8cf;
  background: #e4f8fb;
}

.theme-red {
  color: #f56c6c;
  background: #ffefef;
}

/* 最近课程 */
.course-list li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px dashed #eef2f7;
}

.course-list li:last-child {
  border-bottom: none;
}

.course-main {
  flex: 1;
  min-width: 0;
}

.course-name {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0 0 4px;
  overflow: hidden;
  font-size: 13px;
  color: var(--color-text-main);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.course-meta {
  margin: 0;
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.course-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  flex-shrink: 0;
  gap: 4px;
}

.course-time {
  font-size: 12px;
  color: var(--color-text-placeholder);
}

/* 公告 */
.notice-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 11px 0;
  border-bottom: 1px dashed #eef2f7;
}

.notice-list li:last-child {
  border-bottom: none;
}

.notice-dot {
  flex-shrink: 0;
  width: 6px;
  height: 6px;
  background: var(--color-primary);
  border-radius: 50%;
}

.notice-dot.is-unpublished {
  background: var(--color-text-placeholder);
}

.notice-title {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  font-size: 13px;
  color: #3c4657;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-scope {
  flex-shrink: 0;
  padding: 1px 8px;
  font-size: 11px;
  color: var(--color-primary);
  background: var(--color-primary-bg);
  border-radius: 6px;
}

.notice-time {
  flex-shrink: 0;
  font-size: 12px;
  color: var(--color-text-placeholder);
}

/* 快捷入口 */
.entry-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.entry-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  cursor: pointer;
  border: 1px solid #eef2f7;
  border-radius: 10px;
  transition: all 0.2s;
}

.entry-item:hover {
  border-color: #cfe0fb;
  box-shadow: 0 6px 16px rgba(58, 124, 246, 0.1);
  transform: translateY(-2px);
}

.entry-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  border-radius: 10px;
}

.entry-info {
  min-width: 0;
}

.entry-name {
  margin: 0 0 3px;
  font-size: 14px;
  color: var(--color-text-main);
}

.entry-desc {
  margin: 0;
  overflow: hidden;
  font-size: 12px;
  color: var(--color-text-placeholder);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-tip {
  margin: 0;
  padding: 24px 0;
  font-size: 13px;
  text-align: center;
  color: var(--color-text-placeholder);
}

@media (max-width: 1360px) {
  .stat-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .main-grid {
    grid-template-columns: 1fr 1fr;
  }

  .chart-panel {
    grid-column: 1 / -1;
  }

  .secondary-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 1000px) {
  .welcome-banner {
    flex-direction: column;
    align-items: flex-start;
  }

  .stat-grid,
  .main-grid,
  .secondary-grid {
    grid-template-columns: 1fr;
  }

  .entry-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
