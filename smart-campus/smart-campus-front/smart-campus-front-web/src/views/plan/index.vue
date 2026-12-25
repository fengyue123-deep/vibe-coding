<script setup>
import { computed, onMounted, reactive, ref } from 'vue'

import { loadStudyPlanList, updatePlanCompleted } from '@/api/plan'
import { formatDateLabel, formatTodayTitle, toDateString } from '@/utils/planDate'
import AddPlanDialog from './AddPlanDialog.vue'

const loading = ref(false)
const plans = ref([])
const activeFilter = ref('all')
const addDialogVisible = ref(false)
const today = toDateString()
// 正在提交完成状态的计划ID，避免重复点击
const updatingIds = reactive(new Set())

const filters = [
  { name: 'all', label: '全部计划' },
  { name: 'pending', label: '未完成' },
  { name: 'done', label: '已完成' }
]

// 优先级：1高 2普通 3低（与后端字段保持一致）
const priorityMeta = {
  1: { text: '高优先级', type: 'danger' },
  2: { text: '普通', type: 'primary' },
  3: { text: '低优先级', type: 'info' }
}

function isDone(plan) {
  return plan.completed === 1
}

function planTitle(plan) {
  return plan.chapterName || '课程整体学习'
}

async function fetchPlans() {
  loading.value = true
  try {
    const data = await loadStudyPlanList()
    plans.value = Array.isArray(data) ? data : []
  } catch (e) {
    plans.value = []
  } finally {
    loading.value = false
  }
}

onMounted(fetchPlans)

// 今日学习计划（按开始时间排序）
const todayPlans = computed(() =>
  plans.value
    .filter((plan) => plan.planDate === today)
    .sort((a, b) => a.startTime.localeCompare(b.startTime))
)
const todayDoneCount = computed(() => todayPlans.value.filter(isDone).length)
const todayRate = computed(() =>
  todayPlans.value.length ? Math.round((todayDoneCount.value / todayPlans.value.length) * 100) : 0
)

const totalCount = computed(() => plans.value.length)
const doneCount = computed(() => plans.value.filter(isDone).length)
const pendingCount = computed(() => totalCount.value - doneCount.value)
const completionRate = computed(() =>
  totalCount.value ? Math.round((doneCount.value / totalCount.value) * 100) : 0
)

const filterCounts = computed(() => ({
  all: totalCount.value,
  pending: pendingCount.value,
  done: doneCount.value
}))

// 按日期分组为时间轴节点
const filteredGroups = computed(() => {
  const dateMap = new Map()
  plans.value.forEach((plan) => {
    if (activeFilter.value === 'pending' && isDone(plan)) {
      return
    }
    if (activeFilter.value === 'done' && !isDone(plan)) {
      return
    }
    if (!dateMap.has(plan.planDate)) {
      dateMap.set(plan.planDate, [])
    }
    dateMap.get(plan.planDate).push(plan)
  })
  return [...dateMap.entries()]
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([date, items]) => {
      const sortedItems = [...items].sort((a, b) => a.startTime.localeCompare(b.startTime))
      const groupDone = sortedItems.filter(isDone).length
      return {
        date,
        dateText: formatDateLabel(date, today),
        isToday: date === today,
        items: sortedItems,
        doneCount: groupDone,
        rate: Math.round((groupDone / sortedItems.length) * 100),
        allDone: groupDone === sortedItems.length
      }
    })
})

async function handleToggleCompleted(plan, done) {
  if (updatingIds.has(plan.planId)) {
    return
  }
  const previous = plan.completed
  const target = done ? 1 : 0
  plan.completed = target
  updatingIds.add(plan.planId)
  try {
    await updatePlanCompleted({ planId: plan.planId, completed: target })
  } catch (e) {
    plan.completed = previous
  } finally {
    updatingIds.delete(plan.planId)
  }
}

function handleCreated(plan) {
  plans.value.push(plan)
  // 当前筛选为“已完成”时切回全部，保证新增计划可见
  if (activeFilter.value === 'done') {
    activeFilter.value = 'all'
  }
}
</script>

