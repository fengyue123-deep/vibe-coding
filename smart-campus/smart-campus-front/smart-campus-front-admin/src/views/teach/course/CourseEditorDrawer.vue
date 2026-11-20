<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDrawer from '@/components/BaseDrawer.vue'
import ChapterFormDialog from './ChapterFormDialog.vue'
import LessonFormDialog from './LessonFormDialog.vue'
import LessonResourcePanel from './LessonResourcePanel.vue'
import {
  getCourseDetail,
  loadChapterList,
  loadLessonList,
  loadLessonResourceList,
  saveCourseArrangement
} from '@/api/course'
import {
  courseTypeLabel,
  courseTypeTag,
  recordStatusLabel,
  recordStatusTag,
  resourceTypeLabel
} from './courseMeta'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  courseId: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'closed'])

const drawerVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const saving = ref(false)
// 草稿是否有未保存的修改
const dirty = ref(false)
const course = ref(null)
const chapters = ref([])
const lessonsByChapter = ref({})
const resourcesByLesson = ref({})
const currentLesson = ref(null)
const currentChapterId = ref('')

const drawerTitle = computed(() => '课程编排')

const courseSummary = computed(() => {
  if (!course.value) return ''
  return `${course.value.teacherName || '未分配'} · ${course.value.chapterCount || 0} 章 · ${course.value.lessonCount || 0} 课时`
})

function lessonsOf(chapterId) {
  return lessonsByChapter.value[chapterId] || []
}

function resourcesOf(lessonId) {
  return resourcesByLesson.value[lessonId] || []
}

function markDirty() {
  dirty.value = true
}

let draftSeed = 0
function draftId(prefix) {
  draftSeed += 1
  return `${prefix}_draft_${Date.now().toString(36)}${draftSeed}`
}

async function loadAll() {
  if (!props.courseId) return
  loading.value = true
  try {
    const [detail, chapterList] = await Promise.all([
      getCourseDetail(props.courseId),
      loadChapterList(props.courseId)
    ])
    course.value = detail
    chapters.value = chapterList
    const groups = await Promise.all(
      chapterList.map(async (chapter) => [chapter.chapterId, await loadLessonList(chapter.chapterId)])
    )
    lessonsByChapter.value = Object.fromEntries(groups)
    const allLessons = Object.values(lessonsByChapter.value).flat()
    const resourceGroups = await Promise.all(
      allLessons.map(async (lesson) => [lesson.lessonId, await loadLessonResourceList(lesson.lessonId)])
    )
    resourcesByLesson.value = Object.fromEntries(resourceGroups)
    dirty.value = false
    // 保留当前选中课时（课时可能已被编辑），不存在则清空
    if (currentLesson.value) {
      const exist = allLessons.find((item) => item.lessonId === currentLesson.value.lessonId)
      currentLesson.value = exist || null
    }
    if (!currentLesson.value) {
      const firstChapter = chapterList.find((chapter) => lessonsOf(chapter.chapterId).length)
      if (firstChapter) {
        selectLesson(lessonsOf(firstChapter.chapterId)[0], firstChapter.chapterId)
      }
    }
  } finally {
    loading.value = false
  }
}

function selectLesson(lesson, chapterId) {
  currentLesson.value = lesson
  currentChapterId.value = chapterId
}

// ---------- 拖拽排序 ----------
// 原生 HTML5 拖拽：章节可整体排序；课时可在章节内排序、也可跨章节移动
const dragChapterId = ref('')
const dragLesson = ref(null)
const dropChapterId = ref('')
const dropChapterPos = ref('')
const dropLessonKey = ref('')
const dropLessonPos = ref('')
const dropLessonListId = ref('')

function clearDragState() {
  dragChapterId.value = ''
  dragLesson.value = null
  dropChapterId.value = ''
  dropChapterPos.value = ''
  dropLessonKey.value = ''
  dropLessonPos.value = ''
  dropLessonListId.value = ''
}

function isDropAfter(event) {
  const rect = event.currentTarget.getBoundingClientRect()
  return event.clientY - rect.top > rect.height / 2
}

