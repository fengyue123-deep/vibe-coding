<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import BaseDataTable from '@/components/BaseDataTable.vue'
import GradeDetailDialog from './GradeDetailDialog.vue'
import { loadPaperSubmitList } from '@/api/paperSubmit'
import { getExamDetail } from '@/api/exam'

const route = useRoute()
const router = useRouter()

const examId = route.params.examId
const examName = ref('')

const searchForm = reactive({
  status: ''
})

const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const statusMeta = {
  0: { text: '作答中', type: 'info' },
  1: { text: '待批阅', type: 'warning' },
  2: { text: '批阅完成', type: 'success' }
}

const columns = [
  { prop: 'studentNo', label: '学号', minWidth: 120, align: 'center', slot: 'studentNo' },
  { prop: 'studentName', label: '姓名', minWidth: 100, align: 'center', slot: 'studentName' },
  { prop: 'className', label: '班级', minWidth: 120, align: 'center', slot: 'className' },
  { prop: 'submitTime', label: '提交时间', minWidth: 170, align: 'center', slot: 'submitTime' },
  { prop: 'objectiveScore', label: '客观题', minWidth: 80, align: 'center', slot: 'objectiveScore' },
  { prop: 'subjectiveScore', label: '主观题', minWidth: 80, align: 'center', slot: 'subjectiveScore' },
  { prop: 'score', label: '总分', minWidth: 80, align: 'center', slot: 'score' },
  { prop: 'status', label: '状态', minWidth: 96, align: 'center', slot: 'status' },
  { prop: 'operation', label: '操作', width: 120, align: 'center', slot: 'operation', fixed: 'right' }
]

function formatScore(value) {
  if (value === undefined || value === null || value === '') return '-'
  return String(Math.round(Number(value) * 100) / 100)
}

async function loadExamName() {
  try {
    const detail = await getExamDetail(examId)
    examName.value = detail.examName || ''
  } catch (e) {
    examName.value = ''
  }
}

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadPaperSubmitList({
      examId,
      status: searchForm.status === '' ? null : searchForm.status,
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
  searchForm.status = ''
  handleSearch()
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

function handleBack() {
  router.push('/teach-business/exam')
}

// ---------- 批阅弹窗 ----------
const dialogVisible = ref(false)
const currentSubmitId = ref('')

function handleGrade(row) {
  currentSubmitId.value = row.submitId
  dialogVisible.value = true
}

function handleGradeSuccess() {
  loadList()
}

onMounted(() => {
  loadExamName()
  loadList()
})
</script>

<template>
  <div class="grade-page">
    <div class="page-main">
      <!-- 考试信息 + 搜索卡片 -->
      <div class="card search-card">
        <div class="exam-bar">
          <div class="exam-title">
            <el-button link type="primary" @click="handleBack">
              <el-icon><ArrowLeft /></el-icon>返回
            </el-button>
            <span class="exam-name">{{ examName || '考试批阅' }}</span>
          </div>
        </div>
        <div class="search-bar">
          <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
            <el-row :gutter="16">
              <el-col :span="6">
                <el-form-item label="提交状态">
                  <el-select
                    v-model="searchForm.status"
                    placeholder="全部"
                    clearable
                    filterable
                    @change="handleSearch"
                  >
                    <el-option label="待批阅" :value="1" />
                    <el-option label="批阅完成" :value="2" />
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
        </div>
      </div>

      <!-- 提交列表 -->
      <div class="card table-card">
        <BaseDataTable
          :columns="columns"
          :data="pageData"
          :loading="loading"
          :selection="false"
          row-key="submitId"
          @page-change="handlePageChange"
        >
          <template #studentNo="{ row }">
            <span>{{ row.studentNo || '-' }}</span>
          </template>
          <template #studentName="{ row }">
            <span class="nowrap">{{ row.studentName || '-' }}</span>
          </template>
          <template #className="{ row }">
            <span>{{ row.className || '-' }}</span>
          </template>
          <template #submitTime="{ row }">
            <span class="nowrap">{{ row.submitTime || '-' }}</span>
          </template>
          <template #objectiveScore="{ row }">
            <span class="score-text">{{ formatScore(row.objectiveScore) }}</span>
          </template>
          <template #subjectiveScore="{ row }">
            <span class="score-text">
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
            <span class="score-text total">{{ formatScore(row.score) }}</span>
          </template>
          <template #status="{ row }">
            <el-tag :type="statusMeta[row.status]?.type || 'info'" size="small" effect="light">
              {{ statusMeta[row.status]?.text || '-' }}
            </el-tag>
          </template>
          <template #operation="{ row }">
            <div class="operation-cell">
              <el-button link type="primary" @click="handleGrade(row)">
                {{ row.status === 2 ? '查看' : '批阅' }}
              </el-button>
            </div>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <GradeDetailDialog
      v-model="dialogVisible"
      :submit-id="currentSubmitId"
      @success="handleGradeSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.grade-page {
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
  }

  .exam-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--el-border-color-lighter);

    .exam-title {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .exam-name {
      font-size: 16px;
      font-weight: 600;
      color: var(--color-text-main);
    }
  }

  .search-form {
    :deep(.el-row) {
      row-gap: 12px;
    }

    :deep(.el-form-item) {
      margin-bottom: 0;
      width: 100%;
    }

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

  .table-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    overflow: hidden;

    :deep(.el-table .cell) {
      padding: 0 8px;
    }

    :deep(.el-table__body tr.el-table__row) {
      height: 52px;
    }

    :deep(.el-table__body td.el-table__cell) {
      height: 52px;
      padding: 8px 0;
      vertical-align: middle;
    }
  }

  .nowrap {
    white-space: nowrap;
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

  .operation-cell {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    white-space: nowrap;

    :deep(.el-button) {
      margin-left: 0;
      padding: 2px 6px;
      height: 24px;
      font-size: 13px;
      border-radius: 4px;
    }
  }
}
</style>
