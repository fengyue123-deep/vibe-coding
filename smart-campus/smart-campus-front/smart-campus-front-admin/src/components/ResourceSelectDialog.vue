<script setup>
import { computed, nextTick, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import BaseDataTable from '@/components/BaseDataTable.vue'
import { folderIcon } from '@/views/resource/resource/resourceIcons'
import {
  getResourceCover,
  loadDirectoryTree,
  loadResourceList,
  loadResourceUploaderOptions
} from '@/api/resource'

const ROOT_DIRECTORY_ID = '0'

/**
 * 资源中心通用选择弹窗
 * 左侧目录树按文件夹定位，右侧分页选择资源，供课程封面、课时资源等场景复用。
 *
 * 用法示例：
 * <ResourceSelectDialog
 *   v-model="visible"
 *   title="选择课程封面"
 *   :resource-type="2"
 *   @confirm="handleCoverConfirm"
 * />
 *
 * - resourceType：限定资源类型（1视频 2图片 3文档 4压缩包 5其他），不传则不限
 * - multiple：是否多选；多选时确认后返回数组，单选点击行尾“选择”直接返回
 */
const RESOURCE_TYPES = [
  { value: 1, label: '视频' },
  { value: 2, label: '图片' },
  { value: 3, label: '文档' },
  { value: 4, label: '压缩包' },
  { value: 5, label: '其他' }
]
const RESOURCE_TYPE_TAG = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'info', 5: 'info' }

const KB = 1024
const MB = 1024 * 1024

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: '选择资源'
  },
  // 限定资源类型：1视频 2图片 3文档 4压缩包 5其他；不传则不限
  resourceType: {
    type: [Number, String],
    default: ''
  },
  // 是否多选
  multiple: {
    type: Boolean,
    default: false
  },
  pageSize: {
    type: Number,
    default: 10
  }
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const keyword = ref('')
const typeFilter = ref('')
const uploaderId = ref('')
const uploaderOptions = ref([])
const loading = ref(false)

