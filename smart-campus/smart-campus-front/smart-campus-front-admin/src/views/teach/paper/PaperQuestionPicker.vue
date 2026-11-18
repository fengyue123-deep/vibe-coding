<script setup>
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import BaseDataTable from '@/components/BaseDataTable.vue'
import { loadQuestionList } from '@/api/question'
import {
  DIFFICULTIES,
  QUESTION_TYPES,
  difficultyLabel,
  difficultyTag,
  questionTypeLabel,
  questionTypeTag
} from '../exercise/questionMeta'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 已在试卷中的题目ID，避免重复选择
  excludeIds: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const searchForm = reactive({
  questionContentFuzzy: '',
  questionType: ''
})

const pageData = ref({ totalCount: 0, pageSize: 10, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const selectedRows = ref([])
const tableRef = ref(null)

const columns = [
  { prop: 'questionType', label: '题型', width: 100, align: 'center', slot: 'questionType' },
  { prop: 'questionContent', label: '题干', minWidth: 300 },
  { prop: 'difficulty', label: '难度', width: 90, align: 'center', slot: 'difficulty' },
  { prop: 'defaultScore', label: '默认分值', width: 100, align: 'center' },
  { prop: 'knowledgePoint', label: '知识点', minWidth: 140 },
  { prop: 'existFlag', label: '加入状态', width: 100, align: 'center', slot: 'existFlag' }
]

// 已加入当前试卷的题目，展示标记但仍保留在列表中
const existingIdSet = computed(() => new Set(props.excludeIds || []))

async function loadList() {
  loading.value = true
  try {
    const data = await loadQuestionList({
      ...searchForm,
      status: 1,
      pageNo: pageNo.value,
      pageSize: pageSize.value
    })
    pageData.value = data
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNo.value = 1
  loadList()
}

function handleReset() {
  searchForm.questionContentFuzzy = ''
  searchForm.questionType = ''
  handleSearch()
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

// 打开抽屉时初始化检索条件
watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) return
    searchForm.questionContentFuzzy = ''
    searchForm.questionType = ''
    pageNo.value = 1
    selectedRows.value = []
    await loadList()
    await nextTick()
    tableRef.value?.clearSelection()
  }
)

function handleConfirm() {
  if (!selectedRows.value.length) {
    ElMessage.warning('请至少选择一道题目')
    return
  }
  const rows = selectedRows.value.filter((row) => !existingIdSet.value.has(row.questionId))
  if (!rows.length) {
    ElMessage.warning('所选题目已在当前试卷中，请选择其他题目')
    return
  }
  emit('confirm', [...rows])
  dialogVisible.value = false
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" title="选择题目" width="960px" top="6vh" content-padding="0 20px 16px">
    <div class="picker-body">
      <div class="picker-search">
        <el-form :model="searchForm" label-width="64px" @submit.prevent>
          <el-row :gutter="12">
            <el-col :span="10">
              <el-form-item label="题干">
                <el-input
                  v-model="searchForm.questionContentFuzzy"
                  placeholder="请输入题干关键词"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="题型">
                <el-select
                  v-model="searchForm.questionType"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option
                    v-for="item in QUESTION_TYPES"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <div class="picker-actions">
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

      <div class="picker-table">
        <BaseDataTable
          ref="tableRef"
          :columns="columns"
          :data="pageData"
          :loading="loading"
          row-key="questionId"
          :page-sizes="[10, 20, 50]"
          @page-change="handlePageChange"
          @selection-change="handleSelectionChange"
        >
          <template #questionType="{ row }">
            <el-tag :type="questionTypeTag(row.questionType)" effect="light">
              {{ questionTypeLabel(row.questionType) }}
            </el-tag>
          </template>
          <template #difficulty="{ row }">
            <el-tag :type="difficultyTag(row.difficulty)" effect="light">
              {{ difficultyLabel(row.difficulty) }}
            </el-tag>
          </template>
          <template #existFlag="{ row }">
            <el-tag v-if="existingIdSet.has(row.questionId)" type="info" effect="plain" size="small">
              已加入
            </el-tag>
            <el-tag v-else type="success" effect="plain" size="small">可添加</el-tag>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <template #footer>
      <span class="picker-tip">已选 {{ selectedRows.length }} 题</span>
      <el-button type="primary" @click="handleConfirm">添加到分组</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.picker-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 62vh;
}

.picker-search {
  flex-shrink: 0;

  :deep(.el-form-item) {
    margin-bottom: 0;
    width: 100%;
  }

  :deep(.el-input),
  :deep(.el-select) {
    width: 100%;
  }

  .picker-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 8px;
  }
}

.picker-table {
  flex: 1;
  min-height: 0;
  display: flex;
}

.picker-tip {
  margin-right: auto;
  font-size: 13px;
  color: var(--color-text-regular);
}
</style>