function handleChapterDragStart(event, chapter) {
  dragChapterId.value = chapter.chapterId
  dragLesson.value = null
  event.dataTransfer.effectAllowed = 'move'
  event.dataTransfer.setData('text/plain', chapter.chapterId)
}

function handleChapterDragOver(event, chapter) {
  if (!dragChapterId.value) return
  event.preventDefault()
  event.stopPropagation()
  dropChapterId.value = chapter.chapterId
  dropChapterPos.value = isDropAfter(event) ? 'after' : 'before'
}

function handleChapterDrop(event, chapter) {
  if (!dragChapterId.value) return
  event.preventDefault()
  event.stopPropagation()
  const sourceId = dragChapterId.value
  const pos = dropChapterPos.value
  clearDragState()
  const oldOrder = chapters.value.map((item) => item.chapterId)
  const sourceIndex = oldOrder.indexOf(sourceId)
  if (sourceIndex < 0) return
  const ids = oldOrder.filter((id) => id !== sourceId)
  const targetIndex = ids.indexOf(chapter.chapterId)
  if (targetIndex < 0) return
  ids.splice(targetIndex + (pos === 'after' ? 1 : 0), 0, sourceId)
  if (ids.every((id, index) => id === oldOrder[index])) return
  // 草稿内即时调整顺序，保存时统一落库
  const [source] = chapters.value.splice(sourceIndex, 1)
  chapters.value.splice(ids.indexOf(sourceId), 0, source)
  chapters.value.forEach((item, index) => {
    item.sortOrder = index + 1
  })
  markDirty()
}

function handleLessonDragStart(event, lesson, chapterId) {
  dragLesson.value = { lessonId: lesson.lessonId, chapterId }
  dragChapterId.value = ''
  event.dataTransfer.effectAllowed = 'move'
  event.dataTransfer.setData('text/plain', lesson.lessonId)
}

function handleLessonDragOver(event, lesson, chapterId) {
  if (!dragLesson.value) return
  event.preventDefault()
  event.stopPropagation()
  dropLessonKey.value = `${chapterId}:${lesson.lessonId}`
  dropLessonPos.value = isDropAfter(event) ? 'after' : 'before'
  dropLessonListId.value = ''
}

// 草稿内移动课时：先从原章节取出，再插入目标章节，保存时统一落库
function applyLessonMove(moved, targetChapterId, insertIndex) {
  let lesson = null
  Object.values(lessonsByChapter.value).some((list) => {
    const index = list.findIndex((item) => item.lessonId === moved.lessonId)
    if (index < 0) return false
    lesson = list.splice(index, 1)[0]
    return true
  })
  if (!lesson) return
  if (!lessonsByChapter.value[targetChapterId]) {
    lessonsByChapter.value[targetChapterId] = []
  }
  const targetList = lessonsByChapter.value[targetChapterId]
  targetList.splice(Math.min(insertIndex, targetList.length), 0, lesson)
  lesson.chapterId = targetChapterId
  Object.values(lessonsByChapter.value).forEach((list) => {
    list.forEach((item, index) => {
      item.sortOrder = index + 1
    })
  })
  if (currentLesson.value && currentLesson.value.lessonId === lesson.lessonId) {
    currentChapterId.value = targetChapterId
  }
  markDirty()
}

function handleLessonDrop(event, lesson, chapterId) {
  if (!dragLesson.value) return
  event.preventDefault()
  event.stopPropagation()
  const moved = dragLesson.value
  const pos = dropLessonPos.value
  clearDragState()
  const siblings = lessonsOf(chapterId).filter((item) => item.lessonId !== moved.lessonId)
  const targetIndex = siblings.findIndex((item) => item.lessonId === lesson.lessonId)
  if (targetIndex < 0) return
  const insertIndex = targetIndex + (pos === 'after' ? 1 : 0)
  const originIndex = lessonsOf(chapterId).findIndex((item) => item.lessonId === moved.lessonId)
  if (moved.chapterId === chapterId && originIndex === insertIndex) return
  applyLessonMove(moved, chapterId, insertIndex)
}

