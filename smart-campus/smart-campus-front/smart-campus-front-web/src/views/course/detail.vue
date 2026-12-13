<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { downloadCourseDoc, getCourseCover, getCourseInfo } from '@/api/course'
import CourseVideoPlayer from '@/components/CourseVideoPlayer.vue'
import { getResourceIcon } from '@/utils/resourceIcon'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const course = ref(null)
const activeLesson = ref(null)
const treeRef = ref(null)
const coverUrl = ref('')

function clearCover() {
  if (coverUrl.value) {
    URL.revokeObjectURL(coverUrl.value)
    coverUrl.value = ''
  }
}

// 课程封面为二进制流，需带 studentToken 请求后生成 blob URL
async function loadCover(coverResourceId) {
  if (!coverResourceId) {
    return
  }
  try {
    const response = await getCourseCover(coverResourceId)
    const contentType = response.headers?.['content-type'] || ''
    if (!contentType.startsWith('image/')) {
      return
    }
    clearCover()
    coverUrl.value = URL.createObjectURL(response.data)
  } catch (e) {
    // 封面加载失败时保留渐变占位
  }
}

const activeChapterName = computed(() => {
  if (!course.value || !activeLesson.value) {
    return ''
  }
  const chapter = (course.value.chapters || []).find((item) =>
    (item.lessons || []).some((lesson) => lesson.lessonId === activeLesson.value.lessonId)
  )
  return chapter ? chapter.chapterName : ''
})

// 当前课时的主视频资源
const activeVideo = computed(() => {
  const resources = activeLesson.value?.resources || []
  return (
    resources.find((item) => item.resourceType === 1 && item.isPrimary === 1) ||
    resources.find((item) => item.resourceType === 1) ||
    null
  )
})

// 当前课时的课件资料（按文件类型匹配 assets 图标）
const activeDocs = computed(() =>
  (activeLesson.value?.resources || [])
    .filter((item) => item.resourceType === 2)
    .map((item) => ({ ...item, icon: getResourceIcon(item.fileExt) }))
)

// 当前课时的课后习题
const activeExercises = computed(() =>
  (activeLesson.value?.resources || []).filter((item) => item.resourceType === 3)
)

// 章节 → 课时 两级树
const treeData = computed(() => {
  if (!course.value) {
    return []
  }
  return (course.value.chapters || []).map((chapter) => ({
    id: chapter.chapterId,
    label: chapter.chapterName,
    progress: chapter.progress ?? 0,
    isChapter: true,
    lesson: null,
    children: (chapter.lessons || []).map((lesson) => ({
      id: lesson.lessonId,
      label: lesson.lessonName,
      progress: lesson.progress ?? 0,
      completed: Boolean(lesson.completed),
      isChapter: false,
      lesson
    }))
  }))
})

function treeIcon(data) {
  if (data.isChapter) {
    return 'icon-chapter'
  }
  return data.completed ? 'icon-completed' : 'icon-progress'
}

function handleNodeClick(data) {
  if (data?.lesson) {
    activeLesson.value = data.lesson
  }
}

// 播放器上报后同步当前课时进度，目录 / 进度环实时更新
// 旧课时收尾结算的进度可能晚于课时切换到达，需按课时ID过滤，避免污染当前课时
function handlePlayerProgress(payload) {
  if (!activeLesson.value || !payload || payload.lessonId !== activeLesson.value.lessonId) {
    return
  }
  activeLesson.value.progress = payload.progress
  activeLesson.value.completed = Boolean(payload.completed)
  activeLesson.value.lastPosition = payload.position
}

function findResumeLesson(data) {
  const lessons = (data.chapters || []).flatMap((chapter) => chapter.lessons || [])
  if (!lessons.length) {
    return null
  }
  return (
    lessons.find((lesson) => lesson.progress > 0 && lesson.progress < 100) ||
    lessons.find((lesson) => !lesson.completed) ||
    lessons[0]
  )
}

