<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDrawer from '@/components/BaseDrawer.vue'
import { loadDepartmentOptions } from '@/api/department'
import { addMajor, updateMajor } from '@/api/major'

const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  },
  // 抽屉模式：create / edit / view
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

const drawerVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')

const drawerTitle = computed(() => {
  if (props.mode === 'edit') return '编辑专业'
  if (props.mode === 'view') return '专业详情'
  return '新增专业'
})

const formRef = ref(null)
const saving = ref(false)

// 所属院系下拉选项
const departmentOptions = ref([])

const form = reactive({
  majorCode: '',
  majorName: '',
  departmentId: undefined,
  status: 1,
  remark: ''
})

const rules = {
  majorCode: [{ required: true, message: '请输入专业编码', trigger: 'blur' }],
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择所属院系', trigger: 'change' }]
}

// 打开抽屉时初始化表单
watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    if (props.mode === 'create') {
      Object.assign(form, {
        majorCode: '',
        majorName: '',
        departmentId: undefined,
        status: 1,
        remark: ''
      })
    } else if (props.row) {
      Object.assign(form, {
        majorCode: props.row.majorCode,
        majorName: props.row.majorName,
        departmentId: props.row.departmentId,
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
      await addMajor({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateMajor({ ...form, majorId: props.row.majorId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  departmentOptions.value = await loadDepartmentOptions()
})
</script>

<template>
  <BaseDrawer
    v-model="drawerVisible"
    :title="drawerTitle"
    size="520px"
    :cancel-text="isView ? '关 闭' : '取 消'"
    footer-align="center"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" :disabled="isView" class="major-form">
      <el-form-item label="专业编码" prop="majorCode">
        <el-input v-model="form.majorCode" placeholder="请输入专业编码" />
      </el-form-item>
      <el-form-item label="专业名称" prop="majorName">
        <el-input v-model="form.majorName" placeholder="请输入专业名称" />
      </el-form-item>
      <el-form-item label="所属院系" prop="departmentId">
        <el-select v-model="form.departmentId" placeholder="请选择所属院系" filterable>
          <el-option
            v-for="item in departmentOptions"
            :key="item.departmentId"
            :label="item.departmentName"
            :value="item.departmentId"
          />
        </el-select>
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
  </BaseDrawer>
</template>

<style scoped lang="scss">
// 表单在抽屉中居中显示，输入框不贴紧右侧
.major-form {
  max-width: 460px;
  margin: 80px auto 0;
}
</style>