function handleLessonListDragOver(event, chapterId) {
  if (!dragLesson.value) return
  event.preventDefault()
  event.stopPropagation()
  dropLessonListId.value = chapterId
  dropLessonKey.value = ''
}

function handleLessonListDrop(event, chapterId) {
  if (!dragLesson.value) return
  event.preventDefault()
  event.stopPropagation()
  const moved = dragLesson.value
  clearDragState()
  const siblings = lessonsOf(chapterId).filter((item) => item.lessonId !== moved.lessonId)
  const insertIndex = siblings.length
  const originIndex = lessonsOf(chapterId).findIndex((item) => item.lessonId === moved.lessonId)
  if (moved.chapterId === chapterId && originIndex === insertIndex) return
  applyLessonMove(moved, chapterId, insertIndex)
}

// ---------- 章节弹窗 ----------
const chapterDialogVisible = ref(false)
const chapterDialogMode = ref('create')
const chapterRow = ref(null)
const chapterDefaultSort = ref(1)

function handleAddChapter() {
  chapterDialogMode.value = 'create'
  chapterRow.value = null
  chapterDefaultSort.value = chapters.value.length + 1
  chapterDialogVisible.value = true
}

function handleEditChapter(chapter) {
  chapterDialogMode.value = 'edit'
  chapterRow.value = chapter
  chapterDialogVisible.value = true
}

// 将章节移动到指定排序位（1 基），并重排所有章节 sortOrder
function moveChapterToSortOrder(chapter, sortOrder) {
  const from = chapters.value.indexOf(chapter)
  if (from >= 0) chapters.value.splice(from, 1)
  const target = Math.max(0, Math.min((Number(sortOrder) || chapters.value.length + 1) - 1, chapters.value.length))
  chapters.value.splice(target, 0, chapter)
  chapters.value.forEach((item, index) => {
    item.sortOrder = index + 1
  })
}

// 章节表单提交：仅在草稿中增改，保存时统一落库
function handleChapterSubmit(payload) {
  if (chapterDialogMode.value === 'edit' && chapterRow.value) {
    Object.assign(chapterRow.value, payload)
    moveChapterToSortOrder(chapterRow.value, payload.sortOrder)
  } else {
    const chapter = {
      chapterId: draftId('chapter'),
      courseId: props.courseId,
      chapterName: payload.chapterName,
      description: payload.description,
      sortOrder: payload.sortOrder
    }
    chapters.value.push(chapter)
    lessonsByChapter.value[chapter.chapterId] = []
    moveChapterToSortOrder(chapter, payload.sortOrder)
  }
  chapterDialogVisible.value = false
  markDirty()
}

