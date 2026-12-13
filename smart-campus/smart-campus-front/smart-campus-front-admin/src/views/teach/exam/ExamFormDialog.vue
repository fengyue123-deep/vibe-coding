<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import { addExam, updateExam, getExamDetail, loadExamFormOptions } from '@/api/exam'

const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  },
  // 模式：create / edit / view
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

const emit = defineEmits(['update:modelValue', 'success', 'grade'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const isCreate = computed(() => props.mode === 'create')

const dialogTitle = computed(() => {
  if (props.mode === 'edit') return '编辑考试'
  if (props.mode === 'view') return '考试详情'
  return '新增考试'
})

const formRef = ref(null)
const saving = ref(false)
const loading = ref(false)

const paperOptions = ref([])
const courseOptions = ref([])
const classOptions = ref([])

const form = reactive({
  examName: '',
  courseId: '',
  paperId: '',
  classIds: [],
  startTime: '',
  endTime: '',
  status: 1,
  description: ''
})

// 创建人（查看 / 编辑时展示）
const creatorName = ref('')

// 所选试卷：考试时长与及格分直接沿用试卷配置
const selectedPaper = computed(
  () => paperOptions.value.find((item) => item.paperId === form.paperId) || null
)

function formatScore(value) {
  const num = Number(value || 0)
  if (Number.isNaN(num)) return '0'
  return String(Math.round(num * 100) / 100)
}

// 时间均为 yyyy-MM-dd HH:mm:ss 定长字符串，可直接按字典序比较
function validateEndTime(rule, value, callback) {
  if (value && form.startTime && value <= form.startTime) {
    callback(new Error('截止时间必须晚于开考时间'))
    return
  }
  callback()
}

const rules = {
  examName: [{ required: true, message: '请输入考试名称', trigger: 'blur' }],
  paperId: [{ required: true, message: '请选择考试试卷', trigger: 'change' }],
  classIds: [{ required: true, type: 'array', min: 1, message: '请至少选择一个参考班级', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开考时间', trigger: 'change' }],
  endTime: [
    { required: true, message: '请选择截止时间', trigger: 'change' },
    { validator: validateEndTime, trigger: 'change' }
  ]
}

function resetForm() {
  Object.assign(form, {
    examName: '',
    courseId: '',
    paperId: '',
    classIds: [],
    startTime: '',
    endTime: '',
    status: 1,
    description: ''
  })
  creatorName.value = ''
}

async function loadOptions() {
  const options = await loadExamFormOptions()
  paperOptions.value = options.papers || []
  courseOptions.value = options.courses || []
  classOptions.value = options.classes || []
}

async function loadDetail() {
  if (!props.row?.examId) return
  loading.value = true
  try {
    const detail = await getExamDetail(props.row.examId)
    // 已停用的试卷 / 课程 / 班级可能不在下拉中，补入当前值以保证回显
    if (detail.paperId && !paperOptions.value.some((item) => item.paperId === detail.paperId)) {
      paperOptions.value.unshift({
        paperId: detail.paperId,
        paperName: detail.paperName || detail.paperId,
        duration: detail.duration,
        passScore: detail.passScore
      })
    }
    if (detail.courseId && !courseOptions.value.some((item) => item.courseId === detail.courseId)) {
      courseOptions.value.unshift({ courseId: detail.courseId, courseName: detail.courseName || detail.courseId })
    }
    const classIds = (detail.classIds || []).map((item) => Number(item))
    classIds.forEach((classId, index) => {
      if (!classOptions.value.some((item) => item.classId === classId)) {
        const className = (detail.classNames || [])[index] || `班级 ${classId}`
        classOptions.value.push({ classId, className })
      }
    })

    Object.assign(form, {
      examName: detail.examName || '',
      courseId: detail.courseId || '',
      paperId: detail.paperId || '',
      classIds,
      startTime: detail.startTime || '',
      endTime: detail.endTime || '',
      status: detail.status == null ? 1 : detail.status,
      description: detail.description || ''
    })
    creatorName.value = detail.creatorName || '-'
  } finally {
    loading.value = false
  }
}

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) return
    resetForm()
    formRef.value?.clearValidate()
    await loadOptions()
    if (props.mode !== 'create') {
      await loadDetail()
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
  saving.value = true
  try {
    const payload = {
      examName: form.examName.trim(),
      courseId: form.courseId || '',
      paperId: form.paperId,
      classIds: form.classIds,
      startTime: form.startTime,
      endTime: form.endTime,
      status: form.status,
      description: form.description ? form.description.trim() : ''
    }
    if (isCreate.value) {
      await addExam(payload)
      ElMessage.success('新增成功')
    } else {
      await updateExam({ ...payload, examId: props.row.examId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" :title="dialogTitle" width="760px" :show-cancel="!isView">
    <div v-loading="loading">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px" :disabled="isView">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="考试名称" prop="examName">
              <el-input v-model="form.examName" maxlength="200" placeholder="请输入考试名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属课程">
              <el-select
                v-model="form.courseId"
                filterable
                clearable
                placeholder="不选表示跨课程统考"
              >
                <el-option
                  v-for="item in courseOptions"
                  :key="item.courseId"
                  :label="item.courseName"
                  :value="item.courseId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="考试试卷" prop="paperId">
              <el-select v-model="form.paperId" filterable placeholder="请选择考试试卷">
                <el-option
                  v-for="item in paperOptions"
                  :key="item.paperId"
                  :label="item.paperName"
                  :value="item.paperId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="参考班级" prop="classIds">
              <el-select
                v-model="form.classIds"
                multiple
                collapse-tags
                collapse-tags-tooltip
                filterable
                placeholder="请选择参加考试的班级"
              >
                <el-option
                  v-for="item in classOptions"
                  :key="item.classId"
                  :label="item.className"
                  :value="item.classId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开考时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                placeholder="请选择开考时间"
                class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止时间" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                placeholder="请选择截止时间"
                class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="考试规则">
              <div v-if="selectedPaper" class="rule-text">
                <span>
                  考试时长：
                  <strong>{{ selectedPaper.duration > 0 ? `${selectedPaper.duration} 分钟` : '不限时' }}</strong>
                </span>
                <span>
                  及格分：
                  <strong>
                    {{ Number(selectedPaper.passScore) > 0 ? `${formatScore(selectedPaper.passScore)} 分` : '不设' }}
                  </strong>
                </span>
                <span class="rule-tip">（沿用所选考试试卷的配置，无需单独填写）</span>
              </div>
              <span v-else class="rule-placeholder">选择考试试卷后自动带出考试时长与及格分</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col v-if="!isCreate" :span="12">
            <el-form-item label="创建人">
              <el-input :model-value="creatorName" disabled placeholder="-" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="考试说明">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                maxlength="1000"
                show-word-limit
                placeholder="请输入考试说明（选填）"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <template v-if="!isView" #footer>
      <el-button type="primary" :loading="saving" @click="handleSubmit">保 存</el-button>
    </template>
    <template v-else #footer="{ close }">
      <el-button @click="close">关 闭</el-button>
      <el-button type="primary" @click="emit('grade', props.row)">批阅试卷</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
:deep(.el-input-number) {
  width: 100%;
}

:deep(.el-select) {
  width: 100%;
}

.full-width {
  width: 100%;
}

.rule-text {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 20px;
  line-height: 32px;

  strong {
    color: var(--color-text-main);
  }

  .rule-tip {
    font-size: 12px;
    color: var(--color-text-placeholder);
  }
}

.rule-placeholder {
  color: var(--color-text-placeholder);
}

// el-row 的 gutter 以内联负边距实现，弹窗内会撑出横向滚动条，这里强制抵消
:deep(.el-row) {
  margin-left: 0 !important;
  margin-right: 0 !important;
}
</style>
