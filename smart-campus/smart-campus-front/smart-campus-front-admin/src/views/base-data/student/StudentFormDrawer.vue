<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDrawer from '@/components/BaseDrawer.vue'
import { loadClassOptions } from '@/api/class'
import { addStudent, updateStudent } from '@/api/student'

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
const isCreate = computed(() => props.mode === 'create')

const drawerTitle = computed(() => {
  if (props.mode === 'edit') return '编辑学生'
  if (props.mode === 'view') return '学生详情'
  return '新增学生'
})

const formRef = ref(null)
const saving = ref(false)

// 班级下拉选项
const classOptions = ref([])

// 入学年份选项：当前年份向前 10 年
const currentYear = new Date().getFullYear()
const admissionYearOptions = computed(() => {
  const years = []
  for (let year = currentYear; year > currentYear - 10; year--) {
    years.push(String(year))
  }
  return years
})

const form = reactive({
  username: '',
  password: '',
  studentNo: '',
  realName: '',
  gender: 1,
  classId: undefined,
  admissionYear: '',
  phone: '',
  email: '',
  status: 1
})

const rules = computed(() => ({
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: isCreate.value
    ? [{ required: true, message: '请输入登录密码', trigger: 'blur' }]
    : [],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择所属班级', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号必须为11位数字', trigger: 'blur' }
  ]
}))

// 手机号仅允许输入数字，最多 11 位
function handlePhoneInput(value) {
  form.phone = value.replace(/\D/g, '').slice(0, 11)
}

// 编辑 / 查看时，若关联班级已停用而不在启用选项中，补入当前值避免下拉显示为 ID
function ensureOption(options, id, name) {
  if (id == null || !name) return
  if (!options.value.some((item) => item.id === id)) {
    options.value = [{ id, name }, ...options.value]
  }
}

// 打开抽屉时初始化表单
watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    if (props.mode === 'create') {
      Object.assign(form, {
        username: '',
        password: '',
        studentNo: '',
        realName: '',
        gender: 1,
        classId: undefined,
        admissionYear: '',
        phone: '',
        email: '',
        status: 1
      })
    } else if (props.row) {
      Object.assign(form, {
        username: props.row.username,
        password: '',
        studentNo: props.row.studentNo,
        realName: props.row.realName,
        gender: props.row.gender,
        classId: props.row.classId,
        admissionYear: props.row.admissionYear,
        phone: props.row.phone,
        email: props.row.email,
        status: props.row.status
      })
      ensureOption(classOptions, props.row.classId, props.row.className)
    }
  }
)

async function handleSubmit() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form }
    // 编辑时密码留空表示不修改
    if (!isCreate.value && !payload.password) {
      delete payload.password
    }
    if (isCreate.value) {
      await addStudent(payload)
      ElMessage.success('新增成功')
    } else {
      await updateStudent({ ...payload, userId: props.row.userId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  classOptions.value = await loadClassOptions()
})
</script>

<template>
  <BaseDrawer
    v-model="drawerVisible"
    :title="drawerTitle"
    size="560px"
    :cancel-text="isView ? '关 闭' : '取 消'"
    footer-align="center"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" :disabled="isView" class="student-form">
      <el-form-item label="登录账号" prop="username">
        <el-input v-model="form.username" placeholder="请输入登录账号" />
      </el-form-item>
      <el-form-item v-if="!isView" label="登录密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          :placeholder="isCreate ? '请输入登录密码' : '留空表示不修改密码'"
        />
      </el-form-item>
      <el-form-item label="学号" prop="studentNo">
        <el-input v-model="form.studentNo" placeholder="请输入学号" />
      </el-form-item>
      <el-form-item label="姓名" prop="realName">
        <el-input v-model="form.realName" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="性别" prop="gender">
        <el-radio-group v-model="form.gender">
          <el-radio :value="1">男</el-radio>
          <el-radio :value="2">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="所属班级" prop="classId">
        <el-select v-model="form.classId" placeholder="请选择所属班级" filterable>
          <el-option v-for="item in classOptions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="入学年份" prop="admissionYear">
        <el-select v-model="form.admissionYear" placeholder="请选择入学年份" filterable clearable>
          <el-option v-for="year in admissionYearOptions" :key="year" :label="`${year}年`" :value="year" />
        </el-select>
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input
          v-model="form.phone"
          maxlength="11"
          inputmode="numeric"
          placeholder="请输入11位手机号（用于登录）"
          @input="handlePhoneInput"
        />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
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
.student-form {
  max-width: 500px;
  margin: 40px auto 0;
}
</style>
