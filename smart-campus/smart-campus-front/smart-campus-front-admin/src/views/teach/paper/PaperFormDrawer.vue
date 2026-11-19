<script setup>
import { computed, nextTick, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import Sortable from 'sortablejs'

import BaseDrawer from '@/components/BaseDrawer.vue'
import PaperQuestionPicker from './PaperQuestionPicker.vue'
import { addPaper, updatePaper, getPaperDetail } from '@/api/paper'
import { loadQuestionDetailList } from '@/api/question'
import { QUESTION_TYPES, questionTypeLabel, questionTypeTag } from '../exercise/questionMeta'
import { PAPER_TYPES, groupIndexLabel, formatScore } from './paperMeta'
import { exportPaperPdf } from './paperExport'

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
  if (props.mode === 'edit') return '编辑试卷'
  if (props.mode === 'view') return '试卷详情'
  return '新增试卷'
})

const formRef = ref(null)
const saving = ref(false)
const loading = ref(false)

const form = reactive({
  paperName: '',
  paperType: 1,
  description: '',
  duration: 0,
  passScore: 0,
  status: 1
})

const rules = {
  paperName: [{ required: true, message: '请输入试卷名称', trigger: 'blur' }],
  paperType: [{ required: true, message: '请选择试卷类型', trigger: 'change' }]
}

// ---------- 分组 / 题目编排 ----------
let uid = 0

function createGroup(groupName = '') {
  return { key: ++uid, groupName, questions: [] }
}

function createQuestionItem(question, score) {
  const defaultScore = Number(question.defaultScore == null ? 5 : question.defaultScore)
  return {
    key: ++uid,
    questionId: question.questionId,
    questionType: question.questionType,
    questionContent: question.questionContent,
    difficulty: question.difficulty,
    defaultScore,
    answer: question.answer,
    analysis: question.analysis,
    knowledgePoint: question.knowledgePoint,
    options: Array.isArray(question.options) ? question.options : [],
    score: score == null ? defaultScore : Number(score)
  }
}

const groups = ref([])

const totalScore = computed(() =>
  Math.round(
    groups.value.reduce(
      (sum, group) => sum + group.questions.reduce((s, item) => s + Number(item.score || 0), 0),
      0
    ) * 100
  ) / 100
)

const totalCount = computed(() =>
  groups.value.reduce((sum, group) => sum + group.questions.length, 0)
)

const allQuestionIds = computed(() =>
  groups.value.flatMap((group) => group.questions.map((item) => item.questionId))
)

const previewMeta = computed(() => {
  const parts = [`总分 ${formatScore(totalScore.value)} 分`, `题量 ${totalCount.value} 题`]
  if (form.paperType === 2) {
    parts.push(form.duration > 0 ? `考试时长 ${form.duration} 分钟` : '不限时')
    if (Number(form.passScore) > 0) {
      parts.push(`及格分 ${formatScore(form.passScore)} 分`)
    }
  }
  return parts.join(' · ')
})

function groupScore(group) {
  return Math.round(group.questions.reduce((sum, item) => sum + Number(item.score || 0), 0) * 100) / 100
}

function resetForm() {
  Object.assign(form, {
    paperName: '',
    paperType: 1,
    description: '',
    duration: 0,
    passScore: 0,
    status: 1
  })
  groups.value = [createGroup('未命名分组')]
}

async function loadDetail() {
  if (!props.row?.paperId) return
  loading.value = true
  try {
    const detail = await getPaperDetail(props.row.paperId)
    Object.assign(form, {
      paperName: detail.paperName || '',
      paperType: detail.paperType == null ? 1 : detail.paperType,
      description: detail.description || '',
      duration: detail.duration == null ? 0 : Number(detail.duration),
      passScore: detail.passScore == null ? 0 : Number(detail.passScore),
      status: detail.status == null ? 1 : detail.status
    })
    const list = (detail.groups || []).map((group) => ({
      key: ++uid,
      groupName: group.groupName || '未命名分组',
      questions: (group.questions || []).map((item) => createQuestionItem(item, item.score))
    }))
    groups.value = list.length ? list : [createGroup('未命名分组')]
  } finally {
    loading.value = false
  }
}

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) {
      destroySortables()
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
    await initSortables()
  }
)