function formatSize(bytes) {
  if (!bytes) {
    return '大小未知'
  }
  const mb = bytes / 1024 / 1024
  return mb >= 1 ? `${mb.toFixed(1)} MB` : `${Math.max(1, Math.round(bytes / 1024))} KB`
}

function docSub(doc) {
  return `${(doc.fileExt || '文件').toUpperCase()} · ${formatSize(doc.fileSize)}`
}

// 课后习题副标题：题数 · 总分（批阅完成后附加已得分）
function exerciseSub(item) {
  const count = item.questionCount ?? 0
  const score = item.totalScore ?? 0
  const base = `${count} 题 · 共 ${score} 分`
  if (item.homeworkStatus === 2 && item.homeworkScore != null) {
    return `${base} · 已得 ${item.homeworkScore} 分`
  }
  return base
}

// 课后习题作答状态：未作答 / 待批阅 / 已完成
function exerciseAction(item) {
  if (item.homeworkStatus === 2) {
    return { text: '查看结果', cls: 'is-done' }
  }
  if (item.homeworkStatus === 1) {
    return { text: '待批阅', cls: 'is-pending' }
  }
  return { text: '开始练习', cls: '' }
}

// 进入课后习题作答（使用 course_resource.id 作为作答标识）
function openHomework(item) {
  if (!course.value || !item?.id) {
    return
  }
  router.push(`/courses/${course.value.courseId}/homework/${item.id}`)
}

async function handleDownloadDoc(doc) {
  try {
    const response = await downloadCourseDoc(doc.resourceId)
    const blob = response.data
    // 后端业务异常仍以 JSON 返回，需识别后提示，避免下载成错误文件
    if (blob?.type?.includes('application/json')) {
      const res = JSON.parse(await blob.text())
      ElMessage.error(res.info || '课件下载失败')
      return
    }
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = doc.resourceName || '课程课件'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
  } catch (e) {
    // 请求拦截器已提示
  }
}

async function fetchDetail() {
  loading.value = true
  clearCover()
  try {
    const data = await getCourseInfo(route.params.courseId)
    course.value = data
    activeLesson.value = findResumeLesson(data)
    loadCover(data.coverResourceId)
    await nextTick()
    if (activeLesson.value) {
      treeRef.value?.setCurrentKey(activeLesson.value.lessonId)
    }
  } finally {
    loading.value = false
  }
}

function handleBack() {
  router.push('/courses')
}

watch(
  () => route.params.courseId,
  (courseId) => {
    if (courseId) {
      fetchDetail()
    }
  },
  { immediate: true }
)

onBeforeUnmount(clearCover)
</script>

