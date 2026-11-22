<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import DirectoryFormDialog from './DirectoryFormDialog.vue'
import ResourceDirectoryPanel from './ResourceDirectoryPanel.vue'
import ResourceFileTable from './ResourceFileTable.vue'
import ResourceFormDialog from './ResourceFormDialog.vue'
import ResourceTransferDialog from './ResourceTransferDialog.vue'
import ResourceUploadDialog from './ResourceUploadDialog.vue'
import ResourceUploadPanel from './ResourceUploadPanel.vue'
import ResourceVideoPlayerDialog from './ResourceVideoPlayerDialog.vue'
import { RESOURCE_TYPE_OPTIONS } from './resourceMeta'
import { useResourceUpload } from './useResourceUpload'
import {
  addDirectory,
  createUploadTasks,
  deleteDirectory,
  deleteResource,
  downloadResource,
  loadDirectoryTree,
  loadResourceList,
  loadResourceUploaderOptions,
  reuploadResource,
  saveDirectorySort,
  transferResources,
  updateDirectory,
  updateResource
} from '@/api/resource'

const ROOT_DIRECTORY_ID = '0'

// ---------- 目录树 ----------
const directoryPanelRef = ref(null)
const directoryData = ref([])
const selectedDirectoryId = ref(ROOT_DIRECTORY_ID)

function findDirectory(node, resourceId) {
  if (!node) return null
  if (node.resourceId === resourceId) return node
  for (const child of node.children || []) {
    const found = findDirectory(child, resourceId)
    if (found) return found
  }
  return null
}

function findDirectoryPath(node, resourceId, path = []) {
  if (!node) return null
  const nextPath = [...path, node]
  if (node.resourceId === resourceId) return nextPath
  for (const child of node.children || []) {
    const found = findDirectoryPath(child, resourceId, nextPath)
    if (found) return found
  }
  return null
}

function containsNode(node, resourceId) {
  if (!node) return false
  if (node.resourceId === resourceId) return true
  return (node.children || []).some((child) => containsNode(child, resourceId))
}

// 可选目录（不含虚拟根节点）
const directoryOptions = computed(() => directoryData.value[0]?.children || [])

// 文件相关弹窗的可选目录（含根目录，便于资源直接放在根下）
const directorySelectOptions = computed(() => {
  const root = directoryData.value[0]
  return root
    ? [{ resourceId: ROOT_DIRECTORY_ID, resourceName: '根目录', children: root.children }]
    : []
})

const currentPathNames = computed(() => {
  const path = findDirectoryPath(directoryData.value[0], selectedDirectoryId.value)
  return path ? path.map((node) => node.resourceName) : [directoryData.value[0]?.resourceName || '全部资源']
})

// ---------- 资源列表 ----------
const resourceData = ref({
  totalCount: 0,
  pageSize: 15,
  pageNo: 1,
  pageTotal: 0,
  list: []
})
const loading = ref(false)
const fileTableRef = ref(null)
const selectedRows = ref([])

// ---------- 搜索与分页 ----------
const searchForm = reactive({
  resourceName: '',
  resourceType: '',
  uploadUserId: ''
})

// 点击查询 / 下拉选择后才生效的条件，避免输入过程中列表频繁变化
const activeQuery = reactive({
  resourceName: '',
  resourceType: '',
  uploadUserId: ''
})

// 上传人选项（上传过资源的用户）
const uploaderOptions = ref([])

async function loadUploaderOptions() {
  try {
    uploaderOptions.value = (await loadResourceUploaderOptions()) || []
  } catch (e) {
    uploaderOptions.value = []
  }
}

const pagination = reactive({
  pageNo: 1,
  pageSize: 15
})

async function loadTree() {
  directoryData.value = await loadDirectoryTree()
}

async function loadList() {
  loading.value = true
  try {
    const data = await loadResourceList({
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      parentId: selectedDirectoryId.value,
      resourceNameFuzzy: activeQuery.resourceName || undefined,
      resourceType: activeQuery.resourceType === '' ? undefined : activeQuery.resourceType,
      uploadUserId: activeQuery.uploadUserId === '' ? undefined : activeQuery.uploadUserId
    })
    resourceData.value = data
    pagination.pageNo = data.pageNo || pagination.pageNo
    pagination.pageSize = data.pageSize || pagination.pageSize
  } finally {
    loading.value = false
  }
}