onBeforeUnmount(destroySortables)

// ---------- 拖拽排序 ----------
const groupListRef = ref(null)
let sortables = []

function destroySortables() {
  sortables.forEach((item) => item.destroy())
  sortables = []
}

async function initSortables() {
  destroySortables()
  if (isView.value) return
  await nextTick()
  const groupEl = groupListRef.value
  if (!groupEl) return

  sortables.push(
    Sortable.create(groupEl, {
      draggable: '.group-card',
      handle: '.group-drag',
      animation: 150,
      ghostClass: 'drag-ghost',
      onEnd: handleGroupDragEnd
    })
  )

  groupEl.querySelectorAll('.question-list').forEach((el) => {
    sortables.push(
      Sortable.create(el, {
        draggable: '.compose-question',
        handle: '.question-drag',
        animation: 150,
        ghostClass: 'drag-ghost',
        onEnd: handleQuestionDragEnd
      })
    )
  })
}

function handleGroupDragEnd(evt) {
  const { oldIndex, newIndex } = evt
  if (oldIndex == null || newIndex == null || oldIndex === newIndex) return
  const list = [...groups.value]
  const [moved] = list.splice(oldIndex, 1)
  list.splice(newIndex, 0, moved)
  groups.value = list
}

function handleQuestionDragEnd(evt) {
  const groupKey = Number(evt.from.dataset.groupKey)
  const group = groups.value.find((item) => item.key === groupKey)
  if (!group) return
  const { oldIndex, newIndex } = evt
  if (oldIndex == null || newIndex == null || oldIndex === newIndex) return
  const list = [...group.questions]
  const [moved] = list.splice(oldIndex, 1)
  list.splice(newIndex, 0, moved)
  group.questions = list
}

// ---------- 分组操作 ----------
async function handleAddGroup() {
  groups.value.push(createGroup('未命名分组'))
  await nextTick()
  initSortables()
}

async function handleRemoveGroup(index) {
  if (groups.value.length <= 1) {
    ElMessage.warning('至少保留一个题目分组')
    return
  }
  groups.value.splice(index, 1)
  await nextTick()
  initSortables()
}

function handleRemoveQuestion(group, index) {
  group.questions.splice(index, 1)
}

// ---------- 选题弹窗 ----------
const pickerVisible = ref(false)
const activeGroupKey = ref(null)

function openPicker(group) {
  if (isView.value) return
  activeGroupKey.value = group.key
  pickerVisible.value = true
}

async function handlePickerConfirm(rows) {
  const group = groups.value.find((item) => item.key === activeGroupKey.value)
  if (!group) return
  const existIds = new Set(allQuestionIds.value)
  const ids = rows.map((item) => item.questionId).filter((id) => !existIds.has(id))
  if (!ids.length) {
    ElMessage.warning('所选题目已存在于试卷中')
    return
  }
  let details = []
  try {
    details = await loadQuestionDetailList(ids)
  } catch (e) {
    return
  }
  details.forEach((question) => {
    group.questions.push(createQuestionItem(question))
  })
  ElMessage.success(`已添加 ${details.length} 道题目`)
}

// ---------- 提交 ----------
function validateGroups() {
  if (!groups.value.length) {
    ElMessage.warning('请至少添加一个题目分组')
    return false
  }
  const names = []
  for (const group of groups.value) {
    const name = String(group.groupName || '').trim()
    if (!name) {
      ElMessage.warning('请填写分组名称')
      return false
    }
    if (!group.questions.length) {
      ElMessage.warning(`分组“${name}”至少需要一道题目`)
      return false
    }
    if (group.questions.some((item) => !item.score || Number(item.score) <= 0)) {
      ElMessage.warning(`分组“${name}”中存在分值不合法的题目`)
      return false
    }
    names.push(name)
  }
  if (new Set(names).size !== names.length) {
    ElMessage.warning('分组名称不能重复')
    return false
  }
  return true
}

