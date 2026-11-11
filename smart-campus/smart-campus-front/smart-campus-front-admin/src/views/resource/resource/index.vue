<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import DirectoryFormDialog from './DirectoryFormDialog.vue'
import ResourceDirectoryPanel from './ResourceDirectoryPanel.vue'
import ResourceFileTable from './ResourceFileTable.vue'
import ResourceFormDialog from './ResourceFormDialog.vue'
import ResourceTransferDialog from './ResourceTransferDialog.vue'
import ResourceUploadDialog from './ResourceUploadDialog.vue'
import { useUserStore } from '@/stores/user'
import {
  directoryTree,
  formatDateTime,
  resourceList,
  RESOURCE_TYPE_OPTIONS
} from './mockData'

const ROOT_DIRECTORY_ID = 'root'

const userStore = useUserStore()
const uploaderName = computed(
  () => userStore.userInfo?.realName || userStore.userInfo?.username || '管理员'
)

// ---------- 目录树（静态模拟） ----------
const directoryPanelRef = ref(null)
const directoryData = ref(JSON.parse(JSON.stringify(directoryTree)))
const selectedDirectoryId = ref(ROOT_DIRECTORY_ID)

function findDirectory(node, directoryId) {
  if (!node) return null
  if (node.directoryId === directoryId) return node
  for (const child of node.children || []) {
    const found = findDirectory(child, directoryId)
    if (found) return found
  }
  return null
}

function findDirectoryPath(node, directoryId, path = []) {
  if (!node) return null
  const nextPath = [...path, node]
  if (node.directoryId === directoryId) return nextPath
  for (const child of node.children || []) {
    const found = findDirectoryPath(child, directoryId, nextPath)
    if (found) return found
  }
  return null
}

// 可选目录（不含虚拟根节点）
const directoryOptions = computed(() => directoryData.value[0]?.children || [])

const currentPathNames = computed(() => {
  const path = findDirectoryPath(directoryData.value[0], selectedDirectoryId.value)
  return path ? path.map((node) => node.directoryName) : [directoryData.value[0]?.directoryName]
})

// 当前目录及其所有子目录，父目录选中时同时展示子孙目录下的资源
const directoryScope = computed(() => {
  const scope = new Set()
  const target =
    findDirectory(directoryData.value[0], selectedDirectoryId.value) || directoryData.value[0]
  const walk = (node) => {
    scope.add(node.directoryId)
    ;(node.children || []).forEach(walk)
  }
  walk(target)
  return scope
})

// ---------- 资源列表（静态模拟） ----------
const resourceData = ref(JSON.parse(JSON.stringify(resourceList)))
const fileTableRef = ref(null)
const selectedRows = ref([])

// ---------- 搜索与分页 ----------
const searchForm = reactive({
  resourceName: '',
  resourceType: ''
})

// 点击查询 / 下拉选择后才生效的条件，避免输入过程中列表频繁变化
const activeQuery = reactive({
  resourceName: '',
  resourceType: ''
})

const pagination = reactive({
  pageNo: 1,
  pageSize: 15
})

const filteredResources = computed(() => {
  const keyword = activeQuery.resourceName.trim().toLowerCase()
  const { resourceType } = activeQuery
  const hasType = resourceType !== '' && resourceType !== null && resourceType !== undefined

  return resourceData.value.filter((item) => {
    if (!directoryScope.value.has(item.directoryId)) return false
    if (keyword && !item.resourceName.toLowerCase().includes(keyword)) return false
    if (hasType && item.resourceType !== resourceType) return false
    return true
  })
})

const pageData = computed(() => {
  const totalCount = filteredResources.value.length
  const start = (pagination.pageNo - 1) * pagination.pageSize
  return {
    totalCount,
    pageSize: pagination.pageSize,
    pageNo: pagination.pageNo,
    pageTotal: Math.ceil(totalCount / pagination.pageSize),
    list: filteredResources.value.slice(start, start + pagination.pageSize)
  }
})

function clearSelection() {
  selectedRows.value = []
  fileTableRef.value?.clearSelection()
}

function handleSearch() {
  activeQuery.resourceName = searchForm.resourceName.trim()
  activeQuery.resourceType = searchForm.resourceType
  pagination.pageNo = 1
  clearSelection()
}

