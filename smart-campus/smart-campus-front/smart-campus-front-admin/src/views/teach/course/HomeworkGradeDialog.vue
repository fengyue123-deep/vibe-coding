<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import BaseDialog from '@/components/BaseDialog.vue'
import HomeworkAnswerDialog from './HomeworkAnswerDialog.vue'
import { loadCourseHomeworkTree, loadHomeworkSubmitList } from '@/api/homework'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  courseId: {
    type: String,
    default: ''
  },
  courseName: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const dialogTitle = computed(() =>
  props.courseName ? `课后习题批改 - ${props.courseName}` : '课后习题批改'
)

// ---------- 章节 / 课时 / 习题树 ----------
const treeLoading = ref(false)
const chapters = ref([])
const selectedChapter = ref(null)
const selectedLesson = ref(null)
const selectedCourseResourceId = ref('')

const selectedHomework = computed(() => {
  const homeworks = selectedLesson.value?.homeworks || []
  return homeworks.find((item) => item.courseResourceId === selectedCourseResourceId.value) || null
})

async function loadTree() {
  if (!props.courseId) return
  treeLoading.value = true
  try {
    chapters.value = await loadCourseHomeworkTree(props.courseId)
    selectDefault()
  } finally {
    treeLoading.value = false
  }
}

function selectDefault() {
  for (const chapter of chapters.value) {
    if (!chapter.hasHomework) continue
    const lesson = (chapter.lessons || []).find(
      (item) => item.hasHomework && item.homeworks && item.homeworks.length
    )
    if (lesson) {
      selectLesson(chapter, lesson)
      return
    }
  }
  selectedChapter.value = null
  selectedLesson.value = null
  selectedCourseResourceId.value = ''
  resetListState()
}

function selectLesson(chapter, lesson) {
  selectedChapter.value = chapter
  selectedLesson.value = lesson
  selectedCourseResourceId.value = lesson.homeworks?.[0]?.courseResourceId || ''
  searchForm.studentNameFuzzy = ''
  searchForm.status = ''
  handleSearch()
}

function handleChapterClick(chapter) {
  if (!chapter.hasHomework) return
  const lesson = (chapter.lessons || []).find(
    (item) => item.hasHomework && item.homeworks && item.homeworks.length
  )
  if (lesson) {
    selectLesson(chapter, lesson)
  }
}

function handleLessonClick(chapter, lesson) {
  if (!lesson.hasHomework) return
  selectLesson(chapter, lesson)
}

function handleHomeworkChange() {
  searchForm.studentNameFuzzy = ''
  searchForm.status = ''
  handleSearch()
}

// ---------- 学生提交情况 ----------
function createEmptyPage() {
  return { totalCount: 0, pageSize: 10, pageNo: 1, pageTotal: 0, list: [] }
}

const searchForm = reactive({
  studentNameFuzzy: '',
  status: ''
})

const statusMeta = {
  0: { text: '未提交', type: 'info' },
  1: { text: '待批阅', type: 'warning' },
  2: { text: '批阅完成', type: 'success' }
}

const columns = [
  { prop: 'studentNo', label: '学号', minWidth: 100, align: 'center' },
  { prop: 'studentName', label: '姓名', minWidth: 84, align: 'center', slot: 'studentName' },
  { prop: 'className', label: '班级', minWidth: 100, align: 'center' },
  { prop: 'status', label: '提交状态', width: 88, align: 'center', slot: 'status' },
  { prop: 'submitTime', label: '提交时间', minWidth: 150, align: 'center', slot: 'submitTime' },
  { prop: 'objectiveScore', label: '客观题', width: 76, align: 'center', slot: 'objectiveScore' },
  { prop: 'subjectiveScore', label: '主观题', width: 96, align: 'center', slot: 'subjectiveScore' },
  { prop: 'score', label: '总分', width: 72, align: 'center', slot: 'score' },
  { prop: 'operation', label: '操作', width: 80, align: 'center', slot: 'operation', fixed: 'right' }
]

const listLoading = ref(false)
const pageData = ref(createEmptyPage())
const pageNo = ref(1)
const pageSize = ref(10)

function formatScore(value) {
  if (value === undefined || value === null || value === '') return '-'
  return String(Math.round(Number(value) * 100) / 100)
}

function resetListState() {
  pageNo.value = 1
  pageData.value = createEmptyPage()
}

async function loadList() {
  if (!selectedCourseResourceId.value) {
    resetListState()
    return
  }
  listLoading.value = true
  try {
    pageData.value = await loadHomeworkSubmitList({
      courseResourceId: selectedCourseResourceId.value,
      status: searchForm.status === '' ? null : searchForm.status,
      studentNameFuzzy: searchForm.studentNameFuzzy,
      pageNo: pageNo.value,
      pageSize: pageSize.value
    })
  } finally {
    listLoading.value = false
  }
}

