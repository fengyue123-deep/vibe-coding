<script setup>
import { computed, nextTick, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import Sortable from 'sortablejs'

import BaseDialog from '@/components/BaseDialog.vue'
import { addQuestion, getQuestionDetail, updateQuestion } from '@/api/question'
import { DIFFICULTIES, QUESTION_TYPES } from './questionMeta'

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
const isObjective = computed(() => form.questionType === 1 || form.questionType === 2)

const dialogTitle = computed(() => {
  if (props.mode === 'edit') return '编辑习题'
  if (props.mode === 'view') return '习题详情'
  return '新增习题'
})

// 选项上限（A-H）
const MAX_OPTIONS = 8
const LETTERS = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('')

const formRef = ref(null)
const saving = ref(false)
const loadingDetail = ref(false)

const form = reactive({
  questionType: 1,
  questionContent: '',
  answer: '',
  analysis: '',
  difficulty: 2,
  defaultScore: 5,
  knowledgePoint: '',
  status: 1
})

// 单选 / 多选选项；correct 仅多选题使用
const options = ref([])
// 单选题答案（选项标识）
const singleAnswer = ref('')
// 判断题答案
const judgeAnswer = ref('正确')

// 选项拖拽排序用稳定 key，避免按索引渲染时重排错位
let optionUid = 0
function createOption(optionContent = '', correct = false) {
  return { uid: ++optionUid, optionContent, correct }
}

function emptyOptions(count = 4) {
  return Array.from({ length: count }, () => createOption())
}

// ---------- 选项拖拽排序 ----------
const optionListRef = ref(null)
let optionSortable = null

function destroyOptionSortable() {
  optionSortable?.destroy()
  optionSortable = null
}

async function initOptionSortable() {
  destroyOptionSortable()
  if (isView.value) return
  await nextTick()
  const el = optionListRef.value
  if (!el) return
  optionSortable = Sortable.create(el, {
    draggable: '.option-row',
    handle: '.option-drag',
    animation: 150,
    ghostClass: 'option-drag-ghost',
    onEnd: handleOptionDragEnd
  })
}

function handleOptionDragEnd(evt) {
  const { oldIndex, newIndex } = evt
  if (oldIndex == null || newIndex == null || oldIndex === newIndex) return
  // 单选题答案存的是选项标识，重排前先记住正确项对象，重排后重新定位其标识
  const correctOption =
    form.questionType === 1 && singleAnswer.value
      ? options.value[LETTERS.indexOf(singleAnswer.value)]
      : null
  const list = [...options.value]
  const [moved] = list.splice(oldIndex, 1)
  list.splice(newIndex, 0, moved)
  options.value = list
  if (correctOption) {
    singleAnswer.value = LETTERS[list.indexOf(correctOption)] || ''
  }
}

const rules = {
  questionType: [{ required: true, message: '请选择题目类型', trigger: 'change' }],
  questionContent: [{ required: true, message: '请输入题干内容', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
  defaultScore: [{ required: true, message: '请输入默认分值', trigger: 'blur' }],
  answer: [{ validator: validateAnswer, trigger: 'blur' }]
}

function validateAnswer(rule, value, callback) {
  if (form.questionType === 4 && !String(value || '').trim()) {
    callback(new Error('请填写参考答案'))
    return
  }
  callback()
}

function resetForm() {
  Object.assign(form, {
    questionType: 1,
    questionContent: '',
    answer: '',
    analysis: '',
    difficulty: 2,
    defaultScore: 5,
    knowledgePoint: '',
    status: 1
  })
  options.value = emptyOptions(4)
  singleAnswer.value = ''
  judgeAnswer.value = '正确'
}

async function loadDetail() {
  if (!props.row?.questionId) return
  loadingDetail.value = true
  try {
    const detail = await getQuestionDetail(props.row.questionId)
    Object.assign(form, {
      questionType: detail.questionType,
      questionContent: detail.questionContent || '',
      answer: detail.answer || '',
      analysis: detail.analysis || '',
      difficulty: detail.difficulty == null ? 2 : detail.difficulty,
      defaultScore: detail.defaultScore == null ? 5 : Number(detail.defaultScore),
      knowledgePoint: detail.knowledgePoint || '',
      status: detail.status == null ? 1 : detail.status
    })
    const list = (detail.options || [])
      .slice()
      .sort((a, b) => (a.sortOrder == null ? 0 : a.sortOrder) - (b.sortOrder == null ? 0 : b.sortOrder))
    options.value = list.map((item) =>
      createOption(item.optionContent || '', item.isCorrect === 1)
    )
    if (isObjective.value && options.value.length < 2) {
      options.value = emptyOptions(4)
    }
    singleAnswer.value = list.find((item) => item.isCorrect === 1)?.optionLabel || ''
    judgeAnswer.value = detail.questionType === 3 && detail.answer === '错误' ? '错误' : '正确'
  } finally {
    loadingDetail.value = false
  }
}

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) {
      destroyOptionSortable()
      return
    }
    resetForm()
    await nextTick()
    formRef.value?.clearValidate()
    if (props.mode !== 'create') {
      await loadDetail()
    }
    await nextTick()
    formRef.value?.clearValidate()
    await initOptionSortable()
  }
)