function handleReset() {
  searchForm.resourceName = ''
  searchForm.resourceType = ''
  handleSearch()
}

function handleDirectorySelect(data) {
  selectedDirectoryId.value = data.directoryId
  pagination.pageNo = 1
  clearSelection()
}

function handlePageChange({ pageNo, pageSize }) {
  pagination.pageNo = pageNo
  pagination.pageSize = pageSize
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

function adjustPage() {
  const maxPage = Math.max(1, Math.ceil(filteredResources.value.length / pagination.pageSize))
  if (pagination.pageNo > maxPage) {
    pagination.pageNo = maxPage
  }
}

// ---------- 新建目录 ----------
const directoryDialogVisible = ref(false)

function handleDirectorySuccess({ directoryName, parentId }) {
  const root = directoryData.value[0]
  const parent = parentId ? findDirectory(root, parentId) : root
  const target = parent || root
  if (!Array.isArray(target.children)) {
    target.children = []
  }

  const node = {
    directoryId: `dir-${Date.now()}`,
    directoryName,
    children: []
  }
  target.children.push(node)

  directoryDialogVisible.value = false
  selectedDirectoryId.value = node.directoryId
  pagination.pageNo = 1
  clearSelection()
  ElMessage.success('目录创建成功')
  nextTick(() => directoryPanelRef.value?.setCurrentKey(node.directoryId))
}

// ---------- 转移文件 ----------
const transferDialogVisible = ref(false)

function handleTransfer() {
  if (!selectedRows.value.length) {
    ElMessage.warning('请先勾选需要转移的文件')
    return
  }
  transferDialogVisible.value = true
}

function handleTransferSuccess(targetDirectoryId) {
  const ids = new Set(selectedRows.value.map((item) => item.resourceId))
  clearSelection()
  resourceData.value = resourceData.value.map((item) =>
    ids.has(item.resourceId) ? { ...item, directoryId: targetDirectoryId } : item
  )
  transferDialogVisible.value = false
  adjustPage()
  ElMessage.success('文件转移成功')
}

// ---------- 上传资源 ----------
const uploadDialogVisible = ref(false)

const uploadDefaultDirectoryId = computed(() =>
  selectedDirectoryId.value === ROOT_DIRECTORY_ID ? '' : selectedDirectoryId.value
)

function handleUploadSuccess({ directoryId, resourceType, files }) {
  const timestamp = Date.now()
  const createTime = formatDateTime(new Date())
  const newRows = files.map((file, index) => {
    const fileName = file.name || '未命名文件'
    const dotIndex = fileName.lastIndexOf('.')
    return {
      resourceId: `res-${timestamp}-${index}`,
      resourceName: fileName,
      resourceType,
      fileExt: dotIndex > -1 ? fileName.slice(dotIndex + 1).toLowerCase() : '',
      fileSize: file.size || 0,
      duration: 0,
      pageCount: null,
      directoryId,
      // 视频需要异步转码，其余类型静态模拟为处理完成
      processStatus: resourceType === 1 ? 0 : 2,
      uploaderName: uploaderName.value,
      createTime,
      remark: ''
    }
  })

  resourceData.value = [...newRows, ...resourceData.value]
  uploadDialogVisible.value = false
  selectedDirectoryId.value = directoryId
  searchForm.resourceName = ''
  searchForm.resourceType = ''
  activeQuery.resourceName = ''
  activeQuery.resourceType = ''
  pagination.pageNo = 1
  clearSelection()
  ElMessage.success(`已添加 ${newRows.length} 个资源`)
  nextTick(() => directoryPanelRef.value?.setCurrentKey(directoryId))
}

// ---------- 查看 / 编辑 / 删除 ----------
const formDialogVisible = ref(false)
const formDialogMode = ref('view')
const currentRow = ref(null)

function handleView(row) {
  formDialogMode.value = 'view'
  currentRow.value = row
  formDialogVisible.value = true
}

function handleEdit(row) {
  formDialogMode.value = 'edit'
  currentRow.value = row
  formDialogVisible.value = true
}

function handleFormSuccess(payload) {
  resourceData.value = resourceData.value.map((item) =>
    item.resourceId === payload.resourceId ? { ...item, ...payload } : item
  )
  formDialogVisible.value = false
  adjustPage()
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除资源「${row.resourceName}」吗？删除后不可恢复。`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }

  resourceData.value = resourceData.value.filter((item) => item.resourceId !== row.resourceId)
  clearSelection()
  adjustPage()
  ElMessage.success('删除成功')
}

onMounted(() => {
  nextTick(() => directoryPanelRef.value?.setCurrentKey(ROOT_DIRECTORY_ID))
})
</script>

<template>
  <div class="resource-page">
    <!-- 搜索区：左侧筛选，右侧目录 / 上传操作 -->
    <div class="card search-card">
      <div class="search-bar">
        <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
          <el-row :gutter="16">
            <el-col :span="10">
              <el-form-item label="资源名称">
                <el-input
                  v-model="searchForm.resourceName"
                  placeholder="请输入资源名称"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col :span="7">
              <el-form-item label="文件类型">
                <el-select
                  v-model="searchForm.resourceType"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option
                    v-for="item in RESOURCE_TYPE_OPTIONS"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="7">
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

        <div class="top-actions">
          <el-button @click="directoryDialogVisible = true">
            <el-icon><FolderAdd /></el-icon>新建目录
          </el-button>
          <el-button @click="handleTransfer">
            <el-icon><Rank /></el-icon>转移文件
          </el-button>
          <el-button type="primary" @click="uploadDialogVisible = true">
            <el-icon><Upload /></el-icon>上传资源
          </el-button>
        </div>
      </div>
    </div>

    <!-- 主体：左侧完整目录结构，右侧文件列表 -->
    <div class="main-area">
      <ResourceDirectoryPanel
        ref="directoryPanelRef"
        :directories="directoryData"
        :resources="resourceData"
        :selected-id="selectedDirectoryId"
        @select="handleDirectorySelect"
      />

      <div class="card file-card">
        <div class="file-header">
          <div class="file-title">
            <span class="current-dir">{{ currentPathNames.join(' / ') }}</span>
            <span class="file-count">共 {{ filteredResources.length }} 个资源</span>
          </div>
          <span class="file-tip">支持按资源名称与文件类型筛选</span>
        </div>

        <ResourceFileTable
          ref="fileTableRef"
          :data="pageData"
          @page-change="handlePageChange"
          @selection-change="handleSelectionChange"
          @view="handleView"
          @edit="handleEdit"
          @delete="handleDelete"
        />
      </div>
    </div>

    <DirectoryFormDialog
      v-model="directoryDialogVisible"
      :directories="directoryOptions"
      @success="handleDirectorySuccess"
    />
    <ResourceTransferDialog
      v-model="transferDialogVisible"
      :count="selectedRows.length"
      :directories="directoryOptions"
      @success="handleTransferSuccess"
    />
    <ResourceUploadDialog
      v-model="uploadDialogVisible"
      :directories="directoryOptions"
      :default-directory-id="uploadDefaultDirectoryId"
      @success="handleUploadSuccess"
    />
    <ResourceFormDialog
      v-model="formDialogVisible"
      :mode="formDialogMode"
      :row="currentRow"
      :directories="directoryOptions"
      @success="handleFormSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.resource-page {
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

  // ---------- 搜索区 ----------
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
        padding-left: 80px;
      }

      .top-actions {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-left: auto;
        flex-shrink: 0;
      }
    }
  }

  // ---------- 左右主体 ----------
  .main-area {
    display: flex;
    gap: 16px;
    flex: 1;
    min-height: 0;
  }

  .file-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
    overflow: hidden;

    .file-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      flex-shrink: 0;
      padding-bottom: 12px;
      margin-bottom: 12px;
      border-bottom: 1px solid var(--color-border);

      .file-title {
        display: flex;
        align-items: baseline;
        gap: 10px;
        min-width: 0;

        .current-dir {
          font-weight: 600;
          color: var(--color-text-main);
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .file-count {
          flex-shrink: 0;
          font-size: 12px;
          color: var(--color-text-placeholder);
        }
      }

      .file-tip {
        flex-shrink: 0;
        font-size: 12px;
        color: var(--color-text-placeholder);
      }
    }
  }
}
</style>
