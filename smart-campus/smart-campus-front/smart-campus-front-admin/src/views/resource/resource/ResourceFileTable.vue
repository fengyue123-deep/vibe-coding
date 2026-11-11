<script setup>
import { ref } from 'vue'

import BaseDataTable from '@/components/BaseDataTable.vue'
import {
  formatFileSize,
  formatMediaInfo,
  processStatusMeta,
  resourceTypeLabel,
  RESOURCE_TYPE_TAG
} from './mockData'
import { getResourceIcon } from './resourceIcons'

defineProps({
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
  }
})

const emit = defineEmits(['page-change', 'selection-change', 'view', 'edit', 'delete'])

const tableRef = ref(null)

const columns = [
  { prop: 'resourceName', label: '资源名称', minWidth: 260, slot: 'name' },
  { prop: 'resourceType', label: '类型', width: 90, align: 'center', slot: 'type' },
  {
    prop: 'fileSize',
    label: '大小',
    width: 100,
    formatter: (row) => formatFileSize(row.fileSize)
  },
  {
    prop: 'mediaInfo',
    label: '时长 / 页数',
    width: 110,
    formatter: (row) => formatMediaInfo(row)
  },
  { prop: 'processStatus', label: '处理状态', width: 100, align: 'center', slot: 'processStatus' },
  { prop: 'uploaderName', label: '上传人', width: 100 },
  { prop: 'createTime', label: '上传时间', width: 170 },
  { prop: 'operation', label: '操作', width: 180, slot: 'operation', fixed: 'right' }
]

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
    row-key="resourceId"
    @page-change="handlePageChange"
    @selection-change="handleSelectionChange"
  >
    <template #name="{ row }">
      <div class="resource-name">
        <img class="resource-icon" :src="getResourceIcon(row)" alt="" />
        <span class="resource-name-text" :title="row.resourceName">
          {{ row.resourceName }}
        </span>
      </div>
    </template>
    <template #type="{ row }">
      <el-tag :type="RESOURCE_TYPE_TAG[row.resourceType]" effect="light" size="small">
        {{ resourceTypeLabel(row.resourceType) }}
      </el-tag>
    </template>
    <template #processStatus="{ row }">
      <el-tag :type="processStatusMeta(row.processStatus).type" effect="light" size="small">
        {{ processStatusMeta(row.processStatus).label }}
      </el-tag>
    </template>
    <template #operation="{ row }">
      <el-button link type="primary" @click="emit('view', row)">查看</el-button>
      <el-button link type="primary" @click="emit('edit', row)">编辑</el-button>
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

  .resource-icon {
    flex-shrink: 0;
    width: 26px;
    height: 26px;
    object-fit: contain;
  }

  .resource-name-text {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>
