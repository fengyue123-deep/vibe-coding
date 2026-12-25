<script setup>
import { onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import CourseFormDialog from './CourseFormDialog.vue'
import CourseEditorDrawer from './CourseEditorDrawer.vue'
import HomeworkGradeDialog from './HomeworkGradeDialog.vue'
import { loadCourseList, deleteCourse, updateCourseStatus } from '@/api/course'
import { getResourceCover } from '@/api/resource'
import {
  COURSE_TYPES,
  RECORD_STATUS_OPTIONS,
  courseTypeLabel,
  courseTypeTag,
  recordStatusLabel,
  recordStatusTag
} from './courseMeta'

// ---------- 搜索条件 ----------
const searchForm = reactive({
  courseNameFuzzy: '',
  courseType: '',
  recordStatus: '',
  status: ''
})

// ---------- 列表数据 ----------
const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const columns = [
  { prop: 'coverResourceId', label: '封面', width: 216, align: 'center', slot: 'cover' },
  { prop: 'courseName', label: '课程名称', minWidth: 180 },
  { prop: 'courseType', label: '类型', width: 90, align: 'center', slot: 'courseType' },
  {
    prop: 'classNames',
    label: '所属班级',
    minWidth: 180,
    formatter: (row) => (row.classNames && row.classNames.length ? row.classNames.join('、') : '-')
  },
  {
    prop: 'chapterCount',
    label: '章节/课时',
    width: 100,
    align: 'center',
    formatter: (row) => `${row.chapterCount || 0} / ${row.lessonCount || 0}`
  },
  { prop: 'recordStatus', label: '录制状态', width: 100, align: 'center', slot: 'recordStatus' },
  { prop: 'status', label: '状态', width: 80, align: 'center', slot: 'status' },
  { prop: 'createTime', label: '创建时间', width: 180, sortable: true },
  { prop: 'operation', label: '操作', width: 180, align: 'center', slot: 'operation', fixed: 'right' }
]

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadCourseList({
      ...searchForm,
      pageNo: pageNo.value,
      pageSize: pageSize.value
    })
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNo.value = 1
  loadList()
}

