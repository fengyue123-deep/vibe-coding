<script setup>
import { computed, reactive, ref, watch } from 'vue'

import BaseDataTable from '@/components/BaseDataTable.vue'
import BaseDialog from '@/components/BaseDialog.vue'
import GradeDetailDialog from './GradeDetailDialog.vue'
import { loadPaperSubmitList } from '@/api/paperSubmit'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  examId: {
    type: String,
    default: ''
  },
  examName: {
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
  props.examName ? `考试批阅 - ${props.examName}` : '考试批阅'
)

// ---------- 搜索条件 ----------
const searchForm = reactive({
  status: ''
})

const statusMeta = {
  0: { text: '作答中', type: 'info' },
  1: { text: '待批阅', type: 'warning' },
  2: { text: '批阅完成', type: 'success' }
}

// ---------- 提交列表 ----------
function createEmptyPage() {
  return { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }
}

const columns = [
  { prop: 'studentNo', label: '学号', minWidth: 110, align: 'center', slot: 'studentNo' },
  { prop: 'studentName', label: '姓名', minWidth: 92, align: 'center', slot: 'studentName' },
  { prop: 'className', label: '班级', minWidth: 110, align: 'center', slot: 'className' },
  { prop: 'submitTime', label: '提交时间', minWidth: 160, align: 'center', slot: 'submitTime' },
  { prop: 'objectiveScore', label: '客观题', minWidth: 76, align: 'center', slot: 'objectiveScore' },
  { prop: 'subjectiveScore', label: '主观题', minWidth: 110, align: 'center', slot: 'subjectiveScore' },
  { prop: 'score', label: '总分', minWidth: 72, align: 'center', slot: 'score' },
  { prop: 'status', label: '状态', minWidth: 92, align: 'center', slot: 'status' },
  { prop: 'operation', label: '操作', width: 80, align: 'center', slot: 'operation', fixed: 'right' }
]

const listLoading = ref(false)
const pageData = ref(createEmptyPage())
const pageNo = ref(1)
const pageSize = ref(15)

function formatScore(value) {
  if (value === undefined || value === null || value === '') return '-'
  return String(Math.round(Number(value) * 100) / 100)
}

function resetListState() {
  pageNo.value = 1
  pageData.value = createEmptyPage()
}

async function loadList() {
  if (!props.examId) {
    resetListState()
    return
  }
  listLoading.value = true
  try {
    pageData.value = await loadPaperSubmitList({
      examId: props.examId,
      status: searchForm.status === '' ? null : searchForm.status,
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
const detailVisible = ref(false)
const currentSubmitId = ref('')

function handleOpenGrade(row) {
  if (!row?.submitId) return
  currentSubmitId.value = row.submitId
  detailVisible.value = true
}

function handleGraded() {
  loadList()
}

function resetAll() {
  searchForm.status = ''
  resetListState()
  detailVisible.value = false
  currentSubmitId.value = ''
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      resetAll()
      loadList()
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
    width="1080px"
    top="5vh"
    :show-cancel="false"
    content-padding="16px 20px"
  >
    <div class="exam-grade">
      <div class="filter-bar">
        <el-select
          v-model="searchForm.status"
          class="filter-select"
          placeholder="全部状态"
          clearable
          filterable
          @change="handleSearch"
        >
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
          row-key="submitId"
          @page-change="handlePageChange"
        >
          <template #studentNo="{ row }">
            <span>{{ row.studentNo || '-' }}</span>
          </template>
          <template #studentName="{ row }">
            <span class="nowrap student-link" @click="handleOpenGrade(row)">
              {{ row.studentName || '-' }}
            </span>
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
            <el-button link type="primary" @click="handleOpenGrade(row)">
              {{ row.status === 2 ? '查看' : '批阅' }}
            </el-button>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <template #footer="{ close }">
      <el-button @click="close">关 闭</el-button>
    </template>
  </BaseDialog>

  <GradeDetailDialog
    v-model="detailVisible"
    :submit-id="currentSubmitId"
    @success="handleGraded"
  />
</template>

<style scoped lang="scss">
.exam-grade {
  display: flex;
  flex-direction: column;
  height: 560px;
  max-height: calc(100vh - 180px);
  min-height: 380px;
  gap: 12px;
}

.filter-bar {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 10px;

  .filter-select {
    width: 160px;
  }
}

.table-wrap {
  display: flex;
  flex: 1;
  min-height: 0;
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
</style>
