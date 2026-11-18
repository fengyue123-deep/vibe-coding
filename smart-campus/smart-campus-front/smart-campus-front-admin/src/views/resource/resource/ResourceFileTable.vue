<script setup>
import { onBeforeUnmount, reactive, ref, watch } from 'vue'

import BaseDataTable from '@/components/BaseDataTable.vue'
import { getResourceCover } from '@/api/resource'
import {
  formatFileSize,
  formatMediaInfo,
  resourceStatusMeta,
  resourceTypeLabel,
  RESOURCE_TYPE_TAG
} from './resourceMeta'
import { getResourceIcon } from './resourceIcons'

const props = defineProps({
  // 分页数据源：{ totalCount, pageSize, pageNo, pageTotal, list }
  data: {
    type: Object,
    default: () => ({
      totalCount: 0,
      pageSize: 15,
      pageNo: 1,
      pageTotal: 0,
      list: []
    })
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['page-change', 'selection-change', 'view', 'edit', 'download', 'delete', 'play'])

const tableRef = ref(null)

// ---------- 视频 / 图片封面 ----------
// 封面接口带登录鉴权，不能直接作为 <img src>：先拉取 Blob，再生成临时 URL
const coverMap = reactive({})
let coverLoadToken = 0

// 视频为 ffmpeg 截图封面，图片为缩略封面，均可点击放大预览
function isCoverAvailable(row) {
  return (row?.resourceType === 1 || row?.resourceType === 2) && row?.status === 3 && !!row?.coverPath
}

function getRowIcon(row) {
  return coverMap[row.resourceId] || getResourceIcon(row)
}

// 只有已加载的封面允许点击放大，类型图标不参与预览
function getPreviewList(row) {
  const url = coverMap[row.resourceId]
  return url ? [url] : []
}

function revokeCover(resourceId) {
  const url = coverMap[resourceId]
  if (url) {
    URL.revokeObjectURL(url)
    delete coverMap[resourceId]
  }
}

function clearCovers() {
  Object.keys(coverMap).forEach(revokeCover)
}

async function loadCover(row, token) {
  try {
    const response = await getResourceCover(row.resourceId)
    const blob = response.data
    // 封面不存在时后端返回 JSON（HTTP 200），降级为类型图标
    if (!(blob instanceof Blob) || blob.type.includes('application/json')) {
      return
    }
    const url = URL.createObjectURL(blob)
    // 列表已刷新时丢弃过期的封面结果
    if (token !== coverLoadToken) {
      URL.revokeObjectURL(url)
      return
    }
    const previous = coverMap[row.resourceId]
    coverMap[row.resourceId] = url
    if (previous) {
      URL.revokeObjectURL(previous)
    }
  } catch (e) {
    // 加载失败保留类型图标，静默降级
  }
}

watch(
  () => props.data?.list,
  (list) => {
    coverLoadToken += 1
    clearCovers()
    const rows = list || []
    rows.filter(isCoverAvailable).forEach((row) => loadCover(row, coverLoadToken))
  },
  { immediate: true }
)

onBeforeUnmount(() => {
  coverLoadToken += 1
  clearCovers()
})

const columns = [
  { prop: 'resourceName', label: '资源名称', minWidth: 320, slot: 'name' },
  { prop: 'resourceType', label: '类型', minWidth: 100, align: 'center', slot: 'type' },
  {
    prop: 'fileSize',
    label: '大小',
    minWidth: 110,
    formatter: (row) => formatFileSize(row.fileSize)
  },
  {
    prop: 'duration',
    label: '时长',
    minWidth: 120,
    formatter: (row) => formatMediaInfo(row)
  },
  {
    prop: 'status',
    label: '处理状态',
    minWidth: 110,
    align: 'center',
    slot: 'status'
  },
  { prop: 'uploaderName', label: '上传人', minWidth: 110 },
  { prop: 'createTime', label: '上传时间', minWidth: 170 },
  { prop: 'operation', label: '操作', width: 200, slot: 'operation', fixed: 'right' }
]

function isPlayableVideo(row) {
  return row?.resourceType === 1
}

// 视频名称可点击，打开播放弹窗
function handleNameClick(row) {
  if (!isPlayableVideo(row)) return
  emit('play', row)
}

function handlePageChange(payload) {
  emit('page-change', payload)
}

function handleSelectionChange(rows) {
  emit('selection-change', rows)
}

defineExpose({
  clearSelection: () => tableRef.value?.clearSelection()
})
</script>

<template>
  <BaseDataTable
    ref="tableRef"
    :columns="columns"
    :data="data"
    :loading="loading"
    row-key="resourceId"
    @page-change="handlePageChange"
    @selection-change="handleSelectionChange"
  >
    <template #name="{ row }">
      <div class="resource-name">
        <span class="resource-icon-box" :class="{ 'has-cover': !!coverMap[row.resourceId] }">
          <el-image
            class="resource-icon"
            :src="getRowIcon(row)"
            :fit="coverMap[row.resourceId] ? 'cover' : 'contain'"
            :preview-src-list="getPreviewList(row)"
            preview-teleported
            hide-on-click-modal
            :alt="row.resourceName"
          />
          <!-- 有封面时悬停显示小眼睛，提示可点击预览 -->
          <span v-if="coverMap[row.resourceId]" class="resource-icon-eye">
            <el-icon><View /></el-icon>
          </span>
        </span>
        <span
          class="resource-name-text"
          :class="{ 'is-playable': isPlayableVideo(row) }"
          :title="row.resourceName"
          @click="handleNameClick(row)"
        >
          {{ row.resourceName }}
        </span>
      </div>
    </template>
    <template #type="{ row }">
      <el-tag :type="RESOURCE_TYPE_TAG[row.resourceType]" effect="light" size="small">
        {{ resourceTypeLabel(row.resourceType) }}
      </el-tag>
    </template>
    <template #status="{ row }">
      <el-tag :type="resourceStatusMeta(row.status).type" effect="light" size="small">
        {{ resourceStatusMeta(row.status).label }}
      </el-tag>
    </template>
    <template #operation="{ row }">
      <el-button link type="primary" @click="emit('view', row)">查看</el-button>
      <el-button link type="primary" @click="emit('edit', row)">编辑</el-button>
      <el-button link type="primary" @click="emit('download', row)">下载</el-button>
      <el-button link type="danger" @click="emit('delete', row)">删除</el-button>
    </template>
  </BaseDataTable>
</template>

<style scoped lang="scss">
.resource-name {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;

  .resource-icon-box {
    position: relative;
    flex-shrink: 0;
    width: 40px;
    height: 40px;
    border-radius: 4px;
    overflow: hidden;

    // 视频 / 图片封面按正方形裁切，比类型图标更易辨认
    &.has-cover {
      cursor: zoom-in;
      background: var(--color-border);

      // 悬停时压暗封面并显示小眼睛，点击打开 el-image 预览
      .resource-icon-eye {
        position: absolute;
        inset: 0;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 18px;
        color: #fff;
        background: rgba(0, 0, 0, 0.45);
        opacity: 0;
        transition: opacity 0.15s;
        // 不拦截点击，交给 el-image 触发预览
        pointer-events: none;
      }

      &:hover .resource-icon-eye {
        opacity: 1;
      }
    }
  }

  .resource-icon {
    display: block;
    width: 100%;
    height: 100%;
  }

  .resource-name-text {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;

    // 视频名称可点击播放
    &.is-playable {
      cursor: pointer;

      &:hover {
        color: var(--el-color-primary);
        text-decoration: underline;
      }
    }
  }
}
</style>
