<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import NoticeFormDialog from './NoticeFormDialog.vue'
import { loadNoticeList, deleteNotice, updateNoticeStatus } from '@/api/notice'

const scopeLabels = {
  1: '全部用户',
  2: '学生',
  3: '指定班级',
  4: '指定专业'
}

// ---------- 搜索条件 ----------
const searchForm = reactive({
  noticeTitleFuzzy: '',
  publishScope: '',
  status: ''
})

// ---------- 列表数据 ----------
const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const columns = [
  { prop: 'noticeTitle', label: '公告标题', minWidth: 180, align: 'center', slot: 'noticeTitle' },
  { prop: 'publishScope', label: '发布范围', minWidth: 110, align: 'center', slot: 'publishScope' },
  { prop: 'targetNames', label: '发布对象', minWidth: 160, align: 'center', slot: 'targetNames' },
  { prop: 'publisherName', label: '发布人', minWidth: 100, align: 'center', slot: 'publisherName' },
  { prop: 'publishTime', label: '发布时间', minWidth: 170, align: 'center', slot: 'publishTime' },
  { prop: 'status', label: '状态', minWidth: 110, align: 'center', slot: 'status' },
  { prop: 'operation', label: '操作', width: 150, align: 'center', slot: 'operation', fixed: 'right' }
]

function scopeTagType(scope) {
  if (scope === 1) return 'success'
  if (scope === 2) return 'primary'
  if (scope === 3) return 'warning'
  return 'info'
}

// 发布对象：班级 / 专业名称拼接展示，范围 1、2 不展示具体对象
function targetText(row) {
  if (row.publishScope !== 3 && row.publishScope !== 4) return '-'
  const names = row.targetNames || []
  return names.length ? names.join('、') : '-'
}

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadNoticeList({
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
  searchForm.noticeTitleFuzzy = ''
  searchForm.publishScope = ''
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
    await ElMessageBox.confirm('确定删除该公告吗？删除后不可恢复。', '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteNotice(row.noticeId)
  ElMessage.success('删除成功')
  if (pageData.value.list.length === 1 && pageNo.value > 1) {
    pageNo.value -= 1
  }
  loadList()
}

// 列表内切换发布 / 撤回：接口成功后再翻转开关
async function handleStatusChange(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  try {
    await updateNoticeStatus(row.noticeId, nextStatus)
    ElMessage.success(nextStatus === 1 ? '公告已发布' : '公告已撤回')
    // 发布状态变化会更新发布时间，重新加载保证列表数据与后端一致
    loadList()
    return true
  } catch (e) {
    return false
  }
}

function handleDialogSuccess() {
  dialogVisible.value = false
  loadList()
}

onMounted(() => {
  loadList()
})
</script>

<template>
  <div class="notice-page">
    <div class="page-main">
      <!-- 搜索卡片（el-row / el-col 栅格布局） -->
      <div class="card search-card">
        <div class="search-bar">
          <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
            <el-row :gutter="16">
              <el-col :span="6">
                <el-form-item label="公告标题">
                  <el-input
                    v-model="searchForm.noticeTitleFuzzy"
                    placeholder="请输入公告标题"
                    clearable
                    @keyup.enter="handleSearch"
                    @clear="handleSearch"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="发布范围">
                  <el-select
                    v-model="searchForm.publishScope"
                    placeholder="全部"
                    clearable
                    filterable
                    @change="handleSearch"
                  >
                    <el-option
                      v-for="(label, value) in scopeLabels"
                      :key="value"
                      :label="label"
                      :value="Number(value)"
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
                    <el-option label="已发布" :value="1" />
                    <el-option label="未发布" :value="0" />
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
            <el-icon><Plus /></el-icon>新增公告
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
          row-key="noticeId"
          @page-change="handlePageChange"
        >
          <template #noticeTitle="{ row }">
            <span class="notice-title" :title="row.noticeTitle">{{ row.noticeTitle }}</span>
          </template>
          <template #publishScope="{ row }">
            <el-tag :type="scopeTagType(row.publishScope)" effect="plain" size="small">
              {{ scopeLabels[row.publishScope] || '-' }}
            </el-tag>
          </template>
          <template #targetNames="{ row }">
            <el-tooltip
              v-if="row.publishScope === 3 || row.publishScope === 4"
              :content="targetText(row)"
              placement="top"
              :disabled="targetText(row) === '-'"
            >
              <span class="target-text">{{ targetText(row) }}</span>
            </el-tooltip>
            <span v-else class="muted">-</span>
          </template>
          <template #publisherName="{ row }">
            <span>{{ row.publisherName || '-' }}</span>
          </template>
          <template #publishTime="{ row }">
            <span :class="{ muted: !row.publishTime }">{{ row.publishTime || '未发布' }}</span>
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
                {{ row.status === 1 ? '已发布' : '未发布' }}
              </span>
            </div>
          </template>
          <template #operation="{ row }">
            <div class="operation-cell">
              <el-button link type="primary" @click="handleView(row)">查看</el-button>
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <!-- 公告表单弹窗 -->
    <NoticeFormDialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :row="currentRow"
      @success="handleDialogSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.notice-page {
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

    :deep(.el-table .cell) {
      padding: 0 8px;
    }

    :deep(.el-table__body tr.el-table__row) {
      height: 56px;
    }

    :deep(.el-table__body td.el-table__cell) {
      height: 56px;
      padding: 8px 0;
      vertical-align: middle;
    }
  }

  .notice-title {
    display: block;
    font-weight: 600;
    color: var(--color-text-main);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .target-text {
    display: block;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .muted {
    color: var(--color-text-placeholder);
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
</style>
