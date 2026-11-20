<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import QuestionFormDialog from './QuestionFormDialog.vue'
import { loadQuestionList, deleteQuestion } from '@/api/question'
import {
  DIFFICULTIES,
  QUESTION_TYPES,
  difficultyLabel,
  difficultyTag,
  questionTypeLabel,
  questionTypeTag
} from './questionMeta'

// ---------- 搜索条件 ----------
const searchForm = reactive({
  questionContentFuzzy: '',
  questionType: '',
  difficulty: '',
  knowledgePointFuzzy: '',
  status: ''
})

// ---------- 搜索区展开状态 ----------
const expanded = ref(false)

function toggleExpand() {
  expanded.value = !expanded.value
}

// ---------- 列表数据 ----------
const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const columns = [
  { prop: 'questionType', label: '题型', width: 100, align: 'center', slot: 'questionType' },
  { prop: 'questionContent', label: '题干', minWidth: 320 },
  { prop: 'difficulty', label: '难度', width: 90, align: 'center', slot: 'difficulty' },
  { prop: 'defaultScore', label: '默认分值', width: 100, align: 'center' },
  { prop: 'knowledgePoint', label: '知识点', minWidth: 160 },
  { prop: 'creatorName', label: '创建人', width: 110 },
  { prop: 'status', label: '状态', width: 90, align: 'center', slot: 'status' },
  { prop: 'createTime', label: '创建时间', width: 170 },
  { prop: 'operation', label: '操作', width: 180, slot: 'operation', fixed: 'right' }
]

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadQuestionList({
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
  searchForm.questionContentFuzzy = ''
  searchForm.questionType = ''
  searchForm.difficulty = ''
  searchForm.knowledgePointFuzzy = ''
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
    await ElMessageBox.confirm('确定删除该习题吗？删除后不可恢复。', '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteQuestion(row.questionId)
  ElMessage.success('删除成功')
  if (pageData.value.list.length === 1 && pageNo.value > 1) {
    pageNo.value -= 1
  }
  loadList()
}

function handleDialogSuccess() {
  dialogVisible.value = false
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div class="exercise-page">
    <div class="page-main">
      <!-- 搜索卡片（el-row / el-col 栅格布局） -->
      <div class="card search-card">
      <div class="search-bar">
        <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
          <el-row :gutter="16">
            <el-col :span="6">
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
            <el-col v-show="expanded" :span="6">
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
            <el-col v-show="expanded" :span="6">
              <el-form-item label="难度">
                <el-select
                  v-model="searchForm.difficulty"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option
                    v-for="item in DIFFICULTIES"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6" :offset="expanded ? 0 : 12">
              <div class="search-actions">
                <el-button class="expand-btn" @click="toggleExpand">
                  {{ expanded ? '收起' : '展开' }}
                  <el-icon>
                    <ArrowDown v-if="!expanded" />
                    <ArrowUp v-else />
                  </el-icon>
                </el-button>
                <el-button type="primary" @click="handleSearch">
                  <el-icon><Search /></el-icon>查询
                </el-button>
                <el-button @click="handleReset">
                  <el-icon><RefreshLeft /></el-icon>重置
                </el-button>
              </div>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="知识点">
                <el-input
                  v-model="searchForm.knowledgePointFuzzy"
                  placeholder="请输入知识点"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="状态">
                <el-select
                  v-model="searchForm.status"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option label="启用" :value="1" />
                  <el-option label="禁用" :value="0" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增习题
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
        row-key="questionId"
        @page-change="handlePageChange"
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
        <template #status="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
        <template #operation="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </BaseDataTable>
    </div>

    </div>

    <!-- 表单弹窗 -->
    <QuestionFormDialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :row="currentRow"
      @success="handleDialogSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.exercise-page {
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
  }
}
</style>
