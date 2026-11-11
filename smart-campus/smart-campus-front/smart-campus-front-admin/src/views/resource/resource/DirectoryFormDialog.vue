<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'

// 新建目录弹窗（静态模拟：仅向上抛出目录信息，由列表页维护树结构）
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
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

const treeProps = {
  label: 'directoryName',
  value: 'directoryId',
  children: 'children'
}

const formRef = ref(null)
const form = reactive({
  directoryName: '',
  parentId: ''
})

const rules = {
  directoryName: [{ required: true, message: '请输入目录名称', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    form.directoryName = ''
    form.parentId = ''
  }
)

async function handleSubmit() {
  await formRef.value.validate()
  emit('success', {
    directoryName: form.directoryName.trim(),
    parentId: form.parentId
  })
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" title="新建目录" width="460px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="目录名称" prop="directoryName">
        <el-input
          v-model="form.directoryName"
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
          node-key="directoryId"
          default-expand-all
          :render-after-expand="false"
          clearable
          placeholder="不选则创建在根目录"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="handleSubmit">保 存</el-button>
    </template>
  </BaseDialog>
</template>
