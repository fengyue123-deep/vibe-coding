<script setup>
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { addStudyPlan, loadPlanCourseOptions } from '@/api/plan'
import { toDateString } from '@/utils/planDate'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'created'])

const formRef = ref(null)
const submitting = ref(false)
const courseLoading = ref(false)
const courses = ref([])

const form = reactive({
  courseId: '',
  chapterId: '',
  planDate: '',
  timeRange: [],
  priority: 2,
  remark: ''
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  chapterId: [{ required: true, message: '请选择章节', trigger: 'change' }],
  planDate: [{ required: true, message: '请选择计划日期', trigger: 'change' }],
  timeRange: [{ required: true, validator: validateTimeRange, trigger: 'change' }]
}

const chapterOptions = computed(() => {
  const course = courses.value.find((item) => item.courseId === form.courseId)
  return course ? course.chapters : []
})

function validateTimeRange(rule, value, callback) {
  if (!value || value.length !== 2 || !value[0] || !value[1]) {
    callback(new Error('请选择学习时段'))
    return
  }
  if (value[0] >= value[1]) {
    callback(new Error('结束时间需晚于开始时间'))
    return
  }
  callback()
}

function disabledDate(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

function handleCourseChange() {
  form.chapterId = ''
}

function resetForm() {
  form.courseId = ''
  form.chapterId = ''
  form.planDate = toDateString()
  form.timeRange = []
  form.priority = 2
  form.remark = ''
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

async function loadCourses() {
  if (courses.value.length) {
    return
  }
  courseLoading.value = true
  try {
    const data = await loadPlanCourseOptions()
    courses.value = Array.isArray(data) ? data : []
  } finally {
    courseLoading.value = false
  }
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      resetForm()
      loadCourses()
    }
  }
)

function handleClose() {
  emit('update:modelValue', false)
}

async function handleSubmit() {
  if (!formRef.value) {
    return
  }
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    const [startTime, endTime] = form.timeRange
    const plan = await addStudyPlan({
      courseId: form.courseId,
      chapterId: form.chapterId,
      planDate: form.planDate,
      startTime,
      endTime,
      priority: form.priority,
      remark: form.remark.trim()
    })
    emit('created', plan)
    ElMessage.success('学习计划添加成功')
    handleClose()
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <el-dialog
    :model-value="modelValue"
    title="新增学习计划"
    width="520px"
    align-center
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="88px" class="plan-form">
      <el-form-item label="学习课程" prop="courseId">
        <el-select
          v-model="form.courseId"
          filterable
          placeholder="请选择课程"
          :loading="courseLoading"
          class="plan-select"
          @change="handleCourseChange"
        >
          <el-option
            v-for="course in courses"
            :key="course.courseId"
            :label="course.courseName"
            :value="course.courseId"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="学习章节" prop="chapterId">
        <el-select
          v-model="form.chapterId"
          filterable
          :disabled="!form.courseId"
          :placeholder="form.courseId ? '请选择章节' : '请先选择课程'"
          class="plan-select"
        >
          <el-option
            v-for="chapter in chapterOptions"
            :key="chapter.chapterId"
            :label="chapter.chapterName"
            :value="chapter.chapterId"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="计划日期" prop="planDate">
        <el-date-picker
          v-model="form.planDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择计划日期"
          :disabled-date="disabledDate"
          class="plan-select"
        />
      </el-form-item>

      <el-form-item label="学习时段" prop="timeRange">
        <el-time-picker
          v-model="form.timeRange"
          is-range
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          format="HH:mm"
          value-format="HH:mm"
          class="plan-select"
        />
      </el-form-item>

      <el-form-item label="优先级" prop="priority">
        <el-radio-group v-model="form.priority">
          <el-radio-button :value="1">高优先级</el-radio-button>
          <el-radio-button :value="2">普通</el-radio-button>
          <el-radio-button :value="3">低优先级</el-radio-button>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="学习备注" prop="remark">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="选填，如本次学习目标、重点提示等"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button round @click="handleClose">取消</el-button>
      <el-button type="primary" round :loading="submitting" @click="handleSubmit">添加计划</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.plan-form {
  padding-top: 6px;
}

.plan-select {
  width: 100%;
}

:deep(.el-date-editor.plan-select) {
  width: 100%;
}
</style>