<template>
  <div v-loading="loading" class="plan-page">
    <section class="plan-hero">
      <div class="hero-main">
        <div class="hero-info">
          <h1>学习计划</h1>
          <p>按章节规划学习进度，让每一天都有明确的收获</p>
          <el-button type="primary" size="large" round class="hero-add" @click="addDialogVisible = true">
            <el-icon><Plus /></el-icon>
            <span>新增学习计划</span>
          </el-button>
        </div>
        <div class="hero-progress">
          <el-progress
            type="dashboard"
            :percentage="completionRate"
            :width="118"
            :stroke-width="10"
            color="#2f6bff"
          >
            <template #default="{ percentage }">
              <span class="progress-value">{{ percentage }}%</span>
              <span class="progress-caption">计划完成率</span>
            </template>
          </el-progress>
        </div>
      </div>
      <div class="hero-stats">
        <div class="hero-stat">
          <span class="stat-num">{{ totalCount }}</span>
          <span class="stat-text">计划总数</span>
        </div>
        <div class="hero-stat">
          <span class="stat-num done">{{ doneCount }}</span>
          <span class="stat-text">已完成</span>
        </div>
        <div class="hero-stat">
          <span class="stat-num pending">{{ pendingCount }}</span>
          <span class="stat-text">待完成</span>
        </div>
      </div>
    </section>

    <section class="today-panel">
      <div class="today-head">
        <div class="today-title">
          <h2><i class="iconfont icon-calendar"></i> 今日学习计划</h2>
          <p>{{ formatTodayTitle(today) }} · 共 {{ todayPlans.length }} 项，已完成 {{ todayDoneCount }} 项</p>
        </div>
        <div class="today-progress">
          <div class="today-progress-text">
            <span>今日完成度</span>
            <strong>{{ todayDoneCount }}/{{ todayPlans.length }}</strong>
          </div>
          <el-progress :percentage="todayRate" :stroke-width="10" :show-text="false" color="#12b886" />
        </div>
      </div>

      <div v-if="todayPlans.length" class="today-list">
        <div
          v-for="plan in todayPlans"
          :key="plan.planId"
          class="today-item"
          :class="{ 'is-done': isDone(plan) }"
        >
          <el-checkbox
            :model-value="isDone(plan)"
            :disabled="updatingIds.has(plan.planId)"
            @change="(value) => handleToggleCompleted(plan, value)"
          />
          <div class="today-item-main">
            <p class="plan-name">{{ planTitle(plan) }}</p>
            <p class="plan-meta">
              <span><i class="iconfont icon-courses"></i>{{ plan.courseName }}</span>
              <span><i class="iconfont icon-time"></i>{{ plan.startTime }} - {{ plan.endTime }}</span>
            </p>
            <p v-if="plan.remark" class="plan-remark">
              <i class="iconfont icon-edit"></i>{{ plan.remark }}
            </p>
          </div>
          <el-tag :type="priorityMeta[plan.priority].type" effect="plain" round size="small">
            {{ priorityMeta[plan.priority].text }}
          </el-tag>
        </div>
      </div>
      <el-empty v-else description="今天还没有安排学习计划" :image-size="72">
        <el-button type="primary" plain round @click="addDialogVisible = true">添加今日计划</el-button>
      </el-empty>
    </section>

    <section class="timeline-panel">
      <div class="timeline-head">
        <h2>计划时间轴</h2>
        <div class="filters">
          <button
            v-for="filter in filters"
            :key="filter.name"
            type="button"
            class="filter"
            :class="{ 'is-active': activeFilter === filter.name }"
            @click="activeFilter = filter.name"
          >
            {{ filter.label }}
            <span class="filter-count">{{ filterCounts[filter.name] }}</span>
          </button>
        </div>
      </div>

      <el-timeline v-if="filteredGroups.length" class="plan-timeline">
        <el-timeline-item
          v-for="group in filteredGroups"
          :key="group.date"
          :timestamp="group.dateText"
          placement="top"
          size="large"
          :type="group.isToday ? 'primary' : group.allDone ? 'success' : undefined"
          :hollow="!group.isToday"
        >
          <div class="timeline-card" :class="{ 'is-today': group.isToday }">
            <div class="timeline-card-head">
              <span class="group-summary">共 {{ group.items.length }} 项计划</span>
              <div class="group-progress">
                <el-progress
                  :percentage="group.rate"
                  :stroke-width="6"
                  :show-text="false"
                  :color="group.allDone ? '#12b886' : '#2f6bff'"
                />
                <span>已完成 {{ group.doneCount }}/{{ group.items.length }}</span>
              </div>
            </div>
            <div class="plan-list">
              <div
                v-for="plan in group.items"
                :key="plan.planId"
                class="plan-item"
                :class="{ 'is-done': isDone(plan) }"
              >
                <el-checkbox
                  class="plan-check"
                  :model-value="isDone(plan)"
                  :disabled="updatingIds.has(plan.planId)"
                  @change="(value) => handleToggleCompleted(plan, value)"
                />
                <div class="plan-info">
                  <p class="plan-name">{{ planTitle(plan) }}</p>
                  <p class="plan-meta">
                    <span><i class="iconfont icon-courses"></i>{{ plan.courseName }}</span>
                    <span><i class="iconfont icon-time"></i>{{ plan.startTime }} - {{ plan.endTime }}</span>
                  </p>
                  <p v-if="plan.remark" class="plan-remark">
                    <i class="iconfont icon-edit"></i>{{ plan.remark }}
                  </p>
                </div>
                <el-tag :type="priorityMeta[plan.priority].type" effect="plain" round class="plan-priority">
                  {{ priorityMeta[plan.priority].text }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>

      <el-empty v-else description="暂无符合条件的计划">
        <el-button type="primary" plain round @click="addDialogVisible = true">新增学习计划</el-button>
      </el-empty>
    </section>

    <AddPlanDialog v-model="addDialogVisible" @created="handleCreated" />
  </div>
</template>

<style scoped>
.plan-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.plan-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 28px 32px;
  border-radius: 18px;
  background: linear-gradient(120deg, #eaf2ff 0%, #f4f9ff 55%, #e6f8f1 100%);
}

.hero-main {
  display: flex;
  align-items: center;
  gap: 32px;
}

.hero-info h1 {
  margin: 0 0 10px;
  font-size: 24px;
  color: #1f4e99;
}

.hero-info p {
  margin: 0 0 18px;
  font-size: 14px;
  color: #6b7688;
}

.hero-add {
  box-shadow: 0 10px 20px rgba(47, 107, 255, 0.24);
}

.hero-add .el-icon {
  margin-right: 6px;
}

.hero-progress {
  flex-shrink: 0;
}

.progress-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: #1f4e99;
}