async function handleDeleteChapter(chapter) {
  try {
    await ElMessageBox.confirm(
      `确定删除章节「${chapter.chapterName}」吗？其下课时与资源关联将一并删除。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  const removedLessons = lessonsOf(chapter.chapterId)
  removedLessons.forEach((lesson) => {
    delete resourcesByLesson.value[lesson.lessonId]
    if (currentLesson.value && currentLesson.value.lessonId === lesson.lessonId) {
      currentLesson.value = null
      currentChapterId.value = ''
    }
  })
  delete lessonsByChapter.value[chapter.chapterId]
  chapters.value = chapters.value.filter((item) => item.chapterId !== chapter.chapterId)
  chapters.value.forEach((item, index) => {
    item.sortOrder = index + 1
  })
  markDirty()
}

// ---------- 课时弹窗 ----------
const lessonDialogVisible = ref(false)
const lessonDialogMode = ref('create')
const lessonRow = ref(null)
const lessonChapterId = ref('')
const lessonDefaultSort = ref(1)

function handleAddLesson(chapter) {
  lessonDialogMode.value = 'create'
  lessonRow.value = null
  lessonChapterId.value = chapter.chapterId
  lessonDefaultSort.value = lessonsOf(chapter.chapterId).length + 1
  lessonDialogVisible.value = true
}

function handleEditLesson(lesson, chapterId) {
  lessonDialogMode.value = 'edit'
  lessonRow.value = lesson
  lessonChapterId.value = chapterId || lesson.chapterId
  lessonDialogVisible.value = true
}

// 将课时移动到指定排序位（1 基），并重排该章节内所有课时 sortOrder
function moveLessonToSortOrder(list, lesson, sortOrder) {
  const from = list.indexOf(lesson)
  if (from >= 0) list.splice(from, 1)
  const target = Math.max(0, Math.min((Number(sortOrder) || list.length + 1) - 1, list.length))
  list.splice(target, 0, lesson)
  list.forEach((item, index) => {
    item.sortOrder = index + 1
  })
}

// 课时表单提交：仅在草稿中增改，保存时统一落库
function handleLessonSubmit(payload) {
  const chapterId = lessonChapterId.value
  if (!lessonsByChapter.value[chapterId]) {
    lessonsByChapter.value[chapterId] = []
  }
  const list = lessonsByChapter.value[chapterId]
  if (lessonDialogMode.value === 'edit' && lessonRow.value) {
    Object.assign(lessonRow.value, payload)
    moveLessonToSortOrder(list, lessonRow.value, payload.sortOrder)
  } else {
    const lesson = {
      lessonId: draftId('lesson'),
      courseId: props.courseId,
      chapterId,
      lessonName: payload.lessonName,
      description: payload.description,
      sortOrder: payload.sortOrder,
      status: payload.status
    }
    list.push(lesson)
    moveLessonToSortOrder(list, lesson, payload.sortOrder)
    selectLesson(lesson, chapterId)
  }
  lessonDialogVisible.value = false
  markDirty()
}

async function handleDeleteLesson(lesson, chapterId) {
  try {
    await ElMessageBox.confirm(
      `确定删除课时「${lesson.lessonName}」吗？其关联的资源将被移除。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  const list = lessonsByChapter.value[chapterId] || []
  const index = list.findIndex((item) => item.lessonId === lesson.lessonId)
  if (index >= 0) list.splice(index, 1)
  list.forEach((item, i) => {
    item.sortOrder = i + 1
  })
  delete resourcesByLesson.value[lesson.lessonId]
  if (currentLesson.value && currentLesson.value.lessonId === lesson.lessonId) {
    currentLesson.value = null
    currentChapterId.value = ''
  }
  markDirty()
}

// ---------- 课时资源（草稿） ----------
function handleAddResources({ resourceType, items }) {
  if (!currentLesson.value) return
  const lessonId = currentLesson.value.lessonId
  if (!resourcesByLesson.value[lessonId]) resourcesByLesson.value[lessonId] = []
  const list = resourcesByLesson.value[lessonId]
  let added = 0
  let hasPrimary = list.some((item) => item.resourceType === resourceType && item.isPrimary === 1)
  items.forEach((raw) => {
    if (list.some((item) => item.resourceType === resourceType && item.resourceId === raw.resourceId)) return
    // 视频/课件首个资源默认设为主资源
    const isPrimary = resourceType !== 3 && !hasPrimary ? 1 : 0
    if (isPrimary) hasPrimary = true
    list.push({
      id: draftId('cr'),
      lessonId,
      resourceType,
      resourceId: raw.resourceId,
      resourceName: raw.resourceName,
      duration: raw.duration,
      fileExt: raw.fileExt,
      fileSize: raw.fileSize,
      questionCount: raw.questionCount,
      totalScore: raw.totalScore,
      isPrimary,
      sortOrder: list.length + 1
    })
    added += 1
  })
  if (!added) {
    ElMessage.info('所选资源已关联，无需重复添加')
    return
  }
  markDirty()
  ElMessage.success(`已关联 ${added} 项${resourceTypeLabel(resourceType)}`)
}

function handleRemoveResource(item) {
  if (!currentLesson.value) return
  const list = resourcesOf(currentLesson.value.lessonId)
  const index = list.findIndex((row) => row.id === item.id)
  if (index >= 0) list.splice(index, 1)
  list.forEach((row, i) => {
    row.sortOrder = i + 1
  })
  markDirty()
}

function handleSetPrimaryResource(item) {
  if (!currentLesson.value) return
  resourcesOf(currentLesson.value.lessonId).forEach((row) => {
    if (row.resourceType === item.resourceType) {
      row.isPrimary = row.id === item.id ? 1 : 0
    }
  })
  markDirty()
}

// ---------- 保存 / 关闭 ----------
async function handleSave() {
  if (!props.courseId) return
  saving.value = true
  try {
    await saveCourseArrangement({
      courseId: props.courseId,
      chapters: chapters.value,
      lessons: Object.values(lessonsByChapter.value).flat(),
      resources: Object.values(resourcesByLesson.value).flat()
    })
    dirty.value = false
    ElMessage.success('保存成功')
    await loadAll()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function handleClose() {
  if (dirty.value) {
    try {
      await ElMessageBox.confirm('当前修改尚未保存，确定关闭吗？', '关闭确认', {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      })
    } catch (e) {
      return
    }
  }
  drawerVisible.value = false
}

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) return
    course.value = null
    chapters.value = []
    lessonsByChapter.value = {}
    resourcesByLesson.value = {}
    currentLesson.value = null
    currentChapterId.value = ''
    dirty.value = false
    await loadAll()
  }
)

// BaseDrawer 未透传 el-drawer 的 closed 事件，这里自行监听关闭
watch(drawerVisible, (visible) => {
  if (!visible) emit('closed')
})
</script>

<template>
  <BaseDrawer
    v-model="drawerVisible"
    :title="drawerTitle"
    size="88%"
    content-padding="0"
    :show-cancel="false"
    :show-close="false"
  >
    <div v-loading="loading" class="editor-layout">
      <!-- 左侧：章节 / 课时 -->
      <aside class="chapter-panel">
        <div class="course-brief" v-if="course">
          <div class="course-name">{{ course.courseName }}</div>
          <div class="course-meta">
            <el-tag :type="courseTypeTag(course.courseType)" effect="light" size="small">
              {{ courseTypeLabel(course.courseType) }}
            </el-tag>
            <el-tag :type="recordStatusTag(course.recordStatus)" effect="light" size="small">
              {{ recordStatusLabel(course.recordStatus) }}
            </el-tag>
            <span class="course-summary">{{ courseSummary }}</span>
          </div>
        </div>

        <div class="panel-header">
          <span class="panel-title">
            章节与课时
            <span class="panel-tip">可拖拽排序</span>
          </span>
          <el-button type="primary" size="small" @click="handleAddChapter">
            <el-icon><Plus /></el-icon>新增章节
          </el-button>
        </div>

        <div class="chapter-list">
          <div
            v-for="chapter in chapters"
            :key="chapter.chapterId"
            class="chapter-item"
            :class="{
              'is-dragging': dragChapterId === chapter.chapterId,
              'drag-over-before': dropChapterId === chapter.chapterId && dropChapterPos === 'before',
              'drag-over-after': dropChapterId === chapter.chapterId && dropChapterPos === 'after'
            }"
            @dragover="handleChapterDragOver($event, chapter)"
            @drop="handleChapterDrop($event, chapter)"
          >
            <div
              class="chapter-head"
              draggable="true"
              title="拖拽调整章节顺序"
              @dragstart="handleChapterDragStart($event, chapter)"
              @dragend="clearDragState"
            >
              <div class="chapter-title" :title="chapter.chapterName">
                <span class="drag-handle">
                  <el-icon><Rank /></el-icon>
                </span>
                <el-icon><Folder /></el-icon>
                <span class="chapter-name">{{ chapter.chapterName }}</span>
                <el-tag size="small" type="info" effect="plain">
                  {{ lessonsOf(chapter.chapterId).length }} 课时
                </el-tag>
              </div>
              <div class="chapter-actions">
                <el-button link type="primary" size="small" @click="handleAddLesson(chapter)">加课时</el-button>
                <el-button link type="primary" size="small" @click="handleEditChapter(chapter)">编辑</el-button>
                <el-button link type="danger" size="small" @click="handleDeleteChapter(chapter)">删除</el-button>
              </div>
            </div>
            <div
              class="lesson-list"
              :class="{ 'drop-append': dropLessonListId === chapter.chapterId }"
              @dragover="handleLessonListDragOver($event, chapter.chapterId)"
              @drop="handleLessonListDrop($event, chapter.chapterId)"
            >
              <div
                v-for="lesson in lessonsOf(chapter.chapterId)"
                :key="lesson.lessonId"
                class="lesson-item"
                :class="{
                  active: currentLesson && currentLesson.lessonId === lesson.lessonId,
                  'is-dragging': dragLesson && dragLesson.lessonId === lesson.lessonId,
                  'drag-over-before': dropLessonKey === `${chapter.chapterId}:${lesson.lessonId}` && dropLessonPos === 'before',
                  'drag-over-after': dropLessonKey === `${chapter.chapterId}:${lesson.lessonId}` && dropLessonPos === 'after'
                }"
                draggable="true"
                @click="selectLesson(lesson, chapter.chapterId)"
                @dragstart="handleLessonDragStart($event, lesson, chapter.chapterId)"
                @dragend="clearDragState"
                @dragover="handleLessonDragOver($event, lesson, chapter.chapterId)"
                @drop="handleLessonDrop($event, lesson, chapter.chapterId)"
              >
                <span class="drag-handle" title="拖拽调整课时顺序">
                  <el-icon><Rank /></el-icon>
                </span>
                <div class="lesson-main">
                  <span class="lesson-name" :title="lesson.lessonName">{{ lesson.lessonName }}</span>
                  <el-tag
                    :type="lesson.status === 1 ? 'success' : 'danger'"
                    effect="plain"
                    size="small"
                  >
                    {{ lesson.status === 1 ? '启用' : '停用' }}
                  </el-tag>
                </div>
                <div class="lesson-actions" @click.stop>
                  <el-button link type="primary" size="small" @click="handleEditLesson(lesson, chapter.chapterId)">编辑</el-button>
                  <el-button link type="danger" size="small" @click="handleDeleteLesson(lesson, chapter.chapterId)">删除</el-button>
                </div>
              </div>
              <div v-if="!lessonsOf(chapter.chapterId).length" class="lesson-empty">暂无课时</div>
            </div>
          </div>
          <el-empty v-if="!chapters.length" description="暂无章节，请先新增章节" :image-size="80" />
        </div>
      </aside>

      <!-- 右侧：课时资源 -->
      <section class="lesson-panel">
        <LessonResourcePanel
          v-if="currentLesson"
          :key="currentLesson.lessonId"
          :lesson="currentLesson"
          :resources="resourcesOf(currentLesson.lessonId)"
          @edit-lesson="handleEditLesson(currentLesson, currentChapterId)"
          @add-resources="handleAddResources"
          @remove-resource="handleRemoveResource"
          @set-primary="handleSetPrimaryResource"
        />
        <div v-else class="lesson-placeholder">
          <el-empty description="请选择左侧课时，管理其关联的视频、课件与课后习题" />
        </div>
      </section>
    </div>

    <template #footer>
      <el-tag v-if="dirty" type="warning" effect="plain">有未保存的修改</el-tag>
      <el-button @click="handleClose">关 闭</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">保 存</el-button>
    </template>
  </BaseDrawer>

  <!-- 章节表单 -->
  <ChapterFormDialog
    v-model="chapterDialogVisible"
    :mode="chapterDialogMode"
    :row="chapterRow"
    :default-sort-order="chapterDefaultSort"
    @submit="handleChapterSubmit"
  />

  <!-- 课时表单 -->
  <LessonFormDialog
    v-model="lessonDialogVisible"
    :mode="lessonDialogMode"
    :row="lessonRow"
    :default-sort-order="lessonDefaultSort"
    @submit="handleLessonSubmit"
  />
