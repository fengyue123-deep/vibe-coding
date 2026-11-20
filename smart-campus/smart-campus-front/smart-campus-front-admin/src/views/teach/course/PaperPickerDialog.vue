<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import BaseDataTable from '@/components/BaseDataTable.vue'
import { loadPaperList } from '@/api/paper'
import { formatScore, paperTypeLabel, paperTypeTag } from '../paper/paperMeta'

/**
 * 课后习题选择弹窗
 * 数据来源为试卷管理（/paperInfo），只展示“课后习题”类型试卷。
 */
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 当前课时已关联的试卷ID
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

const excludeSet = computed(() => new Set(props.excludeIds || []))

const keyword = ref('')
const loading = ref(false)
const selectedRows = ref([])
const tableRef = ref(null)
const pageNo = ref(1)
const pageSize = ref(10)
const pageData = ref({ totalCount: 0, pageSize: 10, pageNo: 1, pageTotal: 0, list: [] })

const columns = [
  { prop: 'paperName', label: '试卷名称', minWidth: 240 },
  { prop: 'paperType', label: '类型', width: 100, align: 'center', slot: 'paperType' },
  { prop: 'questionCount', label: '题量', width: 80, align: 'center' },
  { prop: 'totalScore', label: '总分', width: 80, align: 'center', slot: 'totalScore' },
  { prop: 'existFlag', label: '加入状态', width: 100, align: 'center', slot: 'existFlag' },
  { prop: 'createTime', label: '创建时间', width: 170 }
]

async function loadList() {
  loading.value = true
  try {
    const data = await loadPaperList({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      paperNameFuzzy: keyword.value.trim() || undefined,
      paperType: 1
    })
    pageData.value = data
    pageNo.value = data.pageNo || pageNo.value
    pageSize.value = data.pageSize || pageSize.value
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNo.value = 1
  loadList()
}

function handleReset() {
  keyword.value = ''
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

function handleConfirm() {
  if (!selectedRows.value.length) {
    ElMessage.warning('请至少选择一套试卷')
    return
  }
  const rows = selectedRows.value.filter((row) => !excludeSet.value.has(row.paperId))
  if (!rows.length) {
    ElMessage.warning('所选试卷已关联到当前课时，请选择其他试卷')
    return
  }
  emit('confirm', rows)
  dialogVisible.value = false
}

watch(
  () => props.modelValue,
  (val) => {
    if (!val) return
    keyword.value = ''
    selectedRows.value = []
    tableRef.value?.clearSelection()
    pageNo.value = 1
    loadList()
  }
)
</script>

<template>
  <BaseDialog v-model="dialogVisible" title="选择课后习题" width="900px">
    <div class="paper-picker">
      <div class="picker-toolbar">
        <el-input
          v-model="keyword"
          placeholder="按试卷名称搜索"
          clearable
          class="picker-search"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>查询
        </el-button>
        <el-button @click="handleReset">
          <el-icon><RefreshLeft /></el-icon>重置
        </el-button>
        <span class="picker-tip">支持多选，勾选后点击「确定」</span>
      </div>

      <div class="picker-table">
        <BaseDataTable
          ref="tableRef"
          :columns="columns"
          :data="pageData"
          :loading="loading"
          :page-sizes="[10, 15, 20, 30]"
          row-key="paperId"
          @page-change="handlePageChange"
          @selection-change="handleSelectionChange"
        >
          <template #paperType="{ row }">
            <el-tag :type="paperTypeTag(row.paperType)" effect="light" size="small">
              {{ paperTypeLabel(row.paperType) }}
            </el-tag>
          </template>
          <template #totalScore="{ row }">{{ formatScore(row.totalScore) }}</template>
          <template #existFlag="{ row }">
            <el-tag v-if="excludeSet.has(row.paperId)" type="info" effect="plain" size="small">已关联</el-tag>
            <el-tag v-else type="success" effect="plain" size="small">可关联</el-tag>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <template #footer>
      <el-button type="primary" @click="handleConfirm">确 定</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.paper-picker {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 52vh;

  .picker-toolbar {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    flex-shrink: 0;
    gap: 12px;

    :deep(.el-button + .el-button) {
      margin-left: 0;
    }

    .picker-search {
      width: 260px;
    }

    .picker-tip {
      font-size: 12px;
      color: var(--color-text-placeholder);
    }
  }

  .picker-table {
    display: flex;
    flex: 1;
    min-height: 0;
  }
}
</style>