function handleReset() {
  searchForm.courseNameFuzzy = ''
  searchForm.courseType = ''
  searchForm.recordStatus = ''
  searchForm.status = ''
  handleSearch()
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

// ---------- 课程封面 ----------
// 封面接口带鉴权，不能直接作为 <img src>：先拉取 Blob，再生成临时 URL
const coverMap = reactive({})
let coverLoadToken = 0

function revokeCovers() {
  Object.keys(coverMap).forEach((courseId) => {
    URL.revokeObjectURL(coverMap[courseId])
    delete coverMap[courseId]
  })
}

async function loadCover(row, token) {
  try {
    const response = await getResourceCover(row.coverResourceId)
    const blob = response.data
    if (!(blob instanceof Blob) || blob.type.includes('application/json')) return
    const url = URL.createObjectURL(blob)
    if (token !== coverLoadToken) {
      URL.revokeObjectURL(url)
      return
    }
    const previous = coverMap[row.courseId]
    coverMap[row.courseId] = url
    if (previous) URL.revokeObjectURL(previous)
  } catch (e) {
    // 封面不存在或加载失败时展示占位图
  }
}

watch(
  () => pageData.value.list,
  (list) => {
    coverLoadToken += 1
    revokeCovers()
    ;(list || []).filter((row) => !!row.coverResourceId).forEach((row) => loadCover(row, coverLoadToken))
  }
)

onBeforeUnmount(() => {
  coverLoadToken += 1
  revokeCovers()
})

// ---------- 表单弹窗 ----------
const dialogVisible = ref(false)
const dialogMode = ref('create')
const currentRow = ref(null)

function handleAdd() {
  dialogMode.value = 'create'
  currentRow.value = null
  dialogVisible.value = true
}

function handleView(row) {
  dialogMode.value = 'view'
  currentRow.value = row
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogMode.value = 'edit'
  currentRow.value = row
  dialogVisible.value = true
}

function handleDialogSuccess() {
  dialogVisible.value = false
  loadList()
}

// ---------- 课程编排 ----------
const editorVisible = ref(false)
const editorCourseId = ref('')

function handleArrange(row) {
  editorCourseId.value = row.courseId
  editorVisible.value = true
}

function handleEditorClosed() {
  loadList()
}

// ---------- 课后习题批改 ----------
const homeworkVisible = ref(false)
const homeworkCourseId = ref('')
const homeworkCourseName = ref('')

function handleHomework(row) {
  homeworkCourseId.value = row.courseId
  homeworkCourseName.value = row.courseName
  homeworkVisible.value = true
}

// ---------- 启用 / 停用 ----------
const statusUpdating = reactive(new Set())

async function handleStatusChange(row, checked) {
  const nextStatus = checked ? 1 : 0
  statusUpdating.add(row.courseId)
  try {
    await updateCourseStatus({ courseId: row.courseId, status: nextStatus })
    row.status = nextStatus
    ElMessage.success(nextStatus === 1 ? '课程已启用' : '课程已停用')
  } finally {
    statusUpdating.delete(row.courseId)
  }
}

// ---------- 删除 ----------
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除课程「${row.courseName}」吗？其章节、课时与资源关联将一并删除。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await deleteCourse(row.courseId)
  ElMessage.success('删除成功')
  if (pageData.value.list.length === 1 && pageNo.value > 1) {
    pageNo.value -= 1
  }
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div class="course-page">
    <div class="page-main">
      <!-- 搜索卡片 -->
      <div class="card search-card">
        <div class="search-bar">
          <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
            <el-row :gutter="16">
              <el-col :span="6">
                <el-form-item label="课程名称">
                  <el-input
                    v-model="searchForm.courseNameFuzzy"
                    placeholder="请输入课程名称"
                    clearable
                    @keyup.enter="handleSearch"
                    @clear="handleSearch"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="课程类型">
                  <el-select v-model="searchForm.courseType" placeholder="全部" clearable filterable @change="handleSearch">
                    <el-option
                      v-for="item in COURSE_TYPES"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="录制状态">
                  <el-select v-model="searchForm.recordStatus" placeholder="全部" clearable filterable @change="handleSearch">
                    <el-option
                      v-for="item in RECORD_STATUS_OPTIONS"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="状态">
                  <el-select v-model="searchForm.status" placeholder="全部" clearable filterable @change="handleSearch">
                    <el-option label="启用" :value="1" />
                    <el-option label="停用" :value="0" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
          <div class="search-actions">
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>查询
            </el-button>
            <el-button @click="handleReset">
              <el-icon><RefreshLeft /></el-icon>重置
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增课程
            </el-button>
          </div>
        </div>
      </div>

      <!-- 表格卡片 -->
      <div class="card table-card">
        <BaseDataTable
          :columns="columns"
          :data="pageData"
          :loading="loading"
          :selection="false"
          row-key="courseId"
          @page-change="handlePageChange"
        >
          <template #cover="{ row }">
            <div class="course-cover">
              <el-image
                v-if="coverMap[row.courseId]"
                :src="coverMap[row.courseId]"
                :preview-src-list="[coverMap[row.courseId]]"
                preview-teleported
                fit="cover"
                class="cover-image"
              />
              <div v-else class="cover-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </div>
          </template>
          <template #courseType="{ row }">
            <el-tag :type="courseTypeTag(row.courseType)" effect="light">
              {{ courseTypeLabel(row.courseType) }}
            </el-tag>
          </template>
          <template #recordStatus="{ row }">
            <el-tag :type="recordStatusTag(row.recordStatus)" effect="light">
              {{ recordStatusLabel(row.recordStatus) }}
            </el-tag>
          </template>
          <template #status="{ row }">
            <el-switch
              :model-value="row.status === 1"
              :loading="statusUpdating.has(row.courseId)"
              @change="(val) => handleStatusChange(row, val)"
            />
          </template>
          <template #operation="{ row }">
            <div class="operation-rows">
              <div class="operation-row">
                <el-button link type="primary" @click="handleView(row)">查看</el-button>
                <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
              </div>
              <div class="operation-row">
                <el-button link type="primary" @click="handleArrange(row)">课程编排</el-button>
                <el-button link type="primary" @click="handleHomework(row)">作业批改</el-button>
              </div>
            </div>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <!-- 课程表单弹窗 -->
    <CourseFormDialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :row="currentRow"
      @success="handleDialogSuccess"
    />

    <!-- 课程编排抽屉 -->
    <CourseEditorDrawer
      v-model="editorVisible"
      :course-id="editorCourseId"
      @closed="handleEditorClosed"
    />

    <!-- 课后习题批改弹窗 -->
    <HomeworkGradeDialog
      v-model="homeworkVisible"
      :course-id="homeworkCourseId"
      :course-name="homeworkCourseName"
    />
  </div>
</template>

<style scoped lang="scss">
.course-page {
  display: flex;
  flex-direction: column;
  height: 100%;

  // 列表主体单独成列，避免零高度的弹窗根节点参与 gap 计算
  .page-main {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    gap: 16px;
  }

  .card {
    background: var(--color-white);
    border-radius: var(--radius-base);
    box-shadow: var(--shadow-base);
    padding: 16px;
  }

  .search-card {
    flex-shrink: 0;

    .search-bar {
      display: flex;
      align-items: flex-start;
      flex-wrap: wrap;
      gap: 12px;

      .search-form {
        flex: 1;
        min-width: 0;

        :deep(.el-row) {
          row-gap: 12px;
        }

        :deep(.el-form-item) {
          margin-bottom: 0;
          width: 100%;
        }

        :deep(.el-input),
        :deep(.el-select) {
          width: 100%;
        }
      }

      .search-actions {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        flex-shrink: 0;
        gap: 12px;

        :deep(.el-button + .el-button) {
          margin-left: 0;
        }
      }
    }
  }

  .table-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    overflow: hidden;

    // 表格字体整体放大
    :deep(.el-table) {
      font-size: 15px;
    }

    :deep(.el-table th.el-table__cell) {
      font-size: 15px;
    }

    // 加高表格行，便于展示课程封面
    :deep(.el-table__body td.el-table__cell) {
      padding: 20px 0;
    }

    .course-cover {
      display: inline-flex;
      width: 180px;
      height: 100px;
      border-radius: 6px;
      overflow: hidden;
      background: var(--color-bg);
      border: 1px solid var(--color-border);

      .cover-image {
        display: block;
        width: 100%;
        height: 100%;
      }

      .cover-placeholder {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 100%;
        height: 100%;
        font-size: 32px;
        color: var(--color-text-placeholder);
      }
    }

    // 操作列按钮分两行展示，避免列宽过宽
    .operation-rows {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 6px;
    }

    .operation-row {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;

      :deep(.el-button + .el-button) {
        margin-left: 0;
      }
    }
  }
}
</style>