onBeforeUnmount(destroyOptionSortable)

// 切换题型：重建客观题正确项状态，避免上一题型的答案残留
function handleTypeChange(type) {
  if (type === 1 || type === 2) {
    if (options.value.length < 2) {
      options.value = emptyOptions(4)
    }
    options.value.forEach((item) => {
      item.correct = false
    })
    singleAnswer.value = ''
    initOptionSortable()
  } else {
    destroyOptionSortable()
  }
  formRef.value?.clearValidate('answer')
}

function handleAddOption() {
  if (options.value.length >= MAX_OPTIONS) {
    ElMessage.warning(`最多添加 ${MAX_OPTIONS} 个选项`)
    return
  }
  options.value.push({ optionContent: '', correct: false })
}

function handleRemoveOption(index) {
  if (options.value.length <= 2) {
    ElMessage.warning('至少保留两个选项')
    return
  }
  const removedLabel = LETTERS[index]
  options.value.splice(index, 1)
  // 单选题答案存的是选项标识，删除选项后需要同步修正
  if (singleAnswer.value === removedLabel) {
    singleAnswer.value = ''
  } else if (singleAnswer.value) {
    const oldIndex = LETTERS.indexOf(singleAnswer.value)
    if (oldIndex > index) {
      singleAnswer.value = LETTERS[oldIndex - 1]
    }
  }
}

