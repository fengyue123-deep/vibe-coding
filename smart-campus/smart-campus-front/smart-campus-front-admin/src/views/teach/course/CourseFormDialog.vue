<script setup>
import { computed, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import ResourceSelectDialog from '@/components/ResourceSelectDialog.vue'
import { addCourse, updateCourse, getCourseDetail, loadCourseFormOptions } from '@/api/course'
import { getResourceCover } from '@/api/resource'
import { useUserStore } from '@/stores/user'
import { COURSE_TYPES, RECORD_STATUS_OPTIONS } from './courseMeta'

const props = defineProps({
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

const userStore = useUserStore()

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const isCreate = computed(() => props.mode === 'create')

const dialogTitle = computed(() => {
  if (props.mode === 'edit') return '编辑课程'
  if (props.mode === 'view') return '课程详情'
  return '新增课程'
})

// 新增时授课教师默认为当前登录账号；管理员账号可修改授课教师，教师账号不可变更
const isAdmin = computed(() => Number(userStore.userInfo.roleType) === 1)
const currentTeacherName = computed(
  () => userStore.userInfo.realName || userStore.userInfo.username || '当前用户'
)
const detailTeacherName = ref('')
const teacherDisplayName = computed(() =>
  isCreate.value ? currentTeacherName.value : detailTeacherName.value || '-'
)

const formRef = ref(null)
const saving = ref(false)
const loading = ref(false)

const classOptions = ref([])
const teacherOptions = ref([])

const form = reactive({
  courseName: '',
  courseType: 1,
  teacherId: null,
  classIds: [],
  credit: 2,
  totalHours: 32,
  coverResourceId: '',
  recordStatus: 0,
  status: 1,
  description: ''
})

const rules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  courseType: [{ required: true, message: '请选择课程类型', trigger: 'change' }],
  classIds: [{ required: true, message: '请至少选择一个班级', trigger: 'change' }]
}

// ---------- 课程封面 ----------
const coverPickerVisible = ref(false)
const coverPreviewUrl = ref('')
const coverName = ref('')

function revokeCoverPreview() {
  if (coverPreviewUrl.value) {
    URL.revokeObjectURL(coverPreviewUrl.value)
    coverPreviewUrl.value = ''
  }
}

async function loadCoverPreview(resourceId) {
  revokeCoverPreview()
  if (!resourceId) return
  try {
    const response = await getResourceCover(resourceId)
    const blob = response.data
    // 封面不存在时后端返回 JSON，忽略并用占位图展示
    if (!(blob instanceof Blob) || blob.type.includes('application/json')) return
    coverPreviewUrl.value = URL.createObjectURL(blob)
  } catch (e) {
    // 加载失败保留占位图
  }
}

function handleCoverConfirm(rows) {
  const row = rows[0]
  if (!row) return
  form.coverResourceId = row.resourceId
  coverName.value = row.resourceName
  loadCoverPreview(row.resourceId)
}

function handleCoverRemove() {
  form.coverResourceId = ''
  coverName.value = ''
  revokeCoverPreview()
}

onBeforeUnmount(revokeCoverPreview)

function resetForm() {
  Object.assign(form, {
    courseName: '',
    courseType: 1,
    teacherId: userStore.userInfo.userId ?? null,
    classIds: [],
    credit: 2,
    totalHours: 32,
    coverResourceId: '',
    recordStatus: 0,
    status: 1,
    description: ''
  })
  coverName.value = ''
  detailTeacherName.value = ''
  revokeCoverPreview()
}

async function loadOptions() {
  const options = await loadCourseFormOptions()
  classOptions.value = options.classes || []
  const teachers = options.teachers || []
  // 管理员以当前账号为默认教师，若其不在教师下拉中则补充当前账号选项
  const selfId = userStore.userInfo.userId
  if (isAdmin.value && selfId && !teachers.some((item) => item.userId === selfId)) {
    teachers.unshift({ userId: selfId, realName: currentTeacherName.value })
  }
  teacherOptions.value = teachers
}

async function loadDetail() {
  if (!props.row?.courseId) return
  loading.value = true
  try {
    const detail = await getCourseDetail(props.row.courseId)
    Object.assign(form, {
      courseName: detail.courseName || '',
      courseType: detail.courseType == null ? 1 : detail.courseType,
      teacherId: detail.teacherId == null ? null : Number(detail.teacherId),
      classIds: (detail.classIds || []).map((item) => Number(item)),
      credit: detail.credit == null ? 0 : Number(detail.credit),
      totalHours: detail.totalHours == null ? 0 : Number(detail.totalHours),
      coverResourceId: detail.coverResourceId || '',
      recordStatus: detail.recordStatus == null ? 0 : detail.recordStatus,
      status: detail.status == null ? 1 : detail.status,
      description: detail.description || ''
    })
    coverName.value = detail.coverResourceName || ''
    detailTeacherName.value = detail.teacherName || ''
    loadCoverPreview(form.coverResourceId)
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
      courseName: form.courseName.trim(),
      courseType: form.courseType,
      teacherId: form.teacherId ?? (userStore.userInfo.userId ?? null),
      classIds: form.classIds,
      credit: form.credit,
      totalHours: form.totalHours,
      coverResourceId: form.coverResourceId,
      recordStatus: form.recordStatus,
      status: form.status,
      description: form.description ? form.description.trim() : ''
    }
    if (isCreate.value) {
      await addCourse(payload)
      ElMessage.success('新增成功')
    } else {
      await updateCourse({ ...payload, courseId: props.row.courseId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" :title="dialogTitle" width="720px" :cancel-text="isView ? '关 闭' : '取 消'">
    <div v-loading="loading">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px" :disabled="isView">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="课程名称" prop="courseName">
              <el-input v-model="form.courseName" maxlength="200" placeholder="请输入课程名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程类型" prop="courseType">
              <el-radio-group v-model="form.courseType">
                <el-radio v-for="item in COURSE_TYPES" :key="item.value" :value="item.value">
                  {{ item.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="授课教师">
              <!-- 管理员可指定 / 修改授课教师；教师账号固定展示课程原授课教师 -->
              <el-select
                v-if="isAdmin"
                v-model="form.teacherId"
                filterable
                placeholder="请选择授课教师"
              >
                <el-option
                  v-for="item in teacherOptions"
                  :key="item.userId"
                  :label="item.realName"
                  :value="item.userId"
                />
              </el-select>
              <el-input v-else :model-value="teacherDisplayName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="所属班级" prop="classIds">
              <el-select
                v-model="form.classIds"
                multiple
                collapse-tags
                collapse-tags-tooltip
                filterable
                placeholder="请选择课程所属班级"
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
          <el-col :span="8">
            <el-form-item label="学分">
              <el-input-number v-model="form.credit" :min="0" :max="20" :step="0.5" :precision="1" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="总学时">
              <el-input-number v-model="form.totalHours" :min="0" :max="500" :step="1" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="录制状态">
              <el-radio-group v-model="form.recordStatus">
                <el-radio v-for="item in RECORD_STATUS_OPTIONS" :key="item.value" :value="item.value">
                  {{ item.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="课程封面">
              <div class="cover-field">
                <div v-if="form.coverResourceId" class="cover-preview">
                  <el-image
                    v-if="coverPreviewUrl"
                    :src="coverPreviewUrl"
                    :preview-src-list="[coverPreviewUrl]"
                    preview-teleported
                    fit="cover"
                    class="cover-image"
                  />
                  <div v-else class="cover-placeholder">
                    <el-icon><Picture /></el-icon>
                  </div>
                  <div v-if="!isView" class="cover-mask">
                    <el-button link type="primary" @click="coverPickerVisible = true">更换</el-button>
                    <el-button link type="danger" @click="handleCoverRemove">移除</el-button>
                  </div>
                </div>
                <template v-else>
                  <el-button v-if="!isView" @click="coverPickerVisible = true">
                    <el-icon><Picture /></el-icon>从资源中心选择封面
                  </el-button>
                  <span v-else class="cover-empty">未设置封面</span>
                </template>
                <span v-if="coverName" class="cover-name" :title="coverName">{{ coverName }}</span>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="课程简介">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                maxlength="1000"
                show-word-limit
                placeholder="请输入课程简介（选填）"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <template #footer>
      <el-button v-if="!isView" type="primary" :loading="saving" @click="handleSubmit">保 存</el-button>
    </template>
  </BaseDialog>

  <!-- 封面资源选择 -->
  <ResourceSelectDialog
    v-model="coverPickerVisible"
    title="选择课程封面"
    :resource-type="2"
    @confirm="handleCoverConfirm"
  />
</template>

<style scoped lang="scss">
:deep(.el-input-number) {
  width: 100%;
}

// el-row 的 gutter 以内联负边距实现，弹窗内会撑出横向滚动条，这里强制抵消
:deep(.el-row) {
  margin-left: 0 !important;
  margin-right: 0 !important;
}

.cover-field {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;

  .cover-preview {
    position: relative;
    width: 128px;
    height: 72px;
    border-radius: 6px;
    overflow: hidden;
    border: 1px solid var(--color-border);
    background: var(--color-bg);

    .cover-image {
      display: block;
      width: 100%;
      height: 100%;
    }

    .cover-placeholder {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 100%;
      height: 100%;
      font-size: 26px;
      color: var(--color-text-placeholder);
    }

    .cover-mask {
      position: absolute;
      inset: 0;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      background: rgba(0, 0, 0, 0.45);
      opacity: 0;
      transition: opacity 0.15s;

      :deep(.el-button) {
        color: #fff;
      }
    }

    &:hover .cover-mask {
      opacity: 1;
    }
  }

  .cover-name {
    max-width: 260px;
    font-size: 12px;
    color: var(--color-text-placeholder);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .cover-empty {
    font-size: 13px;
    color: var(--color-text-placeholder);
  }
}
</style>