async function refreshAll() {
  await Promise.all([loadTree(), loadList()])
}

function clearSelection() {
  selectedRows.value = []
  fileTableRef.value?.clearSelection()
}

function handleSearch() {
  activeQuery.resourceName = searchForm.resourceName.trim()
  activeQuery.resourceType = searchForm.resourceType
  activeQuery.uploadUserId = searchForm.uploadUserId
  pagination.pageNo = 1
  clearSelection()
  loadList()
}

function handleReset() {
  searchForm.resourceName = ''
  searchForm.resourceType = ''
  searchForm.uploadUserId = ''
  handleSearch()
}

function handleDirectorySelect(data) {
  selectedDirectoryId.value = data.resourceId
  pagination.pageNo = 1
  clearSelection()
  loadList()
}

function handlePageChange({ pageNo, pageSize }) {
  pagination.pageNo = pageNo
  pagination.pageSize = pageSize
  loadList()
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

// ---------- 目录新增 / 编辑 / 删除 ----------
const directoryDialogVisible = ref(false)
const directoryDialogMode = ref('create')
const directoryEditRow = ref(null)

// 编辑时不能把目录移动到自身或其子目录下
const directoryDialogDirectories = computed(() => {
  if (directoryDialogMode.value !== 'edit' || !directoryEditRow.value) {
    return directoryOptions.value
  }
  return excludeDirectorySubtree(directoryOptions.value, directoryEditRow.value.resourceId)
})

function excludeDirectorySubtree(nodes, excludeId) {
  return nodes
    .filter((node) => node.resourceId !== excludeId)
    .map((node) => ({
      ...node,
      children: excludeDirectorySubtree(node.children || [], excludeId)
    }))
}

function openDirectoryCreate() {
  directoryDialogMode.value = 'create'
  directoryEditRow.value = null
  directoryDialogVisible.value = true
}

function openDirectoryEdit(node) {
  const path = findDirectoryPath(directoryData.value[0], node.resourceId)
  const parent = path && path.length > 1 ? path[path.length - 2] : null
  directoryDialogMode.value = 'edit'
  directoryEditRow.value = {
    ...node,
    // 上级为虚拟根节点时用空值表示
    parentId: parent && parent.resourceId !== ROOT_DIRECTORY_ID ? parent.resourceId : ''
  }
  directoryDialogVisible.value = true
}

async function handleDirectorySuccess(payload) {
  const isEdit = !!payload.resourceId
  if (isEdit) {
    await updateDirectory(payload)
  } else {
    await addDirectory(payload)
  }
  directoryDialogVisible.value = false
  await refreshAll()
  ElMessage.success(isEdit ? '目录修改成功' : '目录创建成功')
  nextTick(() => directoryPanelRef.value?.setCurrentKey(selectedDirectoryId.value))
}

// 目录同级拖拽排序：持久化后重新加载目录树
async function handleDirectorySort({ parentId, resourceIds }) {
  if (!resourceIds.length) return
  try {
    await saveDirectorySort(parentId, resourceIds)
  } catch (e) {
    // 接口异常已由请求拦截器提示，下面重新加载以恢复服务端顺序
  }
  await loadTree()
  nextTick(() => directoryPanelRef.value?.setCurrentKey(selectedDirectoryId.value))
}

async function handleDirectoryDelete(node) {
  const root = directoryData.value[0]
  const path = findDirectoryPath(root, node.resourceId)
  const parent = path && path.length > 1 ? path[path.length - 2] : root

  try {
    await ElMessageBox.confirm(
      `确定删除目录「${node.resourceName}」吗？该目录及其子目录下的资源将移动到上级目录「${parent?.resourceName || '全部资源'}」。`,
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }
    )
  } catch (e) {
    return
  }

  const selectedInSubtree = containsNode(node, selectedDirectoryId.value)
  await deleteDirectory(node.resourceId)
  if (selectedInSubtree) {
    selectedDirectoryId.value = parent?.resourceId || ROOT_DIRECTORY_ID
  }
  pagination.pageNo = 1
  clearSelection()
  await refreshAll()
  ElMessage.success('目录删除成功')
  nextTick(() => directoryPanelRef.value?.setCurrentKey(selectedDirectoryId.value))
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

async function handleTransferSuccess(targetParentId) {
  const resourceIds = selectedRows.value.map((item) => item.resourceId)
  await transferResources(resourceIds, targetParentId)
  transferDialogVisible.value = false
  clearSelection()
  await refreshAll()
  ElMessage.success('文件转移成功')
}

// ---------- 上传资源 ----------
const uploadDialogVisible = ref(false)

const uploadDefaultDirectoryId = computed(() => selectedDirectoryId.value)

// 上传任务进度：由组合式函数控制分片与并发，单个文件处理完成后刷新列表
const {
  tasks: uploadTasks,
  uploadingCount,
  processingCount,
  finishedCount,
  totalCount,
  addTasks,
  clearFinished
} = useResourceUpload({ onTaskFinished: () => refreshAll() })

async function handleUploadSuccess({ parentId, resourceType, files }) {
  // 先创建上传任务：后端落库（状态=上传中）并写入 Redis 会话
  const created = await createUploadTasks({
    parentId,
    resourceType,
    files: files.map((file) => ({
      originalName: file.name,
      fileSize: file.size,
      mimeType: file.type || ''
    }))
  })
  uploadDialogVisible.value = false
  selectedDirectoryId.value = parentId
  searchForm.resourceName = ''
  searchForm.resourceType = ''
  searchForm.uploadUserId = ''
  activeQuery.resourceName = ''
  activeQuery.resourceType = ''
  activeQuery.uploadUserId = ''
  pagination.pageNo = 1
  clearSelection()
  await refreshAll()
  loadUploaderOptions()
  addTasks(created, files)
  ElMessage.success(`已提交 ${created.length} 个文件，开始上传`)
  nextTick(() => directoryPanelRef.value?.setCurrentKey(parentId))
}

// ---------- 视频播放 ----------
const videoDialogVisible = ref(false)
const videoRow = ref(null)

function handlePlay(row) {
  if (row.status !== 3) {
    ElMessage.warning('视频尚未处理完成，请稍后再试')
    return
  }
  videoRow.value = row
  videoDialogVisible.value = true
}

// ---------- 查看 / 编辑 / 下载 / 删除 ----------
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

async function handleDownload(row) {
  const response = await downloadResource(row.resourceId)
  // 后端业务异常会以 JSON 返回（HTTP 200），此处单独解出提示
  if (response.data.type && response.data.type.includes('application/json')) {
    let info = '下载失败，请稍后重试'
    try {
      info = JSON.parse(await response.data.text())?.info || info
    } catch (e) {
      // 解析失败沿用默认提示
    }
    ElMessage.error(info)
    return
  }
  const blob = new Blob([response.data])
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = row.resourceName
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  ElMessage.success(`已开始下载「${row.resourceName}」`)
}

async function handleFormSuccess({ file, ...payload }) {
  await updateResource(payload)
  if (file) {
    await reuploadResource(payload.resourceId, file)
  }
  formDialogVisible.value = false
  await refreshAll()
  ElMessage.success(file ? '重新上传成功' : '修改成功')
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

  await deleteResource(row.resourceId)
  clearSelection()
  await refreshAll()
  ElMessage.success('删除成功')
}

onMounted(async () => {
  await Promise.all([refreshAll(), loadUploaderOptions()])
  nextTick(() => directoryPanelRef.value?.setCurrentKey(selectedDirectoryId.value))
})
</script>

<template>
  <div class="resource-page">
    <!-- 左侧：完整目录结构 -->
    <ResourceDirectoryPanel
      ref="directoryPanelRef"
      :directories="directoryData"
      :selected-id="selectedDirectoryId"
      @select="handleDirectorySelect"
      @edit="openDirectoryEdit"
      @delete="handleDirectoryDelete"
      @sort="handleDirectorySort"
    />

    <!-- 右侧：搜索 + 文件列表 -->
    <div class="file-area">
      <div class="card search-card">
        <div class="search-bar">
          <el-form :model="searchForm" label-width="72px" class="search-form" @submit.prevent>
            <el-row :gutter="16">
              <el-col :span="8">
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
              <el-col :span="5">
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
              <el-col :span="5">
                <el-form-item label="上传人">
                  <el-select
                    v-model="searchForm.uploadUserId"
                    placeholder="全部"
                    clearable
                    filterable
                    @change="handleSearch"
                  >
                    <el-option
                      v-for="item in uploaderOptions"
                      :key="item.userId"
                      :label="item.realName"
                      :value="item.userId"
                    />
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

          <el-button-group class="top-actions">
            <el-button type="warning" plain @click="openDirectoryCreate">
              <el-icon><FolderAdd /></el-icon>新建目录
            </el-button>
            <el-button type="success" plain @click="handleTransfer">
              <el-icon><Rank /></el-icon>转移文件
            </el-button>
            <el-button type="primary" @click="uploadDialogVisible = true">
              <el-icon><Upload /></el-icon>上传资源
            </el-button>
          </el-button-group>
        </div>
      </div>

      <div class="card file-card">
        <div class="file-header">
          <div class="file-title">
            <span class="current-dir">{{ currentPathNames.join(' / ') }}</span>
            <span class="file-count">共 {{ resourceData.totalCount }} 个资源</span>
          </div>
          <span class="file-tip">支持按资源名称、文件类型与上传人筛选</span>
        </div>

        <ResourceFileTable
          ref="fileTableRef"
          :data="resourceData"
          :loading="loading"
          @page-change="handlePageChange"
          @selection-change="handleSelectionChange"
          @view="handleView"
          @edit="handleEdit"
          @download="handleDownload"
          @delete="handleDelete"
          @play="handlePlay"
        />
      </div>
    </div>

  </div>

  <!-- 弹窗放在布局外层，避免作为 flex 子项撑出空隙 -->
  <DirectoryFormDialog
    v-model="directoryDialogVisible"
    :mode="directoryDialogMode"
    :row="directoryEditRow"
    :directories="directoryDialogDirectories"
    @success="handleDirectorySuccess"
  />
  <ResourceTransferDialog
    v-model="transferDialogVisible"
    :count="selectedRows.length"
    :directories="directorySelectOptions"
    @success="handleTransferSuccess"
  />
  <ResourceUploadDialog
    v-model="uploadDialogVisible"
    :directories="directorySelectOptions"
    :default-directory-id="uploadDefaultDirectoryId"
    @success="handleUploadSuccess"
  />
  <ResourceFormDialog
    v-model="formDialogVisible"
    :mode="formDialogMode"
    :row="currentRow"
    :directories="directorySelectOptions"
    @success="handleFormSuccess"
  />

  <!-- 视频播放弹窗（Artplayer） -->
  <ResourceVideoPlayerDialog v-model="videoDialogVisible" :row="videoRow" />

  <!-- 右下角：上传进度面板 -->
  <ResourceUploadPanel
    :tasks="uploadTasks"
    :uploading-count="uploadingCount"
    :processing-count="processingCount"
    :finished-count="finishedCount"
    :total-count="totalCount"
    @clear="clearFinished"
  />
</template>

<style scoped lang="scss">
.resource-page {
  display: flex;
  gap: 16px;
  height: 100%;
  min-height: calc(100vh - 220px);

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
        // 保证四个筛选项有足够宽度，空间不足时整体换行，避免字段被压扁
        flex: 1 1 760px;
        min-width: 0;

        :deep(.el-row) {
          row-gap: 12px;
        }

        :deep(.el-form-item) {
          margin-bottom: 0;
          width: 100%;
        }

        :deep(.el-form-item__content) {
          min-width: 0;
        }

        :deep(.el-input),
        :deep(.el-select) {
          width: 100%;
        }
      }

      .search-actions {
        display: flex;
        align-items: center;
        flex-wrap: nowrap;
        white-space: nowrap;
      }

      .top-actions {
        margin-left: auto;
        flex-shrink: 0;
      }
    }
  }

  // ---------- 右侧区域 ----------
  .file-area {
    display: flex;
    flex-direction: column;
    gap: 16px;
    flex: 1;
    min-width: 0;
  }

  .file-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
    min-height: 0;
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
