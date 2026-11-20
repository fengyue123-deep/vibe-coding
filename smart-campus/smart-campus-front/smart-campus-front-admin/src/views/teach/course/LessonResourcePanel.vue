<script setup>
import { computed, ref } from 'vue'
import { ElMessageBox } from 'element-plus'

import ResourceSelectDialog from '@/components/ResourceSelectDialog.vue'
import PaperPickerDialog from './PaperPickerDialog.vue'
import { RESOURCE_TYPES, resourceTypeLabel, formatDuration, formatFileSize } from './courseMeta'

const props = defineProps({
  lesson: {
    type: Object,
    required: true
  },
  // 当前课时的草稿资源（由课程编排抽屉统一维护，点击“保存”后才落库）
  resources: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['edit-lesson', 'add-resources', 'remove-resource', 'set-primary'])

const activeType = ref(1)
const resourcePickerVisible = ref(false)
const paperPickerVisible = ref(false)

const groupedResources = computed(() => {
  const groups = { 1: [], 2: [], 3: [] }
  props.resources.forEach((item) => {
    if (groups[item.resourceType]) {
      groups[item.resourceType].push(item)
    }
  })
  return groups
})

const currentList = computed(() => groupedResources.value[activeType.value] || [])

const excludeIds = computed(() => currentList.value.map((item) => item.resourceId))

function resourceMetaText(item) {
  if (item.resourceType === 1) {
    return `视频时长 ${formatDuration(item.duration)}`
  }
  if (item.resourceType === 2) {
    return `格式 ${(item.fileExt || '-').toUpperCase()} · 大小 ${formatFileSize(item.fileSize)}`
  }
  return `题量 ${item.questionCount || 0} 题 · 总分 ${item.totalScore || 0} 分`
}

// 视频限定视频类型；课件不限类型
const resourcePickerTitle = computed(() => (activeType.value === 1 ? '选择视频' : '选择课件'))
const resourcePickerType = computed(() => (activeType.value === 1 ? 1 : ''))

function handleAdd() {
  if (activeType.value === 3) {
    paperPickerVisible.value = true
  } else {
    resourcePickerVisible.value = true
  }
}

function handleResourceConfirm(rows) {
  emit('add-resources', {
    resourceType: activeType.value,
    items: rows.map((row) => ({
      resourceId: row.resourceId,
      resourceName: row.resourceName,
      duration: row.duration,
      fileExt: row.fileExt,
      fileSize: row.fileSize
    }))
  })
}

function handlePaperConfirm(rows) {
  emit('add-resources', {
    resourceType: 3,
    items: rows.map((row) => ({
      resourceId: row.paperId,
      resourceName: row.paperName,
      questionCount: row.questionCount,
      totalScore: row.totalScore
    }))
  })
}

function handleSetPrimary(item) {
  emit('set-primary', item)
}

async function handleRemove(item) {
  try {
    await ElMessageBox.confirm(
      `确定移除${resourceTypeLabel(item.resourceType)}「${item.resourceName}」吗？`,
      '移除确认',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  emit('remove-resource', item)
}
</script>

<template>
  <div class="resource-panel">
    <div class="lesson-header">
      <div class="lesson-info">
        <div class="lesson-title">
          <span class="lesson-name">{{ lesson.lessonName }}</span>
          <el-tag :type="lesson.status === 1 ? 'success' : 'danger'" effect="light" size="small">
            {{ lesson.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </div>
        <div class="lesson-desc">{{ lesson.description || '暂无课时说明' }}</div>
      </div>
      <el-button size="small" @click="emit('edit-lesson')">
        <el-icon><Edit /></el-icon>编辑课时
      </el-button>
    </div>

    <div class="resource-card">
      <el-tabs v-model="activeType" class="resource-tabs">
        <el-tab-pane
          v-for="type in RESOURCE_TYPES"
          :key="type.value"
          :name="type.value"
        >
          <template #label>
            <span class="tab-label">
              {{ type.label }}
              <el-tag size="small" round effect="plain">{{ groupedResources[type.value].length }}</el-tag>
            </span>
          </template>
        </el-tab-pane>
      </el-tabs>

      <div class="resource-toolbar">
        <span class="toolbar-tip">
          当前课时已关联 {{ currentList.length }} 项{{ resourceTypeLabel(activeType) }}
        </span>
        <el-button type="primary" size="small" @click="handleAdd">
          <el-icon><Plus /></el-icon>关联{{ resourceTypeLabel(activeType) }}
        </el-button>
      </div>

      <div class="resource-list">
        <div v-for="item in currentList" :key="item.id" class="resource-item">
          <div class="resource-main">
            <div class="resource-name">
              <span class="name-text">{{ item.resourceName }}</span>
              <el-tag
                v-if="item.resourceType !== 3 && item.isPrimary === 1"
                type="success"
                effect="plain"
                size="small"
              >
                主资源
              </el-tag>
            </div>
            <div class="resource-meta">{{ resourceMetaText(item) }}</div>
          </div>
          <div class="resource-actions">
            <el-button
              v-if="item.resourceType !== 3 && item.isPrimary !== 1"
              link
              type="primary"
              size="small"
              @click="handleSetPrimary(item)"
            >
              设为主资源
            </el-button>
            <el-button link type="danger" size="small" @click="handleRemove(item)">移除</el-button>
          </div>
        </div>
        <el-empty
          v-if="!currentList.length"
          :description="`暂未关联${resourceTypeLabel(activeType)}`"
          :image-size="80"
        />
      </div>
    </div>

    <ResourceSelectDialog
      v-model="resourcePickerVisible"
      :title="resourcePickerTitle"
      :resource-type="resourcePickerType"
      multiple
      @confirm="handleResourceConfirm"
    />

    <PaperPickerDialog
      v-model="paperPickerVisible"
      :exclude-ids="excludeIds"
      @confirm="handlePaperConfirm"
    />
  </div>
</template>

<style scoped lang="scss">
.resource-panel {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  gap: 16px;

  .lesson-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    padding: 16px;
    background: var(--color-white);
    border-radius: var(--radius-base);
    box-shadow: var(--shadow-base);
    flex-shrink: 0;

    .lesson-info {
      flex: 1;
      min-width: 0;

      .lesson-title {
        display: flex;
        align-items: center;
        gap: 8px;
        min-width: 0;

        .lesson-name {
          min-width: 0;
          font-size: 16px;
          font-weight: 600;
          color: var(--color-text-main);
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }

      .lesson-desc {
        margin-top: 6px;
        font-size: 13px;
        color: var(--color-text-regular);
      }
    }
  }

  .resource-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    padding: 0 16px 16px;
    background: var(--color-white);
    border-radius: var(--radius-base);
    box-shadow: var(--shadow-base);
    overflow: hidden;

    .resource-tabs {
      flex-shrink: 0;

      .tab-label {
        display: inline-flex;
        align-items: center;
        gap: 4px;
      }
    }

    .resource-toolbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      flex-shrink: 0;
      padding-bottom: 12px;

      .toolbar-tip {
        font-size: 12px;
        color: var(--color-text-placeholder);
      }
    }

    .resource-list {
      display: flex;
      flex-direction: column;
      flex: 1;
      min-height: 0;
      overflow-x: hidden;
      overflow-y: auto;
      gap: 8px;

      .resource-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 16px;
        padding: 10px 12px;
        border: 1px solid var(--color-border);
        border-radius: var(--radius-base);

        .resource-main {
          flex: 1;
          min-width: 0;

          .resource-name {
            display: flex;
            align-items: center;
            gap: 8px;
            min-width: 0;

            .name-text {
              min-width: 0;
              font-size: 13px;
              color: var(--color-text-main);
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }

            :deep(.el-tag) {
              flex-shrink: 0;
            }
          }

          .resource-meta {
            margin-top: 4px;
            font-size: 12px;
            color: var(--color-text-placeholder);
          }
        }

        .resource-actions {
          display: flex;
          align-items: center;
          flex-shrink: 0;
        }
      }
    }
  }
}
</style>
