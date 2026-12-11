<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { getCourseCover, loadCourseInfoList } from '@/api/course'

const router = useRouter()

const loading = ref(false)
const courses = ref([])
const activeType = ref('all')
const keyword = ref('')

const coverMap = reactive({})
let coverToken = 0

const tabs = [
  { name: 'all', label: '全部课程' },
  { name: 1, label: '必修' },
  { name: 2, label: '选修' }
]

const statusMeta = {
  ongoing: { text: '进行中', type: 'primary' },
  completed: { text: '已完成', type: 'success' },
  notStarted: { text: '未开始', type: 'info' }
}

const coverThemes = ['cover-blue', 'cover-green', 'cover-purple', 'cover-orange', 'cover-cyan', 'cover-pink']
const coverIcons = ['icon-chapter', 'icon-play-cover', 'icon-courses', 'icon-completed', 'icon-medal', 'icon-collection']

const ongoingCount = computed(
  () => courses.value.filter((item) => item.progress > 0 && item.progress < 100).length
)

const filteredCourses = computed(() => {
  const key = keyword.value.trim().toLowerCase()
  return courses.value.filter((course) => {
    const matchType = activeType.value === 'all' || course.courseType === activeType.value
    const name = (course.courseName || '').toLowerCase()
    const teacher = (course.teacherName || '').toLowerCase()
    const matchKeyword = !key || name.includes(key) || teacher.includes(key)
    return matchType && matchKeyword
  })
})

function statusOf(course) {
  if (!course.progress) {
    return 'notStarted'
  }
  return course.progress >= 100 ? 'completed' : 'ongoing'
}

function coverTheme(index) {
  return coverThemes[index % coverThemes.length]
}

function coverIcon(index) {
  return coverIcons[index % coverIcons.length]
}

function actionText(course) {
  if (!course.progress) {
    return '开始学习'
  }
  return course.progress >= 100 ? '复习课程' : '继续学习'
}

function handleStudy(course) {
  router.push(`/courses/${course.courseId}`)
}

// 课程封面为二进制流，需带 token 请求后生成 blob URL
async function loadCover(course, token) {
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
}

function revokeCover(courseId) {
  const url = coverMap[courseId]
  if (url) {
    URL.revokeObjectURL(url)
    delete coverMap[courseId]
  }
}

async function fetchCourses() {
  loading.value = true
  try {
    const data = await loadCourseInfoList()
    courses.value = data || []
    coverToken += 1
    const token = coverToken
    courses.value.forEach((course) => loadCover(course, token))
  } finally {
    loading.value = false
  }
}

onMounted(fetchCourses)

onBeforeUnmount(() => {
  coverToken += 1
  Object.keys(coverMap).forEach(revokeCover)
})
</script>

<template>
  <div class="course-page">
    <section class="page-banner">
      <div>
        <h1>我的课程</h1>
        <p>共 {{ courses.length }} 门课程，其中 {{ ongoingCount }} 门正在学习</p>
      </div>
      <div class="banner-illustration">
        <i class="iconfont icon-courses"></i>
      </div>
    </section>

    <section class="toolbar">
      <div class="tabs">
        <button
          v-for="tab in tabs"
          :key="tab.name"
          class="tab"
          :class="{ 'is-active': activeType === tab.name }"
          @click="activeType = tab.name"
        >
          {{ tab.label }}
        </button>
      </div>
      <el-input v-model="keyword" placeholder="搜索课程名称或教师" clearable class="search-input">
        <template #prefix>
          <i class="iconfont icon-search"></i>
        </template>
      </el-input>
    </section>

    <section v-loading="loading" class="course-body">
      <div v-if="filteredCourses.length" class="course-grid">
        <article
          v-for="(course, index) in filteredCourses"
          :key="course.courseId"
          class="course-card"
        >
          <div class="course-cover" :class="coverTheme(index)">
            <img
              v-if="coverMap[course.courseId]"
              class="course-cover-img"
              :src="coverMap[course.courseId]"
              alt="课程封面"
            />
            <i v-else class="iconfont" :class="coverIcon(index)"></i>
            <el-tag class="course-type" effect="dark" round>
              {{ course.courseType === 2 ? '选修' : '必修' }}
            </el-tag>
            <el-tag
              class="course-status"
              :type="statusMeta[statusOf(course)].type"
              effect="dark"
              round
            >
              {{ statusMeta[statusOf(course)].text }}
            </el-tag>
          </div>
          <div class="course-main">
            <div class="course-head">
              <h3 class="course-name">{{ course.courseName }}</h3>
              <div class="course-side">
                <span class="course-teacher">
                  <i class="iconfont icon-menu-user"></i>{{ course.teacherName || '待定' }}
                </span>
                <span class="course-meta">{{ course.credit ?? 0 }} 学分 · {{ course.totalHours ?? 0 }} 学时</span>
              </div>
            </div>
            <div class="course-progress">
              <div class="progress-label">
                <span>学习进度</span>
                <span>{{ course.progress ?? 0 }}%</span>
              </div>
              <el-progress
                :percentage="course.progress ?? 0"
                :stroke-width="8"
                :show-text="false"
              />
            </div>
            <div class="course-info">
              <span><i class="iconfont icon-chapter"></i>{{ course.chapterCount ?? 0 }} 章 · {{ course.lessonCount ?? 0 }} 课时</span>
              <span><i class="iconfont icon-time"></i>已学 {{ course.learnHours ?? 0 }} 小时</span>
            </div>
          </div>
          <div class="course-footer">
            <el-button type="primary" round @click="handleStudy(course)">
              {{ actionText(course) }}
            </el-button>
          </div>
        </article>
      </div>
      <el-empty v-else-if="!loading" description="暂无课程，等待老师排课吧" />
    </section>
  </div>
