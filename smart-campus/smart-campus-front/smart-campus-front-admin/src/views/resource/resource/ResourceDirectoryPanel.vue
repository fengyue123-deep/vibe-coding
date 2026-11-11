<script setup>
import { ref, watch } from 'vue'

import { folderIcon } from './resourceIcons'

// 资源目录树面板：展示完整目录结构，按目录统计资源数量
const ROOT_DIRECTORY_ID = 'root'

const props = defineProps({
  // 完整目录树（含虚拟根节点）
  directories: {
    type: Array,
    default: () => []
  },
  // 当前资源列表，用于计算各目录资源数量
  resources: {
    type: Array,
    default: () => []
  },
  // 当前选中目录
  selectedId: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['select'])

const treeRef = ref(null)

const treeProps = {
  children: 'children',
  label: 'directoryName'
}

watch(
  () => props.selectedId,
  (id) => {
    treeRef.value?.setCurrentKey(id)
  }
)

function directoryCount(node) {
  if (node.directoryId === ROOT_DIRECTORY_ID) {
    return props.resources.length
  }
  return props.resources.filter((item) => item.directoryId === node.directoryId).length
}

function handleNodeClick(data) {
  emit('select', data)
}

defineExpose({
  setCurrentKey: (key) => treeRef.value?.setCurrentKey(key)
})
</script>

<template>
  <div class="card directory-card">
    <div class="directory-header">
      <span class="directory-title">资源目录</span>
      <span class="directory-total">共 {{ resources.length }} 个资源</span>
    </div>
    <div class="directory-tree">
      <el-tree
        ref="treeRef"
        :data="directories"
        :props="treeProps"
        node-key="directoryId"
        default-expand-all
        :expand-on-click-node="false"
        highlight-current
        @node-click="handleNodeClick"
      >
        <template #default="{ data }">
          <span class="tree-node">
            <img class="tree-node-icon" :src="folderIcon" alt="" />
            <span class="tree-node-label" :title="data.directoryName">
              {{ data.directoryName }}
            </span>
            <span class="tree-node-count">{{ directoryCount(data) }}</span>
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
    }
  }
}
</style>
