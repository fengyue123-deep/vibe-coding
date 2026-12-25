<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import ExamFormDialog from './ExamFormDialog.vue'
import ExamGradeDialog from './grade/ExamGradeDialog.vue'
import { loadExamList, deleteExam, updateExamStatus, loadExamFormOptions } from '@/api/exam'

// ---------- 搜索条件 ----------
const searchForm = reactive({
  examNameFuzzy: '',
  courseId: '',
  status: ''
})

const courseOptions = ref([])

// ---------- 列表数据 ----------
const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

// 全部列使用 minWidth，表格会按可用宽度自适应铺满，避免出现水平滚动条
const columns = [
  { prop: 'examName', label: '考试名称', minWidth: 150, align: 'center', slot: 'examName' },
  { prop: 'paperName', label: '考试试卷', minWidth: 130, align: 'center', slot: 'paperName' },
  { prop: 'courseName', label: '所属课程', minWidth: 100, align: 'center', slot: 'courseName' },
  { prop: 'classNames', label: '参考班级', minWidth: 130, align: 'center', slot: 'classNames' },
  { prop: 'startTime', label: '考试时间', minWidth: 190, align: 'center', slot: 'timeRange' },
  { prop: 'duration', label: '时长', minWidth: 84, align: 'center', slot: 'duration' },
  { prop: 'passScore', label: '及格分', minWidth: 80, align: 'center', slot: 'passScore' },
  { prop: 'status', label: '状态', minWidth: 90, align: 'center', slot: 'status' },
  { prop: 'operation', label: '操作', width: 190, align: 'center', slot: 'operation', fixed: 'right' }
]

// 分值展示：去掉无意义的小数位（5.00 -> 5，2.50 -> 2.5）
function formatScore(value) {
  const num = Number(value || 0)
  if (Number.isNaN(num)) return '0'
  return String(Math.round(num * 100) / 100)
}