function buildPayload() {
  const payload = {
    questionType: form.questionType,
    questionContent: form.questionContent.trim(),
    analysis: form.analysis ? form.analysis.trim() : '',
    difficulty: form.difficulty,
    defaultScore: form.defaultScore,
    knowledgePoint: form.knowledgePoint ? form.knowledgePoint.trim() : '',
    status: form.status
  }
  if (isObjective.value) {
    payload.options = options.value.map((item, index) => ({
      optionContent: item.optionContent.trim(),
      isCorrect:
        form.questionType === 1
          ? singleAnswer.value === LETTERS[index]
            ? 1
            : 0
          : item.correct
            ? 1
            : 0
    }))
    payload.answer =
      form.questionType === 1
        ? singleAnswer.value
        : options.value
            .map((item, index) => (item.correct ? LETTERS[index] : null))
            .filter(Boolean)
            .join(',')
    return payload
  }
  if (form.questionType === 3) {
    payload.answer = judgeAnswer.value
    return payload
  }
  payload.answer = form.answer.trim()
  return payload
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  if (isObjective.value) {
    if (form.questionType === 1 && !singleAnswer.value) {
      ElMessage.warning('请选择正确选项')
      return
    }
    const emptyIndex = options.value.findIndex((item) => !item.optionContent.trim())
    if (emptyIndex > -1) {
      ElMessage.warning(`请填写选项 ${LETTERS[emptyIndex]} 的内容`)
      return
    }
    if (form.questionType === 2) {
      const correctCount = options.value.filter((item) => item.correct).length
      if (correctCount < 2) {
        ElMessage.warning('多选题至少需要两个正确选项')
        return
      }
    }
  }

  saving.value = true
  try {
    const payload = buildPayload()
    if (props.mode === 'create') {
      await addQuestion(payload)
      ElMessage.success('新增成功')
    } else {
      await updateQuestion({ ...payload, questionId: props.row.questionId })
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
    width="760px"
    :cancel-text="isView ? '关 闭' : '取 消'"
  >
    <div v-loading="loadingDetail" class="question-form-wrap">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="96px"
        :disabled="isView"
        class="question-form"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="题目类型" prop="questionType">
              <el-select v-model="form.questionType" placeholder="请选择题目类型" @change="handleTypeChange">
                <el-option
                  v-for="item in QUESTION_TYPES"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="难度" prop="difficulty">
              <el-radio-group v-model="form.difficulty">
                <el-radio v-for="item in DIFFICULTIES" :key="item.value" :value="item.value">
                  {{ item.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="题干内容" prop="questionContent">
              <el-input
                v-model="form.questionContent"
                type="textarea"
                :rows="3"
                maxlength="2000"
                show-word-limit
                placeholder="请输入题干内容"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 单选 / 多选：选项编辑 -->
        <el-form-item v-if="isObjective" label="题目选项" required>
          <div ref="optionListRef" class="option-list">
            <div v-for="(item, index) in options" :key="item.uid" class="option-row">
              <el-icon v-if="!isView" class="option-drag" title="拖动排序">
                <Rank />
              </el-icon>
              <span v-else class="option-drag-placeholder" />
              <span class="option-label">{{ LETTERS[index] }}</span>
              <el-input v-model="item.optionContent" maxlength="1000" placeholder="请输入选项内容" />
              <el-radio
                v-if="form.questionType === 1"
                v-model="singleAnswer"
                :value="LETTERS[index]"
                class="correct-flag"
              >
                正确
              </el-radio>
              <el-checkbox v-else v-model="item.correct" class="correct-flag">正确</el-checkbox>
              <el-button
                link
                type="danger"
                :disabled="isView || options.length <= 2"
                @click="handleRemoveOption(index)"
              >
                删除
              </el-button>
            </div>
            <el-button
              v-if="!isView"
              link
              type="primary"
              :disabled="options.length >= MAX_OPTIONS"
              @click="handleAddOption"
            >
              <el-icon><Plus /></el-icon>添加选项
            </el-button>
          </div>
        </el-form-item>

        <!-- 判断题：固定正确 / 错误 -->
        <el-form-item v-else-if="form.questionType === 3" label="正确答案" required>
          <el-radio-group v-model="judgeAnswer">
            <el-radio value="正确">正确</el-radio>
            <el-radio value="错误">错误</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 简答题：参考答案 -->
        <el-form-item v-else label="参考答案" prop="answer">
          <el-input
            v-model="form.answer"
            type="textarea"
            :rows="3"
            placeholder="请输入参考答案"
          />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="默认分值" prop="defaultScore">
              <el-input-number
                v-model="form.defaultScore"
                :min="0.5"
                :max="100"
                :step="0.5"
                :precision="2"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="知识点">
              <el-input
                v-model="form.knowledgePoint"
                maxlength="255"
                placeholder="多个知识点用英文逗号分隔"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="答案解析">
              <el-input
                v-model="form.analysis"
                type="textarea"
                :rows="3"
                placeholder="请输入答案解析（选填）"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <template #footer>
      <el-button v-if="!isView" type="primary" :loading="saving" @click="handleSubmit">
        保 存
      </el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.question-form-wrap {
  min-height: 200px;
}

.question-form {
  :deep(.el-select),
  :deep(.el-input-number) {
    width: 100%;
  }

  .option-list {
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .option-row {
    display: flex;
    align-items: center;
    gap: 10px;
    background: var(--color-white);
  }

  .option-drag {
    flex-shrink: 0;
    color: var(--color-text-placeholder);
    cursor: move;
    font-size: 16px;

    &:hover {
      color: var(--color-primary);
    }
  }

  .option-drag-placeholder {
    flex-shrink: 0;
    width: 16px;
  }

  .option-drag-ghost {
    opacity: 0.5;
    background: var(--color-primary-bg);
  }

  .option-label {
    flex-shrink: 0;
    width: 22px;
    font-weight: 600;
    color: var(--color-text-regular);
    text-align: center;
  }

  .correct-flag {
    flex-shrink: 0;
    margin-right: 0;
  }
}
</style>
