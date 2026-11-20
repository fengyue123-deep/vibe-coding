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
  // 编辑时的章节行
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
const dialogTitle = computed(() => (isEdit.value ? '编辑章节' : '新增章节'))

const formRef = ref(null)

const form = reactive({
  chapterName: '',
  description: '',
  sortOrder: 1
})

const rules = {
  chapterName: [{ required: true, message: '请输入章节名称', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    if (isEdit.value && props.row) {
      Object.assign(form, {
        chapterName: props.row.chapterName || '',
        description: props.row.description || '',
        sortOrder: props.row.sortOrder == null ? 1 : Number(props.row.sortOrder)
      })
    } else {
      Object.assign(form, {
        chapterName: '',
        description: '',
        sortOrder: props.defaultSortOrder || 1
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
    chapterName: form.chapterName.trim(),
    description: form.description ? form.description.trim() : '',
    sortOrder: form.sortOrder
  })
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" :title="dialogTitle" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
      <el-form-item label="章节名称" prop="chapterName">
        <el-input v-model="form.chapterName" maxlength="200" placeholder="如：第1章 Java 入门" />
      </el-form-item>
      <el-form-item label="章节说明">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="1000"
          show-word-limit
          placeholder="请输入章节说明（选填）"
        />
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sortOrder" :min="1" :max="999" controls-position="right" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button type="primary" @click="handleSubmit">确 定</el-button>
    </template>
  </BaseDialog>
</template>
