<script setup>
import { computed, reactive, ref, watch } from 'vue'

import BaseDialog from '@/components/BaseDialog.vue'
import {
  formatFileSize,
  formatMediaInfo,
  resourceStatusMeta,
  resourceTypeLabel,
  RESOURCE_TYPE_OPTIONS
} from './resourceMeta'

// 资源查看 / 编辑弹窗：编辑结果通过 success 事件回传给列表页，由列表页调用接口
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
  label: 'resourceName',
  value: 'resourceId',
  children: 'children'
}

function findDirectory(nodes, resourceId) {
  for (const node of nodes) {
    if (node.resourceId === resourceId) return node
    const found = findDirectory(node.children || [], resourceId)
    if (found) return found
  }
  return null
}

const directoryName = computed(() => {
  const directory = findDirectory(props.directories, props.row?.parentId)
  return directory?.resourceName || '-'
})

const formRef = ref(null)
const uploadRef = ref(null)
// 重新上传选择的新文件（原始 File 对象）
const newFile = ref(null)

// 重命名时只展示主名称，扩展名不参与编辑，保存时再补回
function stripExtension(name, ext) {
  if (!name) return ''
  if (ext && name.toLowerCase().endsWith('.' + ext.toLowerCase())) {
    return name.slice(0, -(ext.length + 1))
  }
  return name
}

function appendExtension(name, ext) {
  if (!ext || !name) return name
  return name.toLowerCase().endsWith('.' + ext.toLowerCase()) ? name : `${name}.${ext}`
}
const form = reactive({
  resourceName: '',
  resourceType: 1,
  parentId: '',
  description: ''
})

const rules = {
  resourceName: [{ required: true, message: '请输入资源名称', trigger: 'blur' }],
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  parentId: [{ required: true, message: '请选择所属目录', trigger: 'change' }]
}

// 文件大小展示：优先展示待上传的新文件
const displayFileSize = computed(() =>
  formatFileSize(newFile.value ? newFile.value.size : props.row?.fileSize)
)

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible || !props.row) return
    formRef.value?.clearValidate()
    newFile.value = null
    uploadRef.value?.clearFiles()
    Object.assign(form, {
      resourceName: stripExtension(props.row.resourceName, props.row.fileExt),
      resourceType: props.row.resourceType,
      parentId: props.row.parentId,
      description: props.row.description || ''
    })
  }
)

function handleFileChange(uploadFile) {
  newFile.value = uploadFile.raw || null
}

// 已选过一个文件后再次选择时，用新文件覆盖
function handleFileExceed(files) {
  uploadRef.value?.clearFiles()
  newFile.value = files[0] || null
}

function handleCancelReupload() {
  newFile.value = null
  uploadRef.value?.clearFiles()
}

async function handleSubmit() {
  await formRef.value.validate()
  emit('success', {
    resourceId: props.row.resourceId,
    resourceName: appendExtension(form.resourceName.trim(), props.row.fileExt),
    resourceType: form.resourceType,
    parentId: form.parentId || '0',
    description: form.description,
    file: newFile.value
  })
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
      <el-descriptions-item label="时长">{{ formatMediaInfo(row || {}) }}</el-descriptions-item>
      <el-descriptions-item label="处理状态">
        <el-tag :type="resourceStatusMeta(row?.status).type" effect="light" size="small">
          {{ resourceStatusMeta(row?.status).label }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="上传人">{{ row?.uploaderName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="上传时间">{{ row?.createTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="描述">{{ row?.description || '-' }}</el-descriptions-item>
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
      <el-form-item label="所属目录" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="directories"
          :props="treeProps"
          node-key="resourceId"
          default-expand-all
          :render-after-expand="false"
          check-strictly
          placeholder="请选择所属目录"
        />
      </el-form-item>
      <el-form-item label="资源文件">
        <div class="resource-file">
          <div class="file-info">
            <el-icon class="file-icon"><Document /></el-icon>
            <span class="file-name" :title="newFile?.name || row?.resourceName">
              {{ newFile?.name || row?.resourceName }}
            </span>
            <span class="file-size">{{ displayFileSize }}</span>
            <el-tag v-if="newFile" type="warning" effect="light" size="small">待上传</el-tag>
          </div>
          <div class="file-actions">
            <el-upload
              ref="uploadRef"
              :auto-upload="false"
              :show-file-list="false"
              :limit="1"
              :on-change="handleFileChange"
              :on-exceed="handleFileExceed"
            >
              <el-button link type="primary">重新上传</el-button>
            </el-upload>
            <el-button v-if="newFile" link type="danger" @click="handleCancelReupload">
              取消
            </el-button>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="时长">
        <span class="readonly-text">
          {{ newFile ? '上传后自动识别' : formatMediaInfo(row || {}) }}
        </span>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="3" maxlength="1000" placeholder="请输入描述" />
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

.resource-file {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  width: 100%;

  .file-info {
    display: flex;
    align-items: center;
    gap: 6px;
    min-width: 0;
  }

  .file-icon {
    flex-shrink: 0;
    color: var(--color-primary);
  }

  .file-name {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .file-size {
    flex-shrink: 0;
    font-size: 12px;
    color: var(--color-text-placeholder);
  }

  .file-actions {
    display: flex;
    align-items: center;
    flex-shrink: 0;
  }
}
</style>