function buildPayload() {
  return {
    paperName: form.paperName.trim(),
    paperType: form.paperType,
    description: form.description ? form.description.trim() : '',
    duration: form.paperType === 2 ? form.duration || 0 : 0,
    passScore: form.paperType === 2 ? form.passScore || 0 : 0,
    status: form.status,
    groups: groups.value.map((group) => ({
      groupName: group.groupName.trim(),
      questions: group.questions.map((item) => ({
        questionId: item.questionId,
        score: item.score
      }))
    }))
  }
}

// ---------- 导出 PDF（打印面板另存为 PDF） ----------
function handleExportPdf() {
  const ok = exportPaperPdf({
    paperName: form.paperName,
    previewMeta: previewMeta.value,
    description: form.description,
    groups: groups.value.map((group) => ({
      groupName: group.groupName,
      questions: group.questions.map((item) => ({
        questionType: item.questionType,
        questionContent: item.questionContent,
        score: item.score,
        options: item.options
      }))
    }))
  })
  if (!ok) {
    ElMessage.warning('浏览器拦截了新窗口，请允许弹出窗口后重试')
  }
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  if (!validateGroups()) return

  saving.value = true
  try {
    const payload = buildPayload()
    if (isCreate.value) {
      await addPaper(payload)
      ElMessage.success('新增成功')
    } else {
      await updatePaper({ ...payload, paperId: props.row.paperId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <BaseDrawer
    v-model="drawerVisible"
    :title="drawerTitle"
    size="92%"
    content-padding="0"
    :cancel-text="isView ? '关 闭' : '取 消'"
  >
    <div v-loading="loading" class="paper-drawer">
      <!-- 左侧：试卷编排 -->
      <div class="compose-panel">
        <div class="compose-section">
          <div class="section-title">试卷信息</div>
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="88px"
            :disabled="isView"
            class="paper-form"
          >
            <el-row :gutter="16">
              <el-col :span="14">
                <el-form-item label="试卷名称" prop="paperName">
                  <el-input v-model="form.paperName" maxlength="200" placeholder="请输入试卷名称" />
                </el-form-item>
              </el-col>
              <el-col :span="10">
                <el-form-item label="试卷类型" prop="paperType">
                  <el-radio-group v-model="form.paperType">
                    <el-radio v-for="item in PAPER_TYPES" :key="item.value" :value="item.value">
                      {{ item.label }}
                    </el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col v-if="form.paperType === 2" :span="8">
                <el-form-item label="考试时长">
                  <el-input-number
                    v-model="form.duration"
                    :min="0"
                    :max="600"
                    :step="5"
                    controls-position="right"
                  />
                </el-form-item>
              </el-col>
              <el-col v-if="form.paperType === 2" :span="8">
                <el-form-item label="及格分">
                  <el-input-number
                    v-model="form.passScore"
                    :min="0"
                    :max="9999"
                    :step="1"
                    :precision="1"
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
                <el-form-item label="试卷说明">
                  <el-input
                    v-model="form.description"
                    type="textarea"
                    :rows="2"
                    maxlength="1000"
                    show-word-limit
                    placeholder="请输入试卷说明 / 做题要求（选填）"
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>

        <div class="compose-section">
          <div class="section-header">
            <div class="section-title">
              题目编排
              <span class="section-summary">共 {{ totalCount }} 题 · {{ formatScore(totalScore) }} 分</span>
            </div>
            <el-button v-if="!isView" type="primary" link @click="handleAddGroup">
              <el-icon><Plus /></el-icon>添加分组
            </el-button>
          </div>

          <div ref="groupListRef" class="group-list">
            <div v-for="(group, groupIndex) in groups" :key="group.key" class="group-card">
              <div class="group-header">
                <el-icon v-if="!isView" class="group-drag drag-handle" title="拖动调整分组顺序">
                  <Rank />
                </el-icon>
                <el-input
                  v-model="group.groupName"
                  class="group-name-input"
                  maxlength="100"
                  placeholder="请输入分组名称，如：选择题"
                  :disabled="isView"
                />
                <span class="group-meta">
                  {{ group.questions.length }} 题 · {{ formatScore(groupScore(group)) }} 分
                </span>
                <el-button
                  v-if="!isView"
                  link
                  type="danger"
                  :disabled="groups.length <= 1"
                  @click="handleRemoveGroup(groupIndex)"
                >
                  删除分组
                </el-button>
              </div>

              <div class="question-list" :data-group-key="group.key">
                <div v-for="(item, index) in group.questions" :key="item.key" class="compose-question">
                  <el-icon v-if="!isView" class="question-drag drag-handle" title="拖动调整题目顺序">
                    <Rank />
                  </el-icon>
                  <el-tag :type="questionTypeTag(item.questionType)" size="small" effect="light">
                    {{ questionTypeLabel(item.questionType) }}
                  </el-tag>
                  <span class="question-text">{{ item.questionContent }}</span>
                  <el-input-number
                    v-model="item.score"
                    class="question-score"
                    :min="0.5"
                    :max="999.99"
                    :step="0.5"
                    :precision="1"
                    :disabled="isView"
                    controls-position="right"
                  />
                  <el-button
                    v-if="!isView"
                    link
                    type="danger"
                    @click="handleRemoveQuestion(group, index)"
                  >
                    移除
                  </el-button>
                </div>
                <div v-if="!group.questions.length" class="empty-questions">
                  暂无题目，点击下方按钮从题库添加
                </div>
              </div>

              <div v-if="!isView" class="group-footer">
                <el-button type="primary" plain size="small" @click="openPicker(group)">
                  <el-icon><Plus /></el-icon>添加题目
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：试卷预览 -->
      <div class="preview-panel">
        <div class="preview-paper">
          <h2 class="paper-title">{{ form.paperName || '未命名试卷' }}</h2>
          <div class="paper-meta">{{ previewMeta }}</div>
          <div v-if="form.description" class="paper-desc">{{ form.description }}</div>

          <div v-if="!totalCount" class="preview-empty">试卷暂无题目，请在左侧添加分组与题目</div>

          <template v-else>
            <div v-for="(group, groupIndex) in groups" :key="group.key" class="preview-group">
              <div class="preview-group-title">
                <span>
                  {{ groupIndexLabel(groupIndex) }}、{{ group.groupName || '未命名分组' }}
                  <template v-if="group.questions.length">
                    （共 {{ group.questions.length }} 题，共 {{ formatScore(groupScore(group)) }} 分）
                  </template>
                </span>
              </div>

              <div
                v-for="(item, index) in group.questions"
                :key="item.key"
                class="preview-question"
              >
                <div class="preview-question-title">
                  <span>{{ index + 1 }}.</span>
                  <span class="preview-content">{{ item.questionContent }}</span>
                  <span class="preview-score">（{{ formatScore(item.score) }} 分）</span>
                </div>

                <div v-if="item.questionType === 1 || item.questionType === 2" class="preview-options">
                  <span v-for="option in item.options" :key="option.optionId" class="preview-option">
                    {{ option.optionLabel }}. {{ option.optionContent }}
                  </span>
                </div>
                <div v-else-if="item.questionType === 3" class="preview-judge">
                  （<span class="judge-blank"></span>）
                </div>
                <div v-else class="preview-answer">
                  <span class="answer-label">答：</span>
                  <span class="answer-line"></span>
                  <span class="answer-line"></span>
                </div>
              </div>
            </div>
          </template>
        </div>
      </div>
    </div>

    <template #footer>
      <el-button v-if="!isView" type="primary" :loading="saving" @click="handleSubmit">
        保 存
      </el-button>
      <el-button v-else type="primary" :disabled="loading" @click="handleExportPdf">
        <el-icon><Download /></el-icon>导出 PDF
      </el-button>
    </template>

    <PaperQuestionPicker
      v-model="pickerVisible"
      :exclude-ids="allQuestionIds"
      @confirm="handlePickerConfirm"
    />
  </BaseDrawer>
</template>

<style scoped lang="scss">
.paper-drawer {
  display: flex;
  height: 100%;
  min-height: 0;
}

.compose-panel {
  width: 58%;
  min-width: 0;
  height: 100%;
  overflow-y: auto;
  padding: 16px 20px 24px;
  border-right: 1px solid var(--color-border);
}

.compose-section + .compose-section {
  margin-top: 20px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-main);
  margin-bottom: 12px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .section-title {
    margin-bottom: 0;
  }

  .section-summary {
    font-size: 12px;
    font-weight: 400;
    color: var(--color-text-regular);
    margin-left: 8px;
  }
}

.paper-form {
  :deep(.el-input-number) {
    width: 100%;
  }
}

.group-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 12px;
}

.group-card {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-base);
  overflow: hidden;
  background: var(--color-white);
}

.group-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: var(--color-primary-bg);
}

.group-name-input {
  width: 220px;
}

.group-meta {
  margin-left: auto;
  font-size: 12px;
  color: var(--color-text-regular);
  white-space: nowrap;
}

.question-list {
  display: flex;
  flex-direction: column;
}

.compose-question {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-top: 1px dashed var(--color-border);
  background: var(--color-white);
}

.question-text {
  flex: 1;
  min-width: 0;
  font-size: 13px;
  color: var(--color-text-main);
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.question-score {
  width: 120px;
  flex-shrink: 0;
}

.empty-questions {
  padding: 14px 12px;
  font-size: 13px;
  color: var(--color-text-placeholder);
  text-align: center;
}

.group-footer {
  padding: 8px 12px 12px;
  border-top: 1px dashed var(--color-border);
}

.drag-handle {
  flex-shrink: 0;
  font-size: 16px;
  color: var(--color-text-placeholder);
  cursor: move;

  &:hover {
    color: var(--color-primary);
  }
}

.drag-ghost {
  opacity: 0.5;
  background: var(--color-primary-bg);
}

.preview-panel {
  flex: 1;
  min-width: 0;
  height: 100%;
  overflow-y: auto;
  padding: 20px;
  background: var(--color-bg);
}

.preview-paper {
  max-width: 760px;
  min-height: 100%;
  margin: 0 auto;
  padding: 36px 44px 56px;
  background: var(--color-white);
  border-radius: 4px;
  box-shadow: var(--shadow-base);
}

.paper-title {
  margin: 0 0 10px;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 1px;
  text-align: center;
  color: var(--color-text-main);
}

.paper-meta {
  text-align: center;
  font-size: 13px;
  color: var(--color-text-regular);
}

.paper-desc {
  margin-top: 16px;
  padding: 10px 14px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--color-text-regular);
  background: var(--color-bg);
  border: 1px dashed var(--color-border);
  border-radius: 4px;
  white-space: pre-wrap;
}

.preview-empty {
  padding: 80px 0;
  text-align: center;
  color: var(--color-text-placeholder);
  font-size: 14px;
}

.preview-group {
  margin-top: 26px;
}

.preview-group-title {
  padding-bottom: 6px;
  margin-bottom: 14px;
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-main);
  border-bottom: 1px solid var(--color-border);
}

.preview-question {
  margin-bottom: 18px;
  font-size: 14px;
  line-height: 1.9;
  color: var(--color-text-main);
}

.preview-question-title {
  display: flex;
  align-items: flex-start;
  gap: 6px;

  .preview-content {
    flex: 1;
    white-space: pre-wrap;
    word-break: break-word;
  }

  .preview-score {
    flex-shrink: 0;
    font-size: 12px;
    color: var(--color-text-regular);
  }
}

.preview-options {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 20px;
  padding-left: 24px;
  margin-top: 2px;
}

.preview-option {
  width: calc(50% - 10px);
  font-size: 14px;
  line-height: 1.8;
  color: var(--color-text-main);
  word-break: break-word;
}

.preview-judge {
  padding-left: 24px;
  color: var(--color-text-regular);
}

.judge-blank {
  display: inline-block;
  width: 56px;
  border-bottom: 1px solid var(--color-text-regular);
}

.preview-answer {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-left: 24px;
  margin-top: 6px;

  .answer-label {
    font-size: 14px;
    color: var(--color-text-regular);
  }

  .answer-line {
    display: block;
    height: 1px;
    background: var(--color-border);
  }
}
</style>