function handleSearch() {
  pageNo.value = 1
  loadList()
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

// ---------- 答卷批阅 ----------
const answerVisible = ref(false)
const currentSubmitId = ref('')

function handleOpenAnswer(row) {
  if (row.status === 0) {
    ElMessage.info('该学生尚未提交该课后习题')
    return
  }
  currentSubmitId.value = row.submitId
  answerVisible.value = true
}

function handleGraded() {
  loadList()
}

function resetAll() {
  chapters.value = []
  selectedChapter.value = null
  selectedLesson.value = null
  selectedCourseResourceId.value = ''
  searchForm.studentNameFuzzy = ''
  searchForm.status = ''
  resetListState()
  answerVisible.value = false
  currentSubmitId.value = ''
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      loadTree()
    } else {
      resetAll()
    }
  }
)
</script>

<template>
  <BaseDialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="1200px"
    top="5vh"
    :show-cancel="false"
    content-padding="0"
  >
    <div v-loading="treeLoading" class="homework-grade">
      <!-- 左侧：章节 / 课时 / 习题 -->
      <aside class="tree-panel">
        <div class="tree-title">章节 · 课时</div>
        <div v-if="!treeLoading && !chapters.length" class="tree-empty">该课程暂无章节</div>
        <div v-else class="tree-body">
          <div v-for="chapter in chapters" :key="chapter.chapterId" class="chapter">
            <div
              class="chapter-head"
              :class="{
                clickable: chapter.hasHomework,
                disabled: !chapter.hasHomework,
                active: selectedChapter?.chapterId === chapter.chapterId
              }"
              @click="handleChapterClick(chapter)"
            >
              <span class="chapter-name" :title="chapter.chapterName">
                {{ chapter.chapterName }}
              </span>
              <el-tag v-if="chapter.hasHomework" size="small" type="success" effect="light">
                有习题
              </el-tag>
              <span v-else class="node-muted">无习题</span>
            </div>
            <div class="lesson-list">
              <div
                v-for="lesson in chapter.lessons"
                :key="lesson.lessonId"
                class="lesson-item"
                :class="{
                  clickable: lesson.hasHomework,
                  disabled: !lesson.hasHomework,
                  active: selectedLesson?.lessonId === lesson.lessonId
                }"
                @click="handleLessonClick(chapter, lesson)"
              >
                <span class="lesson-name" :title="lesson.lessonName">
                  {{ lesson.lessonName }}
                </span>
                <span v-if="lesson.hasHomework" class="lesson-count">
                  {{ lesson.homeworks.length }} 份
                </span>
                <span v-else class="node-muted">无</span>
              </div>
              <div v-if="!chapter.lessons || !chapter.lessons.length" class="lesson-empty">
                暂无课时
              </div>
            </div>
          </div>
        </div>
      </aside>

      <!-- 右侧：学生提交情况 -->
      <section class="content-panel">
        <div class="content-header">
          <div class="content-title">
            <div class="homework-name">
              {{ selectedHomework ? selectedHomework.homeworkName : '请先在左侧选择课后习题' }}
            </div>
            <div v-if="selectedHomework" class="homework-sub">
              {{ selectedChapter?.chapterName }} / {{ selectedLesson?.lessonName }}
              · 共 {{ selectedHomework.questionCount ?? 0 }} 题
              · 满分 {{ formatScore(selectedHomework.totalScore) }} 分
            </div>
          </div>
          <el-select
            v-if="selectedLesson && selectedLesson.homeworks.length > 1"
            v-model="selectedCourseResourceId"
            class="homework-select"
            @change="handleHomeworkChange"
          >
            <el-option
              v-for="item in selectedLesson.homeworks"
              :key="item.courseResourceId"
              :label="item.homeworkName"
              :value="item.courseResourceId"
            />
          </el-select>
        </div>

        <template v-if="selectedHomework">
          <div class="filter-bar">
            <el-input
              v-model="searchForm.studentNameFuzzy"
              class="filter-input"
              placeholder="搜索学生姓名"
              clearable
              @keyup.enter="handleSearch"
              @clear="handleSearch"
            />
            <el-select
              v-model="searchForm.status"
              class="filter-select"
              placeholder="全部状态"
              clearable
              filterable
              @change="handleSearch"
            >
              <el-option label="未提交" :value="0" />
              <el-option label="待批阅" :value="1" />
              <el-option label="批阅完成" :value="2" />
            </el-select>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </div>

          <div class="table-wrap">
            <BaseDataTable
              :columns="columns"
              :data="pageData"
              :loading="listLoading"
              :selection="false"
              row-key="studentId"
              @page-change="handlePageChange"
            >
              <template #studentName="{ row }">
                <span class="student-link" @click="handleOpenAnswer(row)">
                  {{ row.studentName || '-' }}
                </span>
              </template>
              <template #status="{ row }">
                <el-tag :type="statusMeta[row.status]?.type || 'info'" size="small" effect="light">
                  {{ statusMeta[row.status]?.text || '-' }}
                </el-tag>
              </template>
              <template #submitTime="{ row }">
                <span class="nowrap">{{ row.submitTime || '-' }}</span>
              </template>
              <template #objectiveScore="{ row }">
                <span>{{ row.status === 0 ? '-' : formatScore(row.objectiveScore) }}</span>
              </template>
              <template #subjectiveScore="{ row }">
                <span v-if="row.status === 0">-</span>
                <span v-else class="score-text">
                  {{ formatScore(row.subjectiveScore) }}
                  <el-tag
                    v-if="row.subjectivePending > 0"
                    type="warning"
                    size="small"
                    effect="plain"
                    class="pending-tag"
                  >
                    待批 {{ row.subjectivePending }}
                  </el-tag>
                </span>
              </template>
              <template #score="{ row }">
                <span class="score-text total">
                  {{ row.status === 0 ? '-' : formatScore(row.score) }}
                </span>
              </template>
              <template #operation="{ row }">
                <el-button
                  v-if="row.status !== 0"
                  link
                  type="primary"
                  @click="handleOpenAnswer(row)"
                >
                  {{ row.status === 2 ? '查看' : '批阅' }}
                </el-button>
                <span v-else class="op-muted">-</span>
              </template>
            </BaseDataTable>
          </div>
        </template>
        <div v-else class="content-empty">
          <el-empty description="请选择左侧含有课后习题的章节或课时" />
        </div>
      </section>
    </div>

    <template #footer="{ close }">
      <el-button @click="close">关 闭</el-button>
    </template>
  </BaseDialog>

  <HomeworkAnswerDialog
    v-model="answerVisible"
    :submit-id="currentSubmitId"
    @success="handleGraded"
  />
