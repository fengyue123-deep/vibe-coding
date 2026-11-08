<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDrawer from '@/components/BaseDrawer.vue'
import { loadDepartmentOptions } from '@/api/department'
import { loadClassOptions } from '@/api/class'
import { addTeacher, updateTeacher } from '@/api/teacher'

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
  if (props.mode === 'edit') return '编辑教师'
  if (props.mode === 'view') return '教师详情'
  return '新增教师'
})

const formRef = ref(null)
const saving = ref(false)

// 下拉选项
const departmentOptions = ref([])
const classOptions = ref([])

const form = reactive({
  username: '',
  password: '',
  teacherNo: '',
  realName: '',
  gender: 1,
  departmentIds: [],
  title: '',
  entryDate: '',
  classIds: [],
  phone: '',
  email: '',
  status: 1
})

const rules = computed(() => ({
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: isCreate.value
    ? [{ required: true, message: '请输入登录密码', trigger: 'blur' }]
    : [],
  teacherNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入教师姓名', trigger: 'blur' }],
  departmentIds: [{ required: true, message: '请选择所属院系', trigger: 'change' }]
}))

// 编辑 / 查看时，若关联院系已停用而不在启用选项中，补入当前值避免下拉显示为 ID
function ensureDepartmentOptions(ids, names) {
  if (!ids || !ids.length || !names) return
  const nameList = names.split('、')
  ids.forEach((id, index) => {
    if (!departmentOptions.value.some((item) => item.departmentId === id)) {
      departmentOptions.value.push({
        departmentId: id,
        departmentName: nameList[index] || String(id)
      })
    }
  })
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
        teacherNo: '',
        realName: '',
        gender: 1,
        departmentIds: [],
        title: '',
        entryDate: '',
        classIds: [],
        phone: '',
        email: '',
        status: 1
      })
    } else if (props.row) {
      Object.assign(form, {
        username: props.row.username,
        password: '',
        teacherNo: props.row.teacherNo,
        realName: props.row.realName,
        gender: props.row.gender,
        departmentIds: props.row.departmentIds ? [...props.row.departmentIds] : [],
        title: props.row.title,
        entryDate: props.row.entryDate,
        classIds: props.row.classIds ? [...props.row.classIds] : [],
        phone: props.row.phone,
        email: props.row.email,
        status: props.row.status
      })
      ensureDepartmentOptions(props.row.departmentIds, props.row.departmentNames)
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
      await addTeacher(payload)
      ElMessage.success('新增成功')
    } else {
      await updateTeacher({ ...payload, userId: props.row.userId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  const [departments, classes] = await Promise.all([
    loadDepartmentOptions(),
    loadClassOptions()
  ])
  departmentOptions.value = departments
  classOptions.value = classes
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
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" :disabled="isView" class="teacher-form">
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
      <el-form-item label="工号" prop="teacherNo">
        <el-input v-model="form.teacherNo" placeholder="请输入工号" />
      </el-form-item>
      <el-form-item label="教师姓名" prop="realName">
        <el-input v-model="form.realName" placeholder="请输入教师姓名" />
      </el-form-item>
      <el-form-item label="性别" prop="gender">
        <el-radio-group v-model="form.gender">
          <el-radio :value="1">男</el-radio>
          <el-radio :value="2">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="所属院系" prop="departmentIds">
        <el-select
          v-model="form.departmentIds"
          placeholder="请选择所属院系"
          filterable
          multiple
          clearable
        >
          <el-option
            v-for="item in departmentOptions"
            :key="item.departmentId"
            :label="item.departmentName"
            :value="item.departmentId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="职称" prop="title">
        <el-input v-model="form.title" placeholder="请输入职称，如教授 / 副教授" />
      </el-form-item>
      <el-form-item label="入职日期" prop="entryDate">
        <el-date-picker
          v-model="form.entryDate"
          type="date"
          placeholder="请选择入职日期"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="带班班级" prop="classIds">
        <el-select
          v-model="form.classIds"
          placeholder="请选择带班班级"
          multiple
          filterable
          clearable
        >
          <el-option v-for="item in classOptions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入手机号" />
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
.teacher-form {
  max-width: 500px;
  margin: 40px auto 0;
}
</style>
