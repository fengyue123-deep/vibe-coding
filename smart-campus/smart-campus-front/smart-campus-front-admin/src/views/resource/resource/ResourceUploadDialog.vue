<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import { RESOURCE_TYPE_OPTIONS } from './resourceMeta'

// 上传资源弹窗：向上抛出原始文件与目标目录，由列表页调用上传接口
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 可选上传目录（不含根节点）
  directories: {
    type: Array,
    default: () => []
  },
  // 当前选中的目录，作为默认上传目录
  defaultDirectoryId: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const treeProps = {
  label: 'resourceName',
  value: 'resourceId',
  children: 'children'
}

const formRef = ref(null)
const fileList = ref([])
const form = reactive({
  parentId: '',
  resourceType: 1
})

const rules = {
  parentId: [{ required: true, message: '请选择上传目录', trigger: 'change' }],
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    fileList.value = []
    form.resourceType = 1
    form.parentId = props.defaultDirectoryId
  }
)

function handleExceed() {
  ElMessage.warning('单次最多选择 20 个文件')
}

async function handleSubmit() {
  await formRef.value.validate()
  if (!fileList.value.length) {
    ElMessage.warning('请选择需要上传的文件')
    return
  }
  emit('success', {
    parentId: form.parentId,
    resourceType: form.resourceType,
    files: fileList.value.map((file) => file.raw).filter(Boolean)
  })
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" title="上传资源" width="560px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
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
      <el-form-item label="上传目录" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="directories"
          :props="treeProps"
          node-key="resourceId"
          default-expand-all
          :render-after-expand="false"
          check-strictly
          placeholder="请选择上传目录"
        />
      </el-form-item>
      <el-form-item label="文件">
        <el-upload
          v-model:file-list="fileList"
          class="upload-area"
          drag
          multiple
          :auto-upload="false"
          :limit="20"
          :on-exceed="handleExceed"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">将文件拖到此处，或<em>点击选择</em></div>
          <template #tip>
            <div class="el-upload__tip">
              支持视频、图片、文档、压缩包等，单次最多 20 个文件；最多同时上传 5 个，其余自动排队
            </div>
          </template>
        </el-upload>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="handleSubmit">开始上传</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.upload-area {
  width: 100%;

  :deep(.el-upload) {
    width: 100%;
  }

  :deep(.el-upload-dragger) {
    width: 100%;
  }
}
</style>
