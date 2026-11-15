<script setup>
import { computed, ref } from 'vue'

import { formatFileSize } from './resourceMeta'

// 资源上传进度面板：固定在页面右下角，可折叠 / 展开、清理已完成文件
const props = defineProps({
  // 上传任务列表
  tasks: {
    type: Array,
    default: () => []
  },
  // 等待 + 正在上传数量
  uploadingCount: {
    type: Number,
    default: 0
  },
  // 处理中数量
  processingCount: {
    type: Number,
    default: 0
  },
  // 已完成数量
  finishedCount: {
    type: Number,
    default: 0
  },
  // 总文件数量
  totalCount: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['clear'])

const collapsed = ref(false)

const visible = computed(() => props.tasks.length > 0)

const panelSummary = computed(() => {
  const parts = []
  if (props.uploadingCount > 0) parts.push(`正在上传 ${props.uploadingCount}`)
  if (props.processingCount > 0) parts.push(`处理中 ${props.processingCount}`)
  if (props.finishedCount > 0) parts.push(`已完成 ${props.finishedCount}`)
  if (!parts.length) parts.push(`共 ${props.totalCount}`)
  return parts.join(' · ')
})

const PHASE_TEXT = {
  waiting: '等待上传',
  uploading: '上传中',
  processing: '处理中',
  success: '已完成',
  error: '失败'
}

function statusText(task) {
  if (task.phase === 'error' && task.error) {
    return task.error
  }
  return PHASE_TEXT[task.phase] || ''
}

function progressStatus(task) {
  if (task.phase === 'success') return 'success'
  if (task.phase === 'error') return 'exception'
  return undefined
}

function toggle() {
  collapsed.value = !collapsed.value
}

function handleClear() {
  emit('clear')
}
</script>

<template>
  <transition name="upload-panel">
    <div v-if="visible" class="upload-panel">
      <div class="panel-header" @click="toggle">
        <span class="panel-title">
          <el-icon><UploadFilled /></el-icon>
          文件上传
        </span>
        <span class="panel-summary">{{ panelSummary }} / 共 {{ totalCount }}</span>
        <el-button link type="primary" class="panel-clear" @click.stop="handleClear">
          清理已完成
        </el-button>
        <el-icon class="panel-toggle">
          <ArrowDown v-if="!collapsed" />
          <ArrowUp v-else />
        </el-icon>
      </div>

      <div v-show="!collapsed" class="panel-body">
        <div v-for="task in tasks" :key="task.resourceId" class="upload-item">
          <div class="item-head">
            <span class="item-name" :title="task.name">{{ task.name }}</span>
            <span class="item-size">{{ formatFileSize(task.size) }}</span>
            <span class="item-status" :class="task.phase">{{ statusText(task) }}</span>
          </div>
          <el-progress
            :percentage="task.progress"
            :status="progressStatus(task)"
            :stroke-width="6"
            :show-text="false"
          />
        </div>
      </div>
    </div>
  </transition>
</template>

<style scoped lang="scss">
.upload-panel {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 2000;
  width: 380px;
  background: var(--color-white);
  border-radius: var(--radius-base);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.16);
  overflow: hidden;

  .panel-header {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 16px;
    background: var(--color-primary-bg);
    cursor: pointer;
    user-select: none;

    .panel-title {
      display: flex;
      align-items: center;
      gap: 6px;
      font-weight: 600;
      color: var(--color-primary);
      flex-shrink: 0;
    }

    .panel-summary {
      flex: 1;
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      font-size: 12px;
      color: var(--color-text-regular);
    }

    .panel-clear {
      flex-shrink: 0;
      padding: 0;
      font-size: 12px;
    }

    .panel-toggle {
      flex-shrink: 0;
      color: var(--color-text-placeholder);
    }
  }

  .panel-body {
    max-height: 46vh;
    overflow: auto;
    padding: 8px 16px 12px;
  }

  .upload-item {
    padding: 10px 0;
    border-bottom: 1px solid var(--color-border);

    &:last-child {
      border-bottom: none;
    }

    .item-head {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 6px;

      .item-name {
        flex: 1;
        min-width: 0;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 13px;
        color: var(--color-text-main);
      }

      .item-size {
        flex-shrink: 0;
        font-size: 12px;
        color: var(--color-text-placeholder);
      }

      .item-status {
        flex-shrink: 0;
        max-width: 130px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 12px;
        color: var(--color-text-regular);

        &.success {
          color: var(--el-color-success);
        }

        &.error {
          color: var(--el-color-danger);
        }
      }
    }
  }
}

.upload-panel-enter-active,
.upload-panel-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.upload-panel-enter-from,
.upload-panel-leave-to {
  opacity: 0;
  transform: translateY(12px);
}
</style>