</template>

<style scoped lang="scss">
.editor-layout {
  display: flex;
  height: 100%;
  min-height: 0;
  background: var(--color-bg);

  .chapter-panel {
    display: flex;
    flex-direction: column;
    width: 380px;
    flex-shrink: 0;
    min-height: 0;
    padding: 16px;
    gap: 12px;
    background: var(--color-white);
    border-right: 1px solid var(--color-border);

    .course-brief {
      padding: 12px;
      background: var(--color-primary-bg);
      border-radius: var(--radius-base);

      .course-name {
        font-size: 15px;
        font-weight: 600;
        color: var(--color-text-main);
      }

      .course-meta {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        gap: 6px;
        margin-top: 6px;

        .course-summary {
          font-size: 12px;
          color: var(--color-text-regular);
        }
      }
    }

    .panel-header {
      display: flex;
      align-items: center;
      justify-content: space-between;

      .panel-title {
        display: inline-flex;
        align-items: baseline;
        gap: 6px;
        font-size: 14px;
        font-weight: 600;
        color: var(--color-text-main);

        .panel-tip {
          font-size: 12px;
          font-weight: 400;
          color: var(--color-text-placeholder);
        }
      }
    }

    .drag-handle {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      color: var(--color-text-placeholder);
      cursor: grab;

      &:hover {
        color: var(--color-primary);
      }

      &:active {
        cursor: grabbing;
      }
    }

    .chapter-list {
      flex: 1;
      min-height: 0;
      overflow-x: hidden;
      overflow-y: auto;
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    .chapter-item {
      border: 1px solid var(--color-border);
      border-radius: var(--radius-base);
      overflow: hidden;
      transition: box-shadow 0.15s, opacity 0.15s;

      &.is-dragging {
        opacity: 0.5;
      }

      &.drag-over-before {
        box-shadow: inset 0 3px 0 var(--color-primary);
      }

      &.drag-over-after {
        box-shadow: inset 0 -3px 0 var(--color-primary);
      }

      .chapter-head {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 8px;
        padding: 8px 10px;
        background: var(--color-bg);

        .chapter-title {
          display: flex;
          align-items: center;
          gap: 6px;
          flex: 1;
          min-width: 0;

          .chapter-name {
            flex: 1;
            min-width: 0;
            font-size: 13px;
            font-weight: 600;
            color: var(--color-text-main);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }

        .chapter-actions {
          display: flex;
          align-items: center;
          flex-shrink: 0;

          :deep(.el-button + .el-button) {
            margin-left: 4px;
          }
        }
      }

      .lesson-list {
        padding: 4px 6px 6px;
        border-radius: var(--radius-base);
        transition: box-shadow 0.15s, background 0.15s;

        &.drop-append {
          background: var(--color-primary-bg);
          box-shadow: inset 0 0 0 1px var(--color-primary);
        }
      }

      .lesson-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 8px;
        padding: 6px 8px;
        border-radius: 4px;
        cursor: pointer;
        transition: box-shadow 0.15s, opacity 0.15s;

        & + .lesson-item {
          margin-top: 2px;
        }

        &:hover {
          background: var(--color-bg);
        }

        &.active {
          background: var(--color-primary-bg);
        }

        &.is-dragging {
          opacity: 0.4;
        }

        &.drag-over-before {
          box-shadow: inset 0 2px 0 var(--color-primary);
        }

        &.drag-over-after {
          box-shadow: inset 0 -2px 0 var(--color-primary);
        }

        .lesson-main {
          display: flex;
          align-items: center;
          gap: 6px;
          flex: 1;
          min-width: 0;

          .lesson-name {
            flex: 1;
            min-width: 0;
            font-size: 13px;
            color: var(--color-text-main);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }

        .lesson-actions {
          display: flex;
          align-items: center;
          flex-shrink: 0;
          opacity: 0;
          transition: opacity 0.2s;
        }

        &:hover .lesson-actions,
        &.active .lesson-actions {
          opacity: 1;
        }
      }

      .lesson-empty {
        padding: 8px;
        font-size: 12px;
        text-align: center;
        color: var(--color-text-placeholder);
      }
    }
  }

  .lesson-panel {
    flex: 1;
    min-width: 0;
    min-height: 0;
    padding: 16px;
    overflow: hidden;
  }

  .lesson-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 100%;
  }
}
</style>
