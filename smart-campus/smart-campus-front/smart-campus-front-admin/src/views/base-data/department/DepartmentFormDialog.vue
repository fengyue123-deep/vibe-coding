<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import { addDepartment, updateDepartment } from '@/api/department'

const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  },
  // 弹窗模式：create / edit / view
  mode: {
    type: String,
    default: 'create'
  },
  // 编辑 / 查看时的行数据
  row: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')

const dialogTitle = computed(() => {
  if (props.mode === 'edit') return '编辑院系'
  if (props.mode === 'view') return '院系详情'
  return '新增院系'
})

const formRef = ref(null)
const saving = ref(false)

const form = reactive({
  departmentCode: '',
  departmentName: '',
  manager: '',
  status: 1,
  remark: ''
})

const rules = {
  departmentCode: [{ required: true, message: '请输入院系编码', trigger: 'blur' }],
  departmentName: [{ required: true, message: '请输入院系名称', trigger: 'blur' }]
}

// 打开弹窗时初始化表单
watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    if (props.mode === 'create') {
      Object.assign(form, { departmentCode: '', departmentName: '', manager: '', status: 1, remark: '' })
    } else if (props.row) {
      Object.assign(form, {
        departmentCode: props.row.departmentCode,
        departmentName: props.row.departmentName,
        manager: props.row.manager,
        status: props.row.status,
        remark: props.row.remark
      })
    }
  }
)

async function handleSubmit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (props.mode === 'create') {
      await addDepartment({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateDepartment({ ...form, departmentId: props.row.departmentId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <BaseDialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="480px"
    :cancel-text="isView ? '关 闭' : '取 消'"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" :disabled="isView">
      <el-form-item label="院系编码" prop="departmentCode">
        <el-input v-model="form.departmentCode" placeholder="请输入院系编码" />
      </el-form-item>
      <el-form-item label="院系名称" prop="departmentName">
        <el-input v-model="form.departmentName" placeholder="请输入院系名称" />
      </el-form-item>
      <el-form-item label="负责人" prop="manager">
        <el-input v-model="form.manager" placeholder="请输入负责人" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button v-if="!isView" type="primary" :loading="saving" @click="handleSubmit">
        保 存
      </el-button>
    </template>
  </BaseDialog>
</template>