async function loadOptions() {
  const options = await loadExamFormOptions()
  courseOptions.value = options.courses || []
}

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadExamList({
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
  searchForm.examNameFuzzy = ''
  searchForm.courseId = ''
  searchForm.status = ''
  handleSearch()
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

// ---------- 弹窗状态 ----------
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

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该考试吗？删除后不可恢复。', '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteExam(row.examId)
  ElMessage.success('删除成功')
  if (pageData.value.list.length === 1 && pageNo.value > 1) {
    pageNo.value -= 1
  }
  loadList()
}

// 列表内切换启用 / 停用：接口成功后再翻转开关
async function handleStatusChange(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  try {
    await updateExamStatus(row.examId, nextStatus)
    ElMessage.success(nextStatus === 1 ? '考试已启用' : '考试已停用')
    return true
  } catch (e) {
    return false
  }
}

function handleDialogSuccess() {
  dialogVisible.value = false
  loadList()
}

// 考试批阅弹窗
const gradeVisible = ref(false)
const gradeExamId = ref('')
const gradeExamName = ref('')

function handleGrade(exam) {
  if (!exam?.examId) return
  dialogVisible.value = false
  gradeExamId.value = exam.examId
  gradeExamName.value = exam.examName || ''
  gradeVisible.value = true
}

onMounted(() => {
  loadOptions()
  loadList()
})
</script>

<template>
  <div class="exam-page">
    <div class="page-main">
      <!-- 搜索卡片（el-row / el-col 栅格布局） -->
      <div class="card search-card">
        <div class="search-bar">
          <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
            <el-row :gutter="16">
              <el-col :span="6">
                <el-form-item label="考试名称">
                  <el-input
                    v-model="searchForm.examNameFuzzy"
                    placeholder="请输入考试名称"
                    clearable
                    @keyup.enter="handleSearch"
                    @clear="handleSearch"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="所属课程">
                  <el-select
                    v-model="searchForm.courseId"
                    placeholder="全部"
                    clearable
                    filterable
                    @change="handleSearch"
                  >
                    <el-option
                      v-for="item in courseOptions"
                      :key="item.courseId"
                      :label="item.courseName"
                      :value="item.courseId"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="状态">
                  <el-select
                    v-model="searchForm.status"
                    placeholder="全部"
                    clearable
                    filterable
                    @change="handleSearch"
                  >
                    <el-option label="启用" :value="1" />
                    <el-option label="停用" :value="0" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <div class="search-actions">
                  <el-button type="primary" @click="handleSearch">
                    <el-icon><Search /></el-icon>查询
                  </el-button>
                  <el-button @click="handleReset">
                    <el-icon><RefreshLeft /></el-icon>重置
                  </el-button>
                </div>
              </el-col>
            </el-row>
          </el-form>
          <el-button type="primary" class="add-btn" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增考试
          </el-button>
        </div>
      </div>

      <!-- 表格卡片（分页） -->
      <div class="card table-card">
        <BaseDataTable
          :columns="columns"
          :data="pageData"
          :loading="loading"
          :selection="false"
          row-key="examId"
          @page-change="handlePageChange"
        >
          <template #examName="{ row }">
            <span class="exam-name" :title="row.examName">{{ row.examName }}</span>
          </template>
          <template #paperName="{ row }">
            <el-tag
              v-if="row.paperName"
              type="info"
              effect="plain"
              size="small"
              class="cell-tag"
              :title="row.paperName"
            >
              {{ row.paperName }}
            </el-tag>
            <span v-else class="muted">-</span>
          </template>
          <template #courseName="{ row }">
            <el-tag v-if="row.courseName" type="primary" effect="light" size="small" class="cell-tag" :title="row.courseName">
              {{ row.courseName }}
            </el-tag>
            <el-tag v-else type="warning" effect="plain" size="small">跨课程统考</el-tag>
          </template>
          <template #classNames="{ row }">
            <template v-if="row.classNames && row.classNames.length">
              <!-- 班级过多时只展示前 2 个，hover 弹出完整班级列表 -->
              <el-popover
                v-if="row.classNames.length > 2"
                placement="top"
                trigger="hover"
                :width="240"
                :show-after="150"
                popper-class="exam-class-popover"
              >
                <template #reference>
                  <div class="class-tags">
                    <el-tag
                      v-for="(name, index) in row.classNames.slice(0, 2)"
                      :key="index"
                      size="small"
                      effect="plain"
                      type="info"
                      class="cell-tag"
                    >
                      {{ name }}
                    </el-tag>
                    <el-tag size="small" effect="plain" type="info" class="more-tag">
                      +{{ row.classNames.length - 2 }}
                    </el-tag>
                  </div>
                </template>
                <div class="class-popover">
                  <div class="class-popover-title">参考班级（{{ row.classNames.length }}）</div>
                  <div class="class-popover-list">
                    <span
                      v-for="(name, index) in row.classNames"
                      :key="index"
                      class="class-popover-item"
                    >
                      {{ name }}
                    </span>
                  </div>
                </div>
              </el-popover>
              <div v-else class="class-tags">
                <el-tag
                  v-for="(name, index) in row.classNames"
                  :key="index"
                  size="small"
                  effect="plain"
                  type="info"
                  class="cell-tag"
                  :title="name"
                >
                  {{ name }}
                </el-tag>
              </div>
            </template>
            <span v-else class="muted">-</span>
          </template>
          <template #timeRange="{ row }">
            <div class="time-cell">
              <div class="time-row">
                <span class="time-label start-label">开考</span>
                <span class="time-value">{{ row.startTime || '-' }}</span>
              </div>
              <div class="time-row">
                <span class="time-label end-label">截止</span>
                <span class="time-value">{{ row.endTime || '-' }}</span>
              </div>
            </div>
          </template>
          <template #duration="{ row }">
            <span :class="{ muted: !(row.duration > 0) }" class="nowrap">
              {{ row.duration > 0 ? `${row.duration}分钟` : '不限时' }}
            </span>
          </template>
          <template #passScore="{ row }">
            <span v-if="Number(row.passScore) > 0" class="score-text nowrap">
              {{ formatScore(row.passScore) }}<span class="score-unit">分</span>
            </span>
            <span v-else class="muted">不设</span>
          </template>
          <template #status="{ row }">
            <div class="status-cell">
              <el-switch
                v-model="row.status"
                :active-value="1"
                :inactive-value="0"
                :before-change="() => handleStatusChange(row)"
              />
              <span class="status-text" :class="{ muted: row.status !== 1 }">
                {{ row.status === 1 ? '启用' : '停用' }}
              </span>
            </div>
          </template>
          <template #operation="{ row }">
            <div class="operation-cell">
              <el-button link type="primary" @click="handleGrade(row)">批阅</el-button>
              <el-button link type="primary" @click="handleView(row)">查看</el-button>
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <!-- 考试表单弹窗 -->
    <ExamFormDialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :row="currentRow"
      @success="handleDialogSuccess"
      @grade="handleGrade"
    />

    <!-- 考试批阅弹窗 -->
    <ExamGradeDialog
      v-model="gradeVisible"
      :exam-id="gradeExamId"
      :exam-name="gradeExamName"
    />
  </div>
</template>

<style scoped lang="scss">
.exam-page {
  display: flex;
  flex-direction: column;
  height: 100%;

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
        justify-content: flex-end;
        flex-wrap: wrap;
        row-gap: 8px;
      }

      .add-btn {
        margin-left: auto;
        flex-shrink: 0;
      }
    }
  }

  .table-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    overflow: hidden;

    // 收窄单元格左右内边距，把宽度留给内容，减少水平滚动
    :deep(.el-table .cell) {
      padding: 0 8px;
    }

    // 固定行高，内容再多也不撑高行
    :deep(.el-table__body tr.el-table__row) {
      height: 56px;
    }

    :deep(.el-table__body td.el-table__cell) {
      height: 56px;
      padding: 8px 0;
      vertical-align: middle;
    }
  }

  // 单元格内标签超长时省略，hover 显示 title 查看全称
  .cell-tag {
    display: inline-flex;
    flex-shrink: 1;
    min-width: 0;
    max-width: 100%;

    :deep(.el-tag__content) {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .exam-name {
    display: block;
    font-weight: 600;
    color: var(--color-text-main);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .muted {
    color: var(--color-text-placeholder);
  }

  .nowrap {
    white-space: nowrap;
  }

  // 参考班级：单行展示，超出部分省略，由 hover 浮层展示完整列表
  .class-tags {
    display: flex;
    flex-wrap: nowrap;
    align-items: center;
    justify-content: center;
    gap: 4px;
    min-width: 0;
    overflow: hidden;
  }

  .more-tag {
    flex-shrink: 0;
  }

  .time-cell {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
    line-height: 1.5;

    .time-row {
      display: flex;
      align-items: center;
      gap: 6px;
    }

    .time-label {
      flex-shrink: 0;
      padding: 0 4px;
      font-size: 12px;
      line-height: 16px;
      border-radius: 2px;
    }

    // 开考：主色（蓝）
    .start-label {
      color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }

    // 截止：警示色（橙）
    .end-label {
      color: var(--el-color-warning-dark-2);
      background: var(--el-color-warning-light-9);
    }

    .time-value {
      font-size: 12px;
      color: var(--color-text-main);
      font-variant-numeric: tabular-nums;
      white-space: nowrap;
    }
  }

  .score-text {
    font-weight: 600;
    color: var(--color-text-main);

    .score-unit {
      margin-left: 1px;
      font-size: 12px;
      font-weight: 400;
      color: var(--color-text-regular);
    }
  }

  .status-cell {
    display: inline-flex;
    align-items: center;
    gap: 6px;

    .status-text {
      font-size: 12px;
      color: var(--color-text-regular);
    }
  }

  // 操作列：居中排列，去掉按钮默认外边距，hover 显示浅色胶囊底
  .operation-cell {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 2px;
    white-space: nowrap;
    overflow: hidden;

    :deep(.el-button) {
      margin-left: 0;
      padding: 2px 6px;
      height: 24px;
      font-size: 13px;
      border-radius: 4px;
      transition: background-color 0.2s;

      &:hover {
        background-color: var(--el-fill-color-light);
      }
    }
  }
}

// 参考班级浮层通过 teleport 渲染到 body，需使用全局样式
:global(.exam-class-popover) {
  padding: 10px 12px;
}

:global(.exam-class-popover .class-popover-title) {
  margin-bottom: 8px;
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text-main);
}

:global(.exam-class-popover .class-popover-list) {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  max-height: 180px;
  overflow-y: auto;
}

:global(.exam-class-popover .class-popover-item) {
  padding: 2px 8px;
  font-size: 12px;
  line-height: 18px;
  color: var(--color-text-regular);
  background: var(--color-bg);
  border-radius: 3px;
}
</style>
