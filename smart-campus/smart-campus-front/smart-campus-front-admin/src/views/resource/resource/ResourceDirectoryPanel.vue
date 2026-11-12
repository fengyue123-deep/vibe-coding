<script setup>
import { computed, ref, watch } from 'vue'

import { folderIcon } from './resourceIcons'

// 资源目录树面板：展示完整目录结构，文件数量由后端统计后返回
const ROOT_DIRECTORY_ID = '0'

const props = defineProps({
  // 完整目录树（含虚拟根节点）
  directories: {
    type: Array,
    default: () => []
  },
  // 当前选中目录
  selectedId: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['select', 'edit', 'delete', 'sort'])

const treeRef = ref(null)

const treeProps = {
  children: 'children',
  label: 'resourceName'
}

// 根节点文件总数
const totalCount = computed(() => props.directories[0]?.fileCount || 0)

watch(
  () => props.selectedId,
  (id) => {
    treeRef.value?.setCurrentKey(id)
  }
)

function directoryCount(node) {
  return node.fileCount || 0
}

function handleNodeClick(data) {
  emit('select', data)
}

// 虚拟根节点不可拖拽
function allowDrag(node) {
  return node.data.resourceId !== ROOT_DIRECTORY_ID
}

// 仅允许同一上级目录下的相邻位置排序，禁止拖入其他目录（跨级）
function allowDrop(draggingNode, dropNode, type) {
  if (type === 'inner') {
    return false
  }
  return draggingNode.parent === dropNode.parent
}

// 拖拽结束后上报新的同级顺序，由列表页持久化
function handleNodeDrop(draggingNode, dropNode) {
  const parentNode = dropNode.parent
  const parentId = parentNode && parentNode.level > 0
    ? parentNode.data.resourceId
    : ROOT_DIRECTORY_ID
  const resourceIds = (parentNode?.childNodes || [])
    .map((node) => node.data.resourceId)
    .filter((resourceId) => resourceId !== ROOT_DIRECTORY_ID)
  emit('sort', { parentId, resourceIds })
}

defineExpose({
  setCurrentKey: (key) => treeRef.value?.setCurrentKey(key)
})
</script>

<template>
  <div class="card directory-card">
    <div class="directory-header">
      <span class="directory-title">资源目录</span>
      <span class="directory-total">共 {{ totalCount }} 个资源</span>
    </div>
    <div class="directory-tree">
      <el-tree
        ref="treeRef"
        :data="directories"
        :props="treeProps"
        node-key="resourceId"
        default-expand-all
        :expand-on-click-node="false"
        highlight-current
        draggable
        :allow-drag="allowDrag"
        :allow-drop="allowDrop"
        @node-click="handleNodeClick"
        @node-drop="handleNodeDrop"
      >
        <template #default="{ data }">
          <span class="tree-node">
            <img class="tree-node-icon" :src="folderIcon" alt="" />
            <span class="tree-node-label" :title="data.resourceName">
              {{ data.resourceName }}
            </span>
            <span class="tree-node-count">{{ directoryCount(data) }}</span>
            <span v-if="data.resourceId !== ROOT_DIRECTORY_ID" class="tree-node-actions">
              <el-button link type="primary" @click.stop="emit('edit', data)">
                <el-icon><EditPen /></el-icon>
              </el-button>
              <el-button link type="danger" @click.stop="emit('delete', data)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </span>
          </span>
        </template>
      </el-tree>
    </div>
  </div>
</template>

<style scoped lang="scss">
.directory-card {
  display: flex;
  flex-direction: column;
  width: 260px;
  flex-shrink: 0;
  overflow: hidden;

  .directory-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-shrink: 0;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--color-border);

    .directory-title {
      font-weight: 600;
      color: var(--color-text-main);
    }

    .directory-total {
      font-size: 12px;
      color: var(--color-text-placeholder);
    }
  }

  .directory-tree {
    flex: 1;
    min-height: 0;
    overflow: auto;
    margin-top: 12px;
    padding-right: 4px;

    :deep(.el-tree) {
      background: transparent;
    }

    :deep(.el-tree-node__content) {
      height: 34px;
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
        width: 18px;
        height: 18px;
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

      .tree-node-actions {
        display: none;
        align-items: center;
        flex-shrink: 0;

        .el-button {
          margin-left: 0;
          padding: 0;
          height: auto;
          font-size: 14px;
        }

        .el-button + .el-button {
          margin-left: 6px;
        }
      }

      &:hover {
        .tree-node-count {
          display: none;
        }

        .tree-node-actions {
          display: inline-flex;
        }
      }
    }
  }
}
</style>