<template>
  <div v-loading="loading" class="study-page">
    <template v-if="course">
      <button class="back-btn" @click="handleBack">
        <i class="iconfont icon-arrow-left"></i>
        返回课程
      </button>

      <section class="study-header">
        <img v-if="coverUrl" class="header-cover-image" :src="coverUrl" alt="课程封面" />
        <div class="header-mask"></div>
        <div class="header-main">
          <div class="header-tags">
            <span class="header-tag">{{ course.courseType === 2 ? '选修' : '必修' }}</span>
            <span class="header-tag ghost">{{ course.credit ?? 0 }} 学分</span>
          </div>
          <h1>{{ course.courseName }}</h1>
          <div class="header-meta">
            <span><i class="iconfont icon-menu-user"></i>{{ course.teacherName || '待定' }}</span>
            <span><i class="iconfont icon-chapter"></i>{{ course.chapterCount ?? 0 }} 章 · {{ course.lessonCount ?? 0 }} 课时</span>
            <span><i class="iconfont icon-time"></i>总学时 {{ course.totalHours ?? 0 }}</span>
          </div>
        </div>
      </section>

      <div class="study-body">
        <section class="player-panel">
          <CourseVideoPlayer
            :resource-id="activeVideo?.resourceId || ''"
            :title="activeLesson?.lessonName || ''"
            :course-id="course?.courseId || ''"
            :lesson-id="activeLesson?.lessonId || ''"
            :last-position="activeLesson?.lastPosition ?? 0"
            @progress="handlePlayerProgress"
          />
          <div v-if="activeLesson" class="player-info">
            <div class="player-main">
              <p class="player-chapter">{{ activeChapterName }}</p>
              <h2>{{ activeLesson.lessonName }}</h2>
              <p class="player-desc">{{ activeLesson.description || '暂无课时说明' }}</p>
            </div>
            <div class="player-progress">
              <el-progress
                type="circle"
                :percentage="activeLesson.progress ?? 0"
                :width="88"
                :stroke-width="8"
              >
                <template #default="{ percentage }">
                  <span class="mini-progress">{{ percentage }}%</span>
                </template>
              </el-progress>
              <span class="player-progress-label">{{ activeLesson.completed ? '已学完' : '学习进度' }}</span>
            </div>
          </div>
          <el-empty v-else description="请选择右侧课时开始学习" :image-size="90" />

          <div class="course-intro">
            <h3>课程简介</h3>
            <p>{{ course.description || '暂无课程简介' }}</p>
          </div>
        </section>

        <aside class="side-panel">
          <section class="panel progress-panel">
            <div class="panel-header">
              <h2>学习进度</h2>
              <span class="panel-tip">共 {{ course.chapterCount ?? 0 }} 章</span>
            </div>
            <div class="progress-main">
              <el-progress
                type="dashboard"
                :percentage="course.progress ?? 0"
                :width="110"
                :stroke-width="9"
              >
                <template #default="{ percentage }">
                  <span class="progress-value">{{ percentage }}%</span>
                  <span class="progress-caption">课程进度</span>
                </template>
              </el-progress>
              <div class="progress-stats">
                <div class="stat">
                  <span class="stat-label">已学时长</span>
                  <span class="stat-value">{{ course.learnHours ?? 0 }} 小时</span>
                </div>
                <div class="stat">
                  <span class="stat-label">总学时</span>
                  <span class="stat-value">{{ course.totalHours ?? 0 }} 学时</span>
                </div>
                <div class="stat">
                  <span class="stat-label">课时数量</span>
                  <span class="stat-value">{{ course.lessonCount ?? 0 }} 节</span>
                </div>
              </div>
            </div>
          </section>

          <section class="panel catalog-panel">
            <div class="panel-header">
              <h2>课程目录</h2>
              <span class="panel-tip">{{ course.chapterCount ?? 0 }} 章</span>
            </div>
            <el-tree
              v-if="treeData.length"
              ref="treeRef"
              :data="treeData"
              node-key="id"
              highlight-current
              default-expand-all
              :expand-on-click-node="false"
              :props="{ children: 'children', label: 'label' }"
              class="catalog-tree"
              @node-click="handleNodeClick"
            >
              <template #default="{ data }">
                <div class="tree-node" :class="{ 'is-chapter': data.isChapter }">
                  <i class="iconfont tree-icon" :class="treeIcon(data)"></i>
                  <span class="tree-label">{{ data.label }}</span>
                  <span class="tree-meta" :class="{ done: data.completed }">
                    {{ data.isChapter ? `${data.progress}%` : data.completed ? '已学完' : `${data.progress}%` }}
                  </span>
                </div>
              </template>
            </el-tree>
            <p v-else class="panel-empty">课程目录正在制作中</p>
          </section>

          <section class="panel resource-panel">
            <div class="panel-header">
              <h2>课件资料</h2>
              <span class="panel-tip">{{ activeDocs.length }} 个</span>
            </div>
            <div v-if="activeDocs.length" class="doc-list">
              <div v-for="doc in activeDocs" :key="doc.id" class="doc-item">
                <img class="doc-image" :src="doc.icon" :alt="doc.fileExt || '文件'" />
                <div class="doc-info">
                  <p class="doc-name">{{ doc.resourceName }}</p>
                  <p class="doc-sub">{{ docSub(doc) }}</p>
                </div>
                <el-button class="doc-download" text type="primary" @click="handleDownloadDoc(doc)">
                  下载
                </el-button>
              </div>
            </div>
            <p v-else class="panel-empty">本节暂无课件资料</p>
          </section>

          <section class="panel resource-panel">
            <div class="panel-header">
              <h2>课后习题</h2>
              <span class="panel-tip">{{ activeExercises.length }} 个</span>
            </div>
            <div v-if="activeExercises.length" class="doc-list">
              <div
                v-for="item in activeExercises"
                :key="item.id"
                class="doc-item exercise-item"
                :class="exerciseAction(item).cls"
                @click="openHomework(item)"
              >
                <div class="doc-icon theme-orange">
                  <i
                    class="iconfont"
                    :class="item.homeworkStatus === 2 ? 'icon-completed' : item.homeworkStatus === 1 ? 'icon-time' : 'icon-homework'"
                  ></i>
                </div>
                <div class="doc-info">
                  <p class="doc-name">{{ item.resourceName }}</p>
                  <p class="doc-sub">{{ exerciseSub(item) }}</p>
                </div>
                <span class="doc-enter" :class="exerciseAction(item).cls">
                  {{ exerciseAction(item).text }}
                </span>
              </div>
            </div>
            <p v-else class="panel-empty">本节暂无课后习题</p>
          </section>
        </aside>
      </div>
    </template>
  </div>
