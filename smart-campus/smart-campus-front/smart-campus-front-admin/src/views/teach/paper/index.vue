<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import PaperFormDrawer from './PaperFormDrawer.vue'
import { loadPaperList, deletePaper, updatePaperStatus } from '@/api/paper'
import { PAPER_TYPES, paperTypeLabel, paperTypeTag, formatScore } from './paperMeta'

// ---------- 搜索条件 ----------
const searchForm = reactive({
  paperNameFuzzy: '',
  paperType: '',
  status: ''
})

// ---------- 列表数据 ----------
const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const columns = [
  { prop: 'paperName', label: '试卷名称', minWidth: 220 },
  { prop: 'paperType', label: '类型', width: 110, align: 'center', slot: 'paperType' },
  { prop: 'totalScore', label: '总分', width: 90, align: 'center', formatter: (row) => formatScore(row.totalScore) },
  { prop: 'questionCount', label: '题量', width: 80, align: 'center' },
  { prop: 'duration', label: '时长', width: 110, align: 'center', slot: 'duration' },
  { prop: 'passScore', label: '及格分', width: 90, align: 'center', slot: 'passScore' },
  { prop: 'creatorName', label: '创建人', width: 110 },
  { prop: 'status', label: '状态', width: 90, align: 'center', slot: 'status' },
  { prop: 'createTime', label: '创建时间', width: 170 },
  { prop: 'operation', label: '操作', width: 180, slot: 'operation', fixed: 'right' }
]

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadPaperList({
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
  searchForm.paperNameFuzzy = ''
  searchForm.paperType = ''
  searchForm.status = ''
  handleSearch()
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

// ---------- 抽屉状态 ----------
const drawerVisible = ref(false)
const drawerMode = ref('create')
const currentRow = ref(null)

function handleAdd() {
  drawerMode.value = 'create'
  currentRow.value = null
  drawerVisible.value = true
}

function handleView(row) {
  drawerMode.value = 'view'
  currentRow.value = row
  drawerVisible.value = true
}

function handleEdit(row) {
  drawerMode.value = 'edit'
  currentRow.value = row
  drawerVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该试卷吗？删除后不可恢复。', '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deletePaper(row.paperId)
  ElMessage.success('删除成功')
  if (pageData.value.list.length === 1 && pageNo.value > 1) {
    pageNo.value -= 1
  }
  loadList()
}

// 列表内切换启用 / 禁用：接口成功后再翻转开关
async function handleStatusChange(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  try {
    await updatePaperStatus(row.paperId, nextStatus)
    ElMessage.success(nextStatus === 1 ? '试卷已启用' : '试卷已禁用')
    return true
  } catch (e) {
    return false
  }
}

function handleDrawerSuccess() {
  drawerVisible.value = false
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div class="paper-page">
    <div class="page-main">
      <!-- 搜索卡片（el-row / el-col 栅格布局） -->
      <div class="card search-card">
      <div class="search-bar">
        <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
          <el-row :gutter="16">
            <el-col :span="6">
              <el-form-item label="试卷名称">
                <el-input
                  v-model="searchForm.paperNameFuzzy"
                  placeholder="请输入试卷名称"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="试卷类型">
                <el-select
                  v-model="searchForm.paperType"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option
                    v-for="item in PAPER_TYPES"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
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
                  <el-option label="禁用" :value="0" />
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
          <el-icon><Plus /></el-icon>新增试卷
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
        row-key="paperId"
        @page-change="handlePageChange"
      >
        <template #paperType="{ row }">
          <el-tag :type="paperTypeTag(row.paperType)" effect="light">
            {{ paperTypeLabel(row.paperType) }}
          </el-tag>
        </template>
        <template #duration="{ row }">
          {{ row.paperType === 2 ? (row.duration > 0 ? `${row.duration} 分钟` : '不限时') : '-' }}
        </template>
        <template #passScore="{ row }">
          {{ row.paperType === 2 ? formatScore(row.passScore) : '-' }}
        </template>
        <template #status="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            :before-change="() => handleStatusChange(row)"
          />
        </template>
        <template #operation="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </BaseDataTable>
    </div>

    </div>

    <!-- 试卷编排抽屉 -->
    <PaperFormDrawer
      v-model="drawerVisible"
      :mode="drawerMode"
      :row="currentRow"
      @success="handleDrawerSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.paper-page {
  display: flex;
  flex-direction: column;
  height: 100%;

  // 列表主体单独成列，避免零高度的抽屉根节点参与 gap 计算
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
