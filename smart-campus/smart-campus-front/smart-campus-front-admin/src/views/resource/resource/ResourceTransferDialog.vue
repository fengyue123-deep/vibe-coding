<script setup>
import { computed, reactive, ref, watch } from 'vue'

import BaseDialog from '@/components/BaseDialog.vue'

// 转移文件弹窗（静态模拟：仅向上抛出目标目录，由列表页批量更新目录）
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 已勾选的文件数量
  count: {
    type: Number,
    default: 0
  },
  // 可选目标目录（不含根节点）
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
  targetDirectoryId: ''
})

const rules = {
  targetDirectoryId: [{ required: true, message: '请选择目标目录', trigger: 'change' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    form.targetDirectoryId = ''
  }
)

async function handleSubmit() {
  await formRef.value.validate()
  emit('success', form.targetDirectoryId)
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" title="转移文件" width="460px">
    <div class="transfer-tip">
      已选择 <strong>{{ count }}</strong> 个文件，请选择目标目录。
    </div>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="目标目录" prop="targetDirectoryId">
        <el-tree-select
          v-model="form.targetDirectoryId"
          :data="directories"
          :props="treeProps"
          node-key="directoryId"
          default-expand-all
          :render-after-expand="false"
          placeholder="请选择目标目录"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="handleSubmit">确 定</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.transfer-tip {
  margin-bottom: 18px;
  padding: 10px 12px;
  border-radius: var(--radius-base);
  background: var(--color-primary-bg);
  color: var(--color-text-regular);
  font-size: 13px;

  strong {
    color: var(--color-primary);
  }
}
</style>