</template>

<style scoped>
.study-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-height: 300px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  gap: 6px;
  padding: 8px 16px;
  font-size: 13px;
  color: #3c4657;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #e6ecf5;
  border-radius: 20px;
  transition: all 0.2s;
}

.back-btn:hover {
  color: #2f6bff;
  border-color: #c7deff;
}

.study-header {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 140px;
  padding: 0 44px;
  overflow: hidden;
  color: #ffffff;
  border-radius: 18px;
  background: linear-gradient(120deg, #2f6bff 0%, #1f4e99 100%);
  box-shadow: 0 16px 36px rgba(31, 78, 153, 0.2);
}

/* 课程封面作为右侧背景图，左侧渐隐与渐变底色融合 */
.header-cover-image {
  position: absolute;
  top: 0;
  right: 0;
  width: 40%;
  height: 100%;
  object-fit: cover;
  object-position: right center;
  opacity: 0.92;
  mask-image: linear-gradient(90deg, transparent 0%, #000 42%);
  -webkit-mask-image: linear-gradient(90deg, transparent 0%, #000 42%);
}

.header-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(23, 58, 116, 0.9) 0%, rgba(23, 58, 116, 0.45) 50%, rgba(23, 58, 116, 0) 72%);
}

.header-main {
  position: relative;
  z-index: 1;
  max-width: 520px;
  min-width: 0;
}

.header-tags {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.header-tag {
  padding: 4px 14px;
  font-size: 13px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.22);
}

.header-tag.ghost {
  background: rgba(255, 255, 255, 0.12);
}

.study-header h1 {
  margin: 0 0 12px;
  font-size: 30px;
  line-height: 1.3;
}

.header-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  font-size: 15px;
  color: rgba(255, 255, 255, 0.86);
}

.header-meta span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.study-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 380px;
  gap: 20px;
  align-items: start;
}

.player-panel {
  padding: 18px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.player-info {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 18px 4px 2px;
}

.player-main {
  min-width: 0;
}

.player-chapter {
  margin: 0 0 6px;
  font-size: 13px;
  color: #8a94a6;
}

.player-main h2 {
  margin: 0 0 8px;
  font-size: 20px;
  color: #24304a;
}

.player-desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: #6b7688;
}

.player-progress {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex-shrink: 0;
  gap: 6px;
}

.mini-progress {
  font-size: 16px;
  font-weight: 600;
  color: #1f4e99;
}

.player-progress-label {
  font-size: 12px;
  color: #8a94a6;
}

.course-intro {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed #eef2f8;
}

.course-intro h3 {
  margin: 0 0 8px;
  font-size: 15px;
  color: #24304a;
}

