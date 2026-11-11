<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import {
  formatFileSize,
  formatMediaInfo,
  processStatusMeta,
  resourceTypeLabel,
  RESOURCE_TYPE_OPTIONS
} from './mockData'

// 资源查看 / 编辑弹窗（静态模拟：编辑结果通过 success 事件回传给列表页）
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 弹窗模式：view / edit
  mode: {
    type: String,
    default: 'view'
  },
  // 当前资源行
  row: {
    type: Object,
    default: null
  },
  // 可选目录（不含根节点）
  directories: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')

const dialogTitle = computed(() => (isView.value ? '资源详情' : '编辑资源'))

const treeProps = {
  label: 'directoryName',
  value: 'directoryId',
  children: 'children'
}

function findDirectory(nodes, directoryId) {
  for (const node of nodes) {
    if (node.directoryId === directoryId) return node
    const found = findDirectory(node.children || [], directoryId)
    if (found) return found
  }
  return null
}

const directoryName = computed(() => {
  const directory = findDirectory(props.directories, props.row?.directoryId)
  return directory?.directoryName || '-'
})

const formRef = ref(null)
const form = reactive({
  resourceName: '',
  resourceType: 1,
  directoryId: '',
  remark: ''
})

const rules = {
  resourceName: [{ required: true, message: '请输入资源名称', trigger: 'blur' }],
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  directoryId: [{ required: true, message: '请选择所属目录', trigger: 'change' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible || !props.row) return
    formRef.value?.clearValidate()
    Object.assign(form, {
      resourceName: props.row.resourceName,
      resourceType: props.row.resourceType,
      directoryId: props.row.directoryId,
      remark: props.row.remark || ''
    })
  }
)

async function handleSubmit() {
  await formRef.value.validate()
  emit('success', {
    resourceId: props.row.resourceId,
    resourceName: form.resourceName.trim(),
    resourceType: form.resourceType,
    directoryId: form.directoryId,
    remark: form.remark
  })
  ElMessage.success('修改成功')
}
</script>

<template>
  <BaseDialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="520px"
    :cancel-text="isView ? '关 闭' : '取 消'"
  >
    <el-descriptions v-if="isView" :column="1" border class="resource-detail">
      <el-descriptions-item label="资源名称">{{ row?.resourceName }}</el-descriptions-item>
      <el-descriptions-item label="资源类型">{{ resourceTypeLabel(row?.resourceType) }}</el-descriptions-item>
      <el-descriptions-item label="所属目录">{{ directoryName }}</el-descriptions-item>
      <el-descriptions-item label="文件类型">{{ row?.fileExt || '-' }}</el-descriptions-item>
      <el-descriptions-item label="文件大小">{{ formatFileSize(row?.fileSize) }}</el-descriptions-item>
      <el-descriptions-item label="时长 / 页数">{{ formatMediaInfo(row || {}) }}</el-descriptions-item>
      <el-descriptions-item label="处理状态">
        <el-tag :type="processStatusMeta(row?.processStatus).type" effect="light" size="small">
          {{ processStatusMeta(row?.processStatus).label }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="上传人">{{ row?.uploaderName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="上传时间">{{ row?.createTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="备注">{{ row?.remark || '-' }}</el-descriptions-item>
    </el-descriptions>

    <el-form v-else ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="资源名称" prop="resourceName">
        <el-input v-model="form.resourceName" maxlength="200" placeholder="请输入资源名称" />
      </el-form-item>
      <el-form-item label="资源类型" prop="resourceType">
        <el-select v-model="form.resourceType" placeholder="请选择资源类型" filterable>
          <el-option
            v-for="item in RESOURCE_TYPE_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="所属目录" prop="directoryId">
        <el-tree-select
          v-model="form.directoryId"
          :data="directories"
          :props="treeProps"
          node-key="directoryId"
          default-expand-all
          :render-after-expand="false"
          placeholder="请选择所属目录"
        />
      </el-form-item>
      <el-form-item label="文件大小">
        <span class="readonly-text">{{ formatFileSize(row?.fileSize) }}</span>
      </el-form-item>
      <el-form-item label="时长 / 页数">
        <span class="readonly-text">{{ formatMediaInfo(row || {}) }}</span>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" placeholder="请输入备注" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button v-if="!isView" type="primary" @click="handleSubmit">保 存</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.resource-detail {
  :deep(.el-descriptions__label) {
    width: 110px;
  }
}

.readonly-text {
  color: var(--color-text-regular);
}
</style>
