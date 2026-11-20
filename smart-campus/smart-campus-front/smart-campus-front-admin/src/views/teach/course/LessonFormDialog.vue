<script setup>
import { computed, reactive, ref, watch } from 'vue'

import BaseDialog from '@/components/BaseDialog.vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 模式：create / edit
  mode: {
    type: String,
    default: 'create'
  },
  // 编辑时的课时行
  row: {
    type: Object,
    default: null
  },
  // 新增时的默认排序
  defaultSortOrder: {
    type: Number,
    default: 1
  }
})

const emit = defineEmits(['update:modelValue', 'submit'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isEdit = computed(() => props.mode === 'edit')
const dialogTitle = computed(() => (isEdit.value ? '编辑课时' : '新增课时'))

const formRef = ref(null)

const form = reactive({
  lessonName: '',
  description: '',
  sortOrder: 1,
  status: 1
})

const rules = {
  lessonName: [{ required: true, message: '请输入课时名称', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    if (isEdit.value && props.row) {
      Object.assign(form, {
        lessonName: props.row.lessonName || '',
        description: props.row.description || '',
        sortOrder: props.row.sortOrder == null ? 1 : Number(props.row.sortOrder),
        status: props.row.status == null ? 1 : props.row.status
      })
    } else {
      Object.assign(form, {
        lessonName: '',
        description: '',
        sortOrder: props.defaultSortOrder || 1,
        status: 1
      })
    }
    formRef.value?.clearValidate()
  }
)

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  emit('submit', {
    lessonName: form.lessonName.trim(),
    description: form.description ? form.description.trim() : '',
    sortOrder: form.sortOrder,
    status: form.status
  })
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" :title="dialogTitle" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
      <el-form-item label="课时名称" prop="lessonName">
        <el-input v-model="form.lessonName" maxlength="200" placeholder="如：1.1 开发环境搭建" />
      </el-form-item>
      <el-form-item label="课时说明">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="1000"
          show-word-limit
          placeholder="请输入课时说明（选填）"
        />
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sortOrder" :min="1" :max="999" controls-position="right" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button type="primary" @click="handleSubmit">确 定</el-button>
    </template>
  </BaseDialog>
</template>
