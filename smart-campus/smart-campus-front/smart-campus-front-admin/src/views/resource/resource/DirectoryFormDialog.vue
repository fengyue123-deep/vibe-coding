<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'

// 新建 / 编辑目录弹窗：向上抛出目录信息，由列表页调用后端接口并刷新目录树
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 弹窗模式：create / edit
  mode: {
    type: String,
    default: 'create'
  },
  // 编辑时的目录数据（含上级目录 parentId）
  row: {
    type: Object,
    default: null
  },

  // 可选的上级目录（不含根节点，不选则创建在根目录）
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

const isEdit = computed(() => props.mode === 'edit')

const dialogTitle = computed(() => (isEdit.value ? '编辑目录' : '新建目录'))

const treeProps = {
  label: 'resourceName',
  value: 'resourceId',
  children: 'children'
}

const formRef = ref(null)
const form = reactive({
  resourceName: '',
  parentId: ''
})

const rules = {
  resourceName: [{ required: true, message: '请输入目录名称', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    form.resourceName = isEdit.value ? props.row?.resourceName || '' : ''
    form.parentId = isEdit.value ? props.row?.parentId || '' : ''
  }
)

async function handleSubmit() {
  await formRef.value.validate()
  emit('success', {
    ...(isEdit.value ? { resourceId: props.row.resourceId } : {}),
    resourceName: form.resourceName.trim(),
    parentId: form.parentId || '0'
  })
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" :title="dialogTitle" width="460px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="目录名称" prop="resourceName">
        <el-input
          v-model="form.resourceName"
          maxlength="50"
          show-word-limit
          placeholder="请输入目录名称"
        />
      </el-form-item>
      <el-form-item label="上级目录" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="directories"
          :props="treeProps"
          node-key="resourceId"
          default-expand-all
          :render-after-expand="false"
          check-strictly
          clearable
          :placeholder="isEdit ? '不选则位于根目录' : '不选则创建在根目录'"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="handleSubmit">保 存</el-button>
    </template>
  </BaseDialog>
</template>
