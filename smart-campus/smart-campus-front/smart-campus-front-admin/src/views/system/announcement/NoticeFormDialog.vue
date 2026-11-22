<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import {
  addNotice,
  updateNotice,
  getNoticeDetail,
  loadNoticeFormOptions
} from '@/api/notice'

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

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const isCreate = computed(() => props.mode === 'create')

const dialogTitle = computed(() => {
  if (props.mode === 'edit') return '编辑公告'
  if (props.mode === 'view') return '公告详情'
  return '新增公告'
})

const formRef = ref(null)
const saving = ref(false)
const loading = ref(false)

const classOptions = ref([])
const majorOptions = ref([])

const form = reactive({
  noticeTitle: '',
  publishScope: 1,
  targetIds: [],
  noticeContent: '',
  status: 0
})

// 发布人 / 发布时间（查看、编辑时展示）
const publisherName = ref('')
const publishTime = ref('')

const scopeLabels = {
  1: '全部用户',
  2: '学生',
  3: '指定班级',
  4: '指定专业'
}

function validateTargetIds(rule, value, callback) {
  if (form.publishScope === 3 && (!value || !value.length)) {
    callback(new Error('请选择指定班级'))
    return
  }
  if (form.publishScope === 4 && (!value || !value.length)) {
    callback(new Error('请选择指定专业'))
    return
  }
  callback()
}

const rules = {
  noticeTitle: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  publishScope: [{ required: true, message: '请选择发布范围', trigger: 'change' }],
  targetIds: [{ validator: validateTargetIds, trigger: 'change' }],
  noticeContent: [{ required: true, message: '请输入公告正文', trigger: 'blur' }]
}

function resetForm() {
  Object.assign(form, {
    noticeTitle: '',
    publishScope: 1,
    targetIds: [],
    noticeContent: '',
    status: 0
  })
  publisherName.value = ''
  publishTime.value = ''
}

// 切换发布范围时清空已选目标（班级与专业的 ID 不可混用）
function handleScopeChange() {
  form.targetIds = []
  formRef.value?.clearValidate('targetIds')
}

async function loadOptions() {
  const options = await loadNoticeFormOptions()
  classOptions.value = options.classes || []
  majorOptions.value = options.majors || []
}

async function loadDetail() {
  if (!props.row?.noticeId) return
  loading.value = true
  try {
    const detail = await getNoticeDetail(props.row.noticeId)
    const targetIds = (detail.targetIds || []).map((item) => Number(item))

    // 已停用的班级 / 专业可能不在下拉中，补入当前值以保证回显
    if (detail.publishScope === 3) {
      targetIds.forEach((classId, index) => {
        if (!classOptions.value.some((item) => item.id === classId)) {
          const name = (detail.targetNames || [])[index] || `班级 ${classId}`
          classOptions.value.push({ id: classId, name })
        }
      })
    }
    if (detail.publishScope === 4) {
      targetIds.forEach((majorId, index) => {
        if (!majorOptions.value.some((item) => item.majorId === majorId)) {
          const name = (detail.targetNames || [])[index] || `专业 ${majorId}`
          majorOptions.value.push({ majorId, majorName: name })
        }
      })
    }

    Object.assign(form, {
      noticeTitle: detail.noticeTitle || '',
      publishScope: detail.publishScope == null ? 1 : detail.publishScope,
      targetIds: detail.publishScope === 3 || detail.publishScope === 4 ? targetIds : [],
      noticeContent: detail.noticeContent || '',
      status: detail.status == null ? 0 : detail.status
    })
    publisherName.value = detail.publisherName || '-'
    publishTime.value = detail.publishTime || '-'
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
    const isTargetScope = form.publishScope === 3 || form.publishScope === 4
    const payload = {
      noticeTitle: form.noticeTitle.trim(),
      noticeContent: form.noticeContent.trim(),
      publishScope: form.publishScope,
      targetIds: isTargetScope ? form.targetIds : [],
      status: form.status
    }
    if (isCreate.value) {
      await addNotice(payload)
      ElMessage.success('新增成功')
    } else {
      await updateNotice({ ...payload, noticeId: props.row.noticeId })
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
            <el-form-item label="公告标题" prop="noticeTitle">
              <el-input v-model="form.noticeTitle" maxlength="200" placeholder="请输入公告标题" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="发布范围" prop="publishScope">
              <el-radio-group v-model="form.publishScope" @change="handleScopeChange">
                <el-radio v-for="(label, value) in scopeLabels" :key="value" :value="Number(value)">
                  {{ label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col v-if="form.publishScope === 3" :span="24">
            <el-form-item label="指定班级" prop="targetIds">
              <el-select
                v-model="form.targetIds"
                multiple
                collapse-tags
                collapse-tags-tooltip
                filterable
                placeholder="请选择接收公告的班级"
              >
                <el-option
                  v-for="item in classOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col v-if="form.publishScope === 4" :span="24">
            <el-form-item label="指定专业" prop="targetIds">
              <el-select
                v-model="form.targetIds"
                multiple
                collapse-tags
                collapse-tags-tooltip
                filterable
                placeholder="请选择接收公告的专业"
              >
                <el-option
                  v-for="item in majorOptions"
                  :key="item.majorId"
                  :label="item.majorName"
                  :value="item.majorId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="公告正文" prop="noticeContent">
              <el-input
                v-model="form.noticeContent"
                type="textarea"
                :rows="8"
                maxlength="20000"
                show-word-limit
                placeholder="请输入公告正文"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">已发布</el-radio>
                <el-radio :value="0">未发布</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col v-if="!isCreate" :span="12">
            <el-form-item label="发布人">
              <el-input :model-value="publisherName" disabled placeholder="-" />
            </el-form-item>
          </el-col>
          <el-col v-if="!isCreate" :span="12">
            <el-form-item label="发布时间">
              <el-input :model-value="publishTime" disabled placeholder="-" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <template v-if="!isView" #footer>
      <el-button type="primary" :loading="saving" @click="handleSubmit">保 存</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
:deep(.el-select) {
  width: 100%;
}

// el-row 的 gutter 以内联负边距实现，弹窗内会撑出横向滚动条，这里强制抵消
:deep(.el-row) {
  margin-left: 0 !important;
  margin-right: 0 !important;
}
</style>