const pageData = ref({ totalCount: 0, pageSize: props.pageSize, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(props.pageSize)
const selectedRows = ref([])

// ---------- 目录树 ----------
const tableRef = ref(null)
const treeRef = ref(null)
const directoryData = ref([])
const selectedDirectoryId = ref(ROOT_DIRECTORY_ID)

const treeProps = {
  children: 'children',
  label: 'resourceName'
}

async function loadTree() {
  try {
    directoryData.value = (await loadDirectoryTree()) || []
  } catch (e) {
    // 目录树加载失败时退化为展示全部资源
    directoryData.value = []
  }
}

function clearSelection() {
  selectedRows.value = []
  tableRef.value?.clearSelection()
}

function handleDirectorySelect(data) {
  if (data.resourceId === selectedDirectoryId.value) return
  selectedDirectoryId.value = data.resourceId
  pageNo.value = 1
  clearSelection()
  loadList()
}

const typeOptions = computed(() => {
  if (props.resourceType === '' || props.resourceType == null) return RESOURCE_TYPES
  return RESOURCE_TYPES.filter((item) => item.value === Number(props.resourceType))
})

const showTypeFilter = computed(() => props.resourceType === '' || props.resourceType == null)

// 宽度与列宽合计匹配：留出目录树与竖向滚动条空间，避免表格出现横向滚动条
const dialogWidth = computed(() => (props.multiple ? 'min(1200px, 92vw)' : 'min(1160px, 92vw)'))

// ---------- 资源封面（接口带鉴权，需转 Blob） ----------
const coverMap = reactive({})
let coverToken = 0

function isCoverAvailable(row) {
  return (row?.resourceType === 1 || row?.resourceType === 2) && row?.status === 3 && !!row?.coverPath
}

function revokeCovers() {
  Object.keys(coverMap).forEach((key) => {
    URL.revokeObjectURL(coverMap[key])
    delete coverMap[key]
  })
}

async function loadCover(row, token) {
  try {
    const response = await getResourceCover(row.resourceId)
    const blob = response.data
    if (!(blob instanceof Blob) || blob.type.includes('application/json')) return
    const url = URL.createObjectURL(blob)
    if (token !== coverToken) {
      URL.revokeObjectURL(url)
      return
    }
    const previous = coverMap[row.resourceId]
    coverMap[row.resourceId] = url
    if (previous) URL.revokeObjectURL(previous)
  } catch (e) {
    // 封面加载失败时降级为类型图标
  }
}

watch(
  () => pageData.value.list,
  (list) => {
    coverToken += 1
    revokeCovers()
    ;(list || []).filter(isCoverAvailable).forEach((row) => loadCover(row, coverToken))
  }
)

onBeforeUnmount(() => {
  coverToken += 1
  revokeCovers()
})

// ---------- 列表 ----------
const columns = [
  { prop: 'resourceName', label: '资源名称', width: 320, slot: 'name' },
  { prop: 'resourceType', label: '类型', width: 90, align: 'center', slot: 'type' },
  { prop: 'fileSize', label: '大小', width: 100, formatter: (row) => formatFileSize(row.fileSize) },
  { prop: 'uploaderName', label: '上传人', width: 100 },
  { prop: 'createTime', label: '上传时间', width: 165 },
  { prop: 'operation', label: '操作', width: 90, align: 'center', slot: 'operation' }
]

function formatFileSize(size) {
  if (!size) return '-'
  if (size < KB) return `${size} B`
  if (size < MB) return `${(size / KB).toFixed(1)} KB`
  if (size < MB * KB) return `${(size / MB).toFixed(1)} MB`
  return `${(size / MB / KB).toFixed(2)} GB`
}

function resourceTypeLabel(type) {
  return RESOURCE_TYPES.find((item) => item.value === type)?.label || '未知'
}

async function loadList() {
  loading.value = true
  try {
    const data = await loadResourceList({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      parentId: selectedDirectoryId.value,
      resourceNameFuzzy: keyword.value.trim() || undefined,
      resourceType: typeFilter.value === ''
        ? (props.resourceType === '' || props.resourceType == null ? undefined : Number(props.resourceType))
        : typeFilter.value,
      uploadUserId: uploaderId.value === '' ? undefined : uploaderId.value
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
  typeFilter.value = ''
  uploaderId.value = ''
  handleSearch()
}

async function loadUploaderOptions() {
  try {
    uploaderOptions.value = (await loadResourceUploaderOptions()) || []
  } catch (e) {
    // 上传人选项加载失败时不影响资源列表使用
    uploaderOptions.value = []
  }
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

function handlePick(row) {
  emit('confirm', [row])
  visible.value = false
}

function handleConfirm() {
  if (!selectedRows.value.length) {
    ElMessage.warning('请至少选择一个资源')
    return
  }
  emit('confirm', selectedRows.value.slice())
  visible.value = false
}

watch(
  () => props.modelValue,
  async (val) => {
    if (!val) return
    keyword.value = ''
    typeFilter.value = ''
    uploaderId.value = ''
    clearSelection()
    pageNo.value = 1
    pageSize.value = props.pageSize
    selectedDirectoryId.value = ROOT_DIRECTORY_ID
    loadList()
    loadUploaderOptions()
    await loadTree()
    nextTick(() => treeRef.value?.setCurrentKey(ROOT_DIRECTORY_ID))
  }
)
</script>

<template>
  <BaseDialog v-model="visible" :title="title" :width="dialogWidth" :show-cancel="false">
    <div class="resource-select">
      <!-- 左侧目录树：点击文件夹切换当前目录 -->
      <aside class="select-tree">
        <div class="tree-header">资源目录</div>
        <el-tree
          ref="treeRef"
          :data="directoryData"
          :props="treeProps"
          node-key="resourceId"
          default-expand-all
          :expand-on-click-node="false"
          highlight-current
          @node-click="handleDirectorySelect"
        >
          <template #default="{ data }">
            <span class="tree-node">
              <img class="tree-node-icon" :src="folderIcon" alt="" />
              <span class="tree-node-label" :title="data.resourceName">{{ data.resourceName }}</span>
              <span class="tree-node-count">{{ data.fileCount || 0 }}</span>
            </span>
          </template>
        </el-tree>
      </aside>

      <!-- 右侧搜索 + 资源列表 -->
      <div class="select-content">
        <div class="select-toolbar">
          <el-input
            v-model="keyword"
            placeholder="按资源名称搜索"
            clearable
            class="select-keyword"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select
            v-if="showTypeFilter"
            v-model="typeFilter"
            placeholder="全部类型"
            clearable
            filterable
            class="select-type"
            @change="handleSearch"
          >
            <el-option
              v-for="item in typeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
          <el-select
            v-model="uploaderId"
            placeholder="全部上传人"
            clearable
            filterable
            class="select-uploader"
            @change="handleSearch"
          >
            <el-option
              v-for="item in uploaderOptions"
              :key="item.userId"
              :label="item.realName"
              :value="item.userId"
            />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshLeft /></el-icon>重置
          </el-button>
          <span class="select-tip">
            {{ multiple ? '支持多选，勾选后点击「确定」' : '点击行尾「选择」完成选择' }}
          </span>
        </div>

        <div class="select-table">
          <BaseDataTable
            ref="tableRef"
            :columns="columns"
            :data="pageData"
            :loading="loading"
            :selection="multiple"
            :page-sizes="[10, 15, 20, 30]"
            row-key="resourceId"
            @page-change="handlePageChange"
            @selection-change="handleSelectionChange"
          >
            <template #name="{ row }">
              <div class="resource-name">
                <span class="resource-thumb" :class="{ 'is-previewable': !!coverMap[row.resourceId] }">
                  <el-image
                    v-if="coverMap[row.resourceId]"
                    class="thumb-img"
                    :src="coverMap[row.resourceId]"
                    :preview-src-list="[coverMap[row.resourceId]]"
                    preview-teleported
                    hide-on-click-modal
                    fit="cover"
                  />
                  <el-icon v-else class="thumb-icon"><Document /></el-icon>
                  <span v-if="coverMap[row.resourceId]" class="thumb-eye">
                    <el-icon><View /></el-icon>
                  </span>
                </span>
                <span class="resource-name-text" :title="row.resourceName">{{ row.resourceName }}</span>
              </div>
            </template>
            <template #type="{ row }">
              <el-tag :type="RESOURCE_TYPE_TAG[row.resourceType] || 'info'" effect="light" size="small">
                {{ resourceTypeLabel(row.resourceType) }}
              </el-tag>
            </template>
            <template #operation="{ row }">
              <el-button v-if="!multiple" link type="primary" @click="handlePick(row)">选择</el-button>
              <span v-else class="pick-tip">勾选</span>
            </template>
          </BaseDataTable>
        </div>
      </div>
    </div>

    <template #footer>
      <el-button v-if="multiple" type="primary" @click="handleConfirm">确 定</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.resource-select {
  display: flex;
  gap: 12px;
  height: 62vh;

  // ---------- 左侧目录树 ----------
  .select-tree {
    display: flex;
    flex-direction: column;
    flex-shrink: 0;
    width: 200px;
    min-height: 0;
    padding: 8px;
    border: 1px solid var(--color-border);
    border-radius: 6px;

    .tree-header {
      flex-shrink: 0;
      padding: 0 4px 8px;
      margin-bottom: 4px;
      font-size: 13px;
      font-weight: 600;
      color: var(--color-text-main);
      border-bottom: 1px solid var(--color-border);
    }

    :deep(.el-tree) {
      flex: 1;
      min-height: 0;
      overflow: auto;
      background: transparent;
    }

    :deep(.el-tree-node__content) {
      height: 32px;
      border-radius: 6px;
    }

    :deep(.el-tree-node.is-current > .el-tree-node__content) {
      background: var(--color-primary-bg);
      color: var(--color-primary);
    }

    .tree-node {
      display: flex;
      align-items: center;
      gap: 6px;
      width: 100%;
      min-width: 0;
      padding-right: 6px;

      .tree-node-icon {
        flex-shrink: 0;
        width: 16px;
        height: 16px;
        object-fit: contain;
      }

      .tree-node-label {
        flex: 1;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .tree-node-count {
        flex-shrink: 0;
        font-size: 12px;
        color: var(--color-text-placeholder);
      }
    }
  }

  // ---------- 右侧内容区 ----------
  .select-content {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
    min-height: 0;
    gap: 12px;
  }

  .select-toolbar {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    flex-shrink: 0;
    gap: 12px;

    .select-keyword {
      width: 240px;
    }

    .select-type {
      width: 150px;
    }

    .select-uploader {
      width: 150px;
    }

    .select-tip {
      font-size: 12px;
      color: var(--color-text-placeholder);
    }
  }

  .select-table {
    display: flex;
    flex: 1;
    min-height: 0;
  }

  .resource-name {
    display: flex;
    align-items: center;
    gap: 10px;
    width: 100%;
    min-width: 0;

    .resource-thumb {
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      width: 44px;
      height: 44px;
      border-radius: 4px;
      overflow: hidden;
      background: var(--color-bg);

      .thumb-img {
        width: 100%;
        height: 100%;
        cursor: zoom-in;
      }

      .thumb-icon {
        font-size: 20px;
        color: var(--color-text-placeholder);
      }

      // 悬停遮罩：只做视觉提示，不拦截点击，点击由 el-image 打开预览
      .thumb-eye {
        position: absolute;
        inset: 0;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 18px;
        color: #fff;
        background: rgba(0, 0, 0, 0.45);
        opacity: 0;
        pointer-events: none;
        transition: opacity 0.15s;
      }

      &.is-previewable:hover .thumb-eye {
        opacity: 1;
      }
    }

    .resource-name-text {
      flex: 1;
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .pick-tip {
    font-size: 12px;
    color: var(--color-text-placeholder);
  }
}
</style>