.progress-caption {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: #8a94a6;
}

.hero-stats {
  display: flex;
  gap: 16px;
}

.hero-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 92px;
  padding: 14px 18px;
  background: #ffffff;
  border-radius: 14px;
  box-shadow: 0 6px 16px rgba(47, 107, 255, 0.08);
}

.stat-num {
  font-size: 22px;
  font-weight: 700;
  color: #24304a;
}

.stat-num.done {
  color: #12b886;
}

.stat-num.pending {
  color: #f59f00;
}

.stat-text {
  margin-top: 4px;
  font-size: 12px;
  color: #8a94a6;
}

.today-panel,
.timeline-panel {
  padding: 24px 26px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.today-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 18px;
}

.today-title h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 8px;
  font-size: 17px;
  color: #24304a;
}

.today-title h2 .iconfont {
  font-size: 18px;
  color: #2f6bff;
}

.today-title p {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.today-progress {
  flex-shrink: 0;
  width: 210px;
}

.today-progress-text {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 12px;
  color: #8a94a6;
}

.today-progress-text strong {
  font-size: 14px;
  color: #12b886;
}

.today-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.today-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #f7faff;
  border: 1px solid #e8f0ff;
  border-radius: 12px;
  transition: all 0.2s;
}

.today-item:hover {
  border-color: #c7deff;
  box-shadow: 0 6px 16px rgba(47, 107, 255, 0.08);
}

