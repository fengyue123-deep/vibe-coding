<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDrawer from '@/components/BaseDrawer.vue'
import { loadDepartmentOptions } from '@/api/department'
import {
  addClass,
  updateClass,
  loadMajorOptions,
  loadTeacherOptions,
  loadStudentOptions
} from '@/api/class'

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
  if (props.mode === 'edit') return '编辑班级'
  if (props.mode === 'view') return '班级详情'
  return '新增班级'
})

const formRef = ref(null)
const saving = ref(false)

// 下拉选项
const departmentOptions = ref([])
const majorOptions = ref([])
const teacherOptions = ref([])
const studentOptions = ref([])

// 年级选项：当前年份向前 10 年
const currentYear = new Date().getFullYear()
const gradeOptions = computed(() => {
  const years = []
  for (let year = currentYear; year > currentYear - 10; year--) {
    years.push(String(year))
  }
  return years
})

const form = reactive({
  classCode: '',
  className: '',
  departmentId: undefined,
  majorId: undefined,
  grade: '',
  headTeacherId: undefined,
  monitorId: undefined,
  status: 1,
  remark: ''
})

const rules = {
  classCode: [{ required: true, message: '请输入班级编码', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择所属院系', trigger: 'change' }],
  majorId: [{ required: true, message: '请选择所属专业', trigger: 'change' }],
  grade: [{ required: true, message: '请选择年级', trigger: 'change' }]
}

// 编辑 / 查看时，若关联数据已停用而不在启用选项中，补入当前值避免下拉显示为 ID
function ensureOption(options, id, name) {
  if (id == null || !name) return
  if (!options.value.some((item) => item.id === id)) {
    options.value = [{ id, name }, ...options.value]
  }
}

// 切换院系时清空专业并联动刷新专业下拉
async function handleDepartmentChange() {
  form.majorId = undefined
  majorOptions.value = await loadMajorOptions(form.departmentId)
}

// 打开抽屉时初始化表单
watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) return
    formRef.value?.clearValidate()
    if (props.mode === 'create') {
      Object.assign(form, {
        classCode: '',
        className: '',
        departmentId: undefined,
        majorId: undefined,
        grade: '',
        headTeacherId: undefined,
        monitorId: undefined,
        status: 1,
        remark: ''
      })
      majorOptions.value = []
    } else if (props.row) {
      Object.assign(form, {
        classCode: props.row.classCode,
        className: props.row.className,
        departmentId: props.row.departmentId,
        majorId: props.row.majorId,
        grade: props.row.grade,
        headTeacherId: props.row.headTeacherId,
        monitorId: props.row.monitorId,
        status: props.row.status,
        remark: props.row.remark
      })
      ensureOption(departmentOptions, props.row.departmentId, props.row.departmentName)
      ensureOption(teacherOptions, props.row.headTeacherId, props.row.headTeacherName)
      ensureOption(studentOptions, props.row.monitorId, props.row.monitorName)
      majorOptions.value = await loadMajorOptions(props.row.departmentId)
      ensureOption(majorOptions, props.row.majorId, props.row.majorName)
    }
  }
)

async function handleSubmit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (props.mode === 'create') {
      await addClass({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateClass({ ...form, classId: props.row.classId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  const [departments, teachers, students] = await Promise.all([
    loadDepartmentOptions(),
    loadTeacherOptions(),
    loadStudentOptions()
  ])
  departmentOptions.value = departments
  teacherOptions.value = teachers
  studentOptions.value = students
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
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" :disabled="isView" class="class-form">
      <el-form-item label="班级编码" prop="classCode">
        <el-input v-model="form.classCode" placeholder="请输入班级编码" />
      </el-form-item>
      <el-form-item label="班级名称" prop="className">
        <el-input v-model="form.className" placeholder="请输入班级名称" />
      </el-form-item>
      <el-form-item label="所属院系" prop="departmentId">
        <el-select
          v-model="form.departmentId"
          placeholder="请选择所属院系"
          filterable
          @change="handleDepartmentChange"
        >
          <el-option
            v-for="item in departmentOptions"
            :key="item.departmentId"
            :label="item.departmentName"
            :value="item.departmentId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="所属专业" prop="majorId">
        <el-select
          v-model="form.majorId"
          placeholder="请先选择所属院系"
          filterable
          :disabled="isView || !form.departmentId"
        >
          <el-option v-for="item in majorOptions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="年级" prop="grade">
        <el-select v-model="form.grade" placeholder="请选择年级" filterable>
          <el-option v-for="year in gradeOptions" :key="year" :label="`${year}级`" :value="year" />
        </el-select>
      </el-form-item>
      <el-form-item label="班主任" prop="headTeacherId">
        <el-select v-model="form.headTeacherId" placeholder="请选择班主任" filterable clearable>
          <el-option v-for="item in teacherOptions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="班长" prop="monitorId">
        <el-select v-model="form.monitorId" placeholder="请选择班长" filterable clearable>
          <el-option v-for="item in studentOptions" :key="item.id" :label="item.name" :value="item.id" />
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
.class-form {
  max-width: 500px;
  margin: 40px auto 0;
}
</style>