</template>

<style scoped lang="scss">
.homework-grade {
  display: flex;
  height: 620px;
  max-height: calc(100vh - 140px);
  min-height: 420px;
}

.tree-panel {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  width: 280px;
  min-height: 0;
  background: var(--color-bg);
  border-right: 1px solid var(--color-border);

  .tree-title {
    flex-shrink: 0;
    padding: 14px 16px;
    font-size: 14px;
    font-weight: 600;
    color: var(--color-text-main);
    border-bottom: 1px solid var(--color-border);
  }

  .tree-body {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    padding: 10px 10px 16px;
  }

  .tree-empty {
    padding: 40px 0;
    font-size: 13px;
    color: var(--color-text-placeholder);
    text-align: center;
  }

  .chapter {
    margin-bottom: 8px;
    background: var(--color-white);
    border-radius: 8px;
    overflow: hidden;
  }

  .chapter-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    padding: 10px 12px;
    font-size: 14px;
    font-weight: 600;
    color: var(--color-text-main);
    transition: background 0.2s;

    &.clickable {
      cursor: pointer;

      &:hover {
        background: var(--el-color-primary-light-9);
      }
    }

    &.active {
      color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }

    &.disabled {
      color: var(--color-text-placeholder);
      cursor: not-allowed;
    }
  }

  .chapter-name {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .lesson-list {
    padding: 2px 8px 8px;
  }

  .lesson-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    padding: 8px 10px 8px 16px;
    margin-top: 2px;
    font-size: 13px;
    color: var(--color-text-regular);
    border-radius: 6px;
    transition: background 0.2s;

    &.clickable {
      cursor: pointer;

      &:hover {
        background: var(--el-color-primary-light-9);
      }
    }

    &.active {
      color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }

    &.disabled {
      color: var(--color-text-placeholder);
      cursor: not-allowed;
    }
  }

  .lesson-name {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .lesson-count {
    flex-shrink: 0;
    font-size: 12px;
    color: var(--el-color-success);
  }

  .node-muted {
    flex-shrink: 0;
    font-size: 12px;
    font-weight: 400;
    color: var(--color-text-placeholder);
  }

  .lesson-empty {
    padding: 8px 10px;
    font-size: 12px;
    color: var(--color-text-placeholder);
  }
}

.content-panel {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  min-height: 0;
  padding: 16px;
  gap: 12px;

  .content-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
    flex-shrink: 0;
  }

  .content-title {
    min-width: 0;
  }

  .homework-name {
    font-size: 16px;
    font-weight: 600;
    color: var(--color-text-main);
  }

  .homework-sub {
    margin-top: 4px;
    font-size: 12px;
    color: var(--color-text-regular);
  }

  .homework-select {
    flex-shrink: 0;
    width: 220px;
  }

  .filter-bar {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    gap: 10px;

    .filter-input {
      width: 180px;
    }

    .filter-select {
      width: 140px;
    }
  }

  .table-wrap {
    display: flex;
    flex: 1;
    min-height: 0;
  }

  .content-empty {
    display: flex;
    flex: 1;
    align-items: center;
    justify-content: center;
  }

  .nowrap {
    white-space: nowrap;
  }

  .student-link {
    color: var(--el-color-primary);
    cursor: pointer;

    &:hover {
      text-decoration: underline;
    }
  }

  .score-text {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-weight: 600;
    color: var(--color-text-main);

    &.total {
      color: var(--el-color-primary);
    }
  }

  .pending-tag {
    font-weight: 400;
  }

  .op-muted {
    color: var(--color-text-placeholder);
  }
}
</style>