.today-item.is-done {
  background: #fafbfd;
  border-color: #eef2f8;
}

.today-item-main {
  flex: 1;
  min-width: 0;
}

.timeline-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 22px;
}

.timeline-head h2 {
  margin: 0;
  font-size: 17px;
  color: #24304a;
}

.filters {
  display: flex;
  gap: 8px;
}

.filter {
  padding: 8px 16px;
  font-size: 13px;
  color: #6b7688;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #e6ecf5;
  border-radius: 20px;
  transition: all 0.2s;
}

.filter:hover {
  color: #2f6bff;
  border-color: #c7deff;
}

.filter.is-active {
  color: #ffffff;
  font-weight: 600;
  background: linear-gradient(135deg, #4d8bff, #1f4e99);
  border-color: transparent;
  box-shadow: 0 8px 18px rgba(47, 107, 255, 0.24);
}

.filter-count {
  margin-left: 4px;
  font-size: 12px;
  opacity: 0.85;
}

.plan-timeline {
  padding-left: 4px;
}

.plan-timeline :deep(.el-timeline-item__timestamp) {
  font-size: 14px;
  font-weight: 600;
  color: #1f4e99;
}

.plan-timeline :deep(.el-timeline-item__node) {
  background: #c8d6ee;
}

.plan-timeline :deep(.el-timeline-item__node--primary) {
  background: #2f6bff;
}

.plan-timeline :deep(.el-timeline-item__node--success) {
  background: #12b886;
}

.plan-timeline :deep(.el-timeline-item__tail) {
  border-left-color: #e3ebf7;
}

.timeline-card {
  padding: 16px 18px;
  background: #ffffff;
  border: 1px solid #eef2f8;
  border-radius: 14px;
  transition: all 0.2s;
}

.timeline-card.is-today {
  background: #f7faff;
  border-color: #d6e5ff;
  box-shadow: 0 8px 20px rgba(47, 107, 255, 0.08);
}

.timeline-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 12px;
  margin-bottom: 12px;
  border-bottom: 1px dashed #eef2f8;
}

.group-summary {
  font-size: 13px;
  font-weight: 600;
  color: #3c4657;
}

.group-progress {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #8a94a6;
}

.group-progress .el-progress {
  width: 110px;
}

.plan-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.plan-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  background: #ffffff;
  border: 1px solid #eef2f8;
  border-radius: 12px;
  transition: all 0.2s;
}

.timeline-card.is-today .plan-item {
  background: #ffffff;
}

.plan-item:hover {
  border-color: #d6e2f7;
  box-shadow: 0 6px 16px rgba(47, 107, 255, 0.08);
}

.plan-item.is-done {
  background: #fafbfd;
}

.plan-check {
  flex-shrink: 0;
}

.plan-info {
  flex: 1;
  min-width: 0;
}

.plan-name {
  margin: 0 0 6px;
  font-size: 14px;
  font-weight: 500;
  color: #24304a;
}

.is-done .plan-name {
  color: #a0a8b8;
  text-decoration: line-through;
}

.plan-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.plan-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.plan-remark {
  display: inline-flex;
  align-items: flex-start;
  gap: 4px;
  margin: 6px 0 0;
  padding: 4px 10px;
  font-size: 12px;
  line-height: 1.5;
  color: #6b7688;
  word-break: break-all;
  background: #f5f8fd;
  border-radius: 8px;
}

.plan-remark .iconfont {
  margin-top: 2px;
  font-size: 12px;
  color: #8a94a6;
}

.is-done .plan-remark {
  color: #a0a8b8;
}

.plan-priority {
  flex-shrink: 0;
}

@media (max-width: 1100px) {
  .plan-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-main {
    flex-wrap: wrap;
  }

  .today-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 700px) {
  .timeline-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .today-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .today-progress {
    width: 100%;
  }

  .hero-stats {
    width: 100%;
  }

  .hero-stat {
    flex: 1;
    min-width: 0;
  }

  .plan-priority {
    display: none;
  }

  .timeline-card-head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
