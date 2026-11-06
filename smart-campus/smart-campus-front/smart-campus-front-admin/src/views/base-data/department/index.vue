<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Sortable from 'sortablejs'

import BaseDataTable from '@/components/BaseDataTable.vue'
import DepartmentFormDialog from './DepartmentFormDialog.vue'
import { loadDepartmentList, deleteDepartment, saveDepartmentSort } from '@/api/department'

// 院系为基础数据，直接展示全部，不进行分页
const ALL_PAGE_SIZE = 10000

// ---------- 搜索条件 ----------
const searchForm = reactive({
  departmentNameFuzzy: '',
  departmentCodeFuzzy: '',
  status: ''
})

// 是否有搜索条件：有过滤时不提供拖拽排序（避免子集重排打乱全局顺序）
const hasQuery = computed(() => {
  const { departmentNameFuzzy, departmentCodeFuzzy, status } = searchForm
  const hasStatus = status !== '' && status !== null && status !== undefined
  return Boolean(departmentNameFuzzy || departmentCodeFuzzy || hasStatus)
})

// ---------- 列表数据（全部展示，无分页） ----------
const pageData = ref({ totalCount: 0, pageSize: ALL_PAGE_SIZE, pageNo: 1, pageTotal: 0, list: [] })
const loading = ref(false)

// ---------- 表格拖拽排序 ----------
const tableCardRef = ref(null)
let sortableInstance = null

function initSortable() {
  destroySortable()
  if (hasQuery.value) return
  const tbody = tableCardRef.value?.querySelector('.el-table__body-wrapper tbody')
  if (!tbody) return
  sortableInstance = Sortable.create(tbody, {
    handle: '.drag-handle',
    animation: 150,
    ghostClass: 'drag-ghost',
    onEnd: handleDragEnd
  })
}

function destroySortable() {
  sortableInstance?.destroy()
  sortableInstance = null
}

function setDragDisabled(disabled) {
  sortableInstance?.option('disabled', disabled)
}

async function handleDragEnd(evt) {
  const oldIndex = evt.oldIndex
  const newIndex = evt.newIndex
  if (oldIndex == null || newIndex == null || oldIndex === newIndex) return
  setDragDisabled(true)
  try {
    // 按拖拽后的位置重排本地数据，并把整个顺序提交后端（排序从 1 递增）
    const list = [...pageData.value.list]
    const [moved] = list.splice(oldIndex, 1)
    list.splice(newIndex, 0, moved)
    pageData.value.list = list
    await saveDepartmentSort(list.map((item) => item.departmentId))
    ElMessage.success('排序已保存')
  } catch (e) {
    // 保存失败回到服务端顺序
    loadList()
  } finally {
    setDragDisabled(false)
  }
}

// ---------- 弹窗状态 ----------
const dialogVisible = ref(false)
const dialogMode = ref('create')
const currentRow = ref(null)

const columns = [
  { prop: 'drag', label: '排序', width: 60, align: 'center', slot: 'drag' },
  { prop: 'departmentCode', label: '院系编码', width: 140 },
  { prop: 'departmentName', label: '院系名称', minWidth: 160 },
  { prop: 'manager', label: '负责人', width: 100 },
  { prop: 'status', label: '状态', width: 90, align: 'center', slot: 'status' },
  { prop: 'remark', label: '备注', minWidth: 200, showOverflowTooltip: true },
  { prop: 'createTime', label: '创建时间', width: 170 },
  { prop: 'operation', label: '操作', width: 180, slot: 'operation', fixed: 'right' }
]

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadDepartmentList({
      ...searchForm,
      pageNo: 1,
      pageSize: ALL_PAGE_SIZE
    })
  } finally {
    loading.value = false
    await nextTick()
    initSortable()
  }
}

function handleSearch() {
  loadList()
}

function handleReset() {
  searchForm.departmentNameFuzzy = ''
  searchForm.departmentCodeFuzzy = ''
  searchForm.status = ''
  handleSearch()
}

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
  await ElMessageBox.confirm(`确定删除院系「${row.departmentName}」吗？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  })
  await deleteDepartment(row.departmentId)
  ElMessage.success('删除成功')
  loadList()
}

function handleDialogSuccess() {
  dialogVisible.value = false
  loadList()
}

onMounted(() => {
  loadList()
})

onBeforeUnmount(() => {
  destroySortable()
})
</script>

<template>
  <div class="department-page">
    <!-- 搜索卡片（el-row / el-col 栅格布局） -->
    <div class="card search-card">
      <div class="search-bar">
        <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
          <el-row :gutter="16">
            <el-col :span="6">
              <el-form-item label="院系名称">
                <el-input
                  v-model="searchForm.departmentNameFuzzy"
                  placeholder="请输入院系名称"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="院系编码">
                <el-input
                  v-model="searchForm.departmentCodeFuzzy"
                  placeholder="请输入院系编码"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="状态">
                <el-select
                  v-model="searchForm.status"
                  placeholder="全部"
                  clearable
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
          <el-icon><Plus /></el-icon>新增院系
        </el-button>
      </div>
    </div>

    <!-- 表格卡片（全部展示，无分页） -->
    <div class="card table-card" ref="tableCardRef">
      <BaseDataTable
        :columns="columns"
        :data="pageData"
        :loading="loading"
        :show-pagination="false"
        row-key="departmentId"
      >
        <template #drag>
          <span
            class="iconfont icon-drag_sort-copy drag-handle"
            :class="{ 'is-disabled': hasQuery }"
            :title="hasQuery ? '请清空搜索条件后再拖拽排序' : '拖拽排序'"
          />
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

    <!-- 表单弹窗 -->
    <DepartmentFormDialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :row="currentRow"
      @success="handleDialogSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.department-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;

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

        // 换行后行与行之间留出间距
        :deep(.el-row) {
          row-gap: 12px;
        }

        // 去掉表单项底部默认间距，输入控件撑满所在栅格列
        :deep(.el-form-item) {
          margin-bottom: 0;
          width: 100%;
        }

        :deep(.el-input),
        :deep(.el-select) {
          width: 100%;
        }
      }

      // 查询 / 重置按钮与搜索项内容左对齐（label-width 80px）
      .search-actions {
        display: flex;
        align-items: center;
        padding-left: 80px;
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

  .drag-handle {
    font-size: 18px;
    cursor: grab;
    color: var(--color-text-regular);

    &:hover {
      color: var(--color-primary);
    }

    &.is-disabled {
      cursor: not-allowed;
      opacity: 0.35;

      &:hover {
        color: var(--color-text-regular);
      }
    }
  }

  :deep(.drag-ghost) {
    opacity: 0.6;
  }
}
</style>