</template>

<style scoped>
.course-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 26px 32px;
  overflow: hidden;
  border-radius: 18px;
  background: linear-gradient(120deg, #eaf2ff 0%, #f4f9ff 60%, #e6f8f1 100%);
}

.page-banner h1 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #1f4e99;
}

.page-banner p {
  margin: 0;
  font-size: 14px;
  color: #6b7688;
}

.banner-illustration {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 78px;
  height: 78px;
  color: #2f6bff;
  background: #ffffff;
  border-radius: 22px;
  box-shadow: 0 10px 24px rgba(47, 107, 255, 0.16);
}

.banner-illustration .iconfont {
  font-size: 36px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.tabs {
  display: flex;
  gap: 8px;
}

.tab {
  padding: 9px 20px;
  font-size: 14px;
  color: #6b7688;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #e6ecf5;
  border-radius: 20px;
  transition: all 0.2s;
}

.tab:hover {
  color: #2f6bff;
  border-color: #c7deff;
}

.tab.is-active {
  color: #ffffff;
  font-weight: 600;
  background: linear-gradient(135deg, #4d8bff, #1f4e99);
  border-color: transparent;
  box-shadow: 0 8px 18px rgba(47, 107, 255, 0.24);
}

.search-input {
  width: 260px;
}

.course-body {
  min-height: 200px;
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.course-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
  transition: transform 0.2s, box-shadow 0.2s;
}

.course-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 32px rgba(31, 78, 153, 0.14);
}

.course-cover {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 172px;
  overflow: hidden;
  color: #ffffff;
}

.course-cover .iconfont {
  font-size: 58px;
  opacity: 0.92;
}

.course-cover-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.course-card:hover .course-cover-img {
  transform: scale(1.06);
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

.cover-orange {
  background: linear-gradient(135deg, #ffb347, #f76707);
}

.cover-cyan {
  background: linear-gradient(135deg, #3bc9db, #1098ad);
}

.cover-pink {
  background: linear-gradient(135deg, #f783ac, #d6336c);
}

.course-type {
  position: absolute;
  top: 12px;
  left: 12px;
}

.course-status {
  position: absolute;
  top: 12px;
  right: 12px;
}

.course-main {
  flex: 1;
  padding: 18px 18px 8px;
}

.course-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.course-name {
  flex: 1;
  min-width: 0;
  margin: 0;
  font-size: 16px;
  line-height: 1.4;
  color: #24304a;
}

.course-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
  text-align: right;
}

.course-teacher {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #6b7688;
}

.course-meta {
  font-size: 12px;
  color: #a0a8b8;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 12px;
  color: #8a94a6;
}

.course-info {
  display: flex;
  justify-content: space-between;
  margin: 14px 0 0;
  font-size: 12px;
  color: #8a94a6;
}

.course-info span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.course-footer {
  padding: 6px 18px 18px;
}

.course-footer .el-button {
  width: 100%;
}

@media (max-width: 1200px) {
  .course-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 760px) {
  .course-grid {
    grid-template-columns: 1fr;
  }

  .search-input {
    width: 100%;
  }
}
</style>