.course-intro p {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: #6b7688;
}

.side-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.panel {
  padding: 18px 20px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.panel-header h2 {
  margin: 0;
  font-size: 16px;
  color: #24304a;
}

.panel-tip {
  font-size: 12px;
  color: #8a94a6;
}

.panel-empty {
  margin: 0;
  padding: 16px;
  font-size: 13px;
  color: #a0a8b8;
  text-align: center;
  background: #f9fbff;
  border-radius: 12px;
}

.progress-main {
  display: flex;
  align-items: center;
  gap: 18px;
}

.progress-value {
  display: block;
  font-size: 22px;
  font-weight: 700;
  color: #1f4e99;
}

.progress-caption {
  display: block;
  font-size: 12px;
  color: #8a94a6;
}

.progress-stats {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 8px;
}

.stat {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  padding: 6px 12px;
  background: #f7faff;
  border-radius: 8px;
}

.stat-label {
  font-size: 12px;
  color: #8a94a6;
}

.stat-value {
  font-size: 14px;
  font-weight: 600;
  color: #1f4e99;
}

.catalog-tree {
  --el-tree-node-hover-bg-color: #f2f7ff;
}

.catalog-tree :deep(.el-tree-node__content) {
  height: 34px;
  border-radius: 8px;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  min-width: 0;
  padding-right: 4px;
}

.tree-node.is-chapter {
  color: #1f4e99;
  font-weight: 600;
}

.tree-icon {
  font-size: 14px;
  color: #2f6bff;
}

.tree-node.is-chapter .tree-icon {
  color: #1f4e99;
}

.tree-label {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  font-size: 13px;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.tree-meta {
  flex-shrink: 0;
  font-size: 12px;
  font-weight: 400;
  color: #8a94a6;
}

.tree-meta.done {
  color: #12b886;
}

.doc-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.doc-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  background: #f9fbff;
  border: 1px solid #eef2f8;
  border-radius: 12px;
}

.doc-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  color: #12b886;
  background: #e6f8f1;
  border-radius: 10px;
}

.doc-icon .iconfont {
  font-size: 18px;
}

.doc-icon.theme-orange {
  color: #f59f00;
  background: #fff5e0;
}

.doc-image {
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  object-fit: contain;
}

.doc-info {
  flex: 1;
  min-width: 0;
}

.doc-name {
  margin: 0 0 4px;
  overflow: hidden;
  font-size: 13px;
  color: #24304a;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.doc-sub {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.doc-download {
  flex-shrink: 0;
  padding: 4px 8px;
}

.exercise-item {
  cursor: pointer;
  transition: all 0.2s;
}

.exercise-item:hover:not(.is-done):not(.is-pending) {
  background: #fff8ec;
  border-color: #ffe0a8;
}

.exercise-item.is-done:hover,
.exercise-item.is-pending:hover {
  box-shadow: 0 4px 12px rgba(31, 78, 153, 0.08);
}

.doc-enter {
  flex-shrink: 0;
  padding: 4px 10px;
  font-size: 12px;
  color: #f59f00;
  background: #fff5e0;
  border-radius: 10px;
}

.doc-enter.is-done {
  color: #0f9d6b;
  background: #e6f8f1;
}

.doc-enter.is-pending {
  color: #2f6bff;
  background: #eef4ff;
}

.exercise-item.is-done {
  background: #f2fbf7;
  border-color: #cdeee0;
}

.exercise-item.is-done .doc-icon {
  color: #12b886;
  background: #e6f8f1;
}

.exercise-item.is-pending {
  background: #f3f8ff;
  border-color: #d6e6ff;
}

.exercise-item.is-pending .doc-icon {
  color: #2f6bff;
  background: #eef4ff;
}

@media (max-width: 1100px) {
  .study-body {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .study-header {
    min-height: 180px;
    padding: 24px;
  }

  .header-cover-image {
    width: 100%;
    opacity: 0.3;
  }
}
</style>
