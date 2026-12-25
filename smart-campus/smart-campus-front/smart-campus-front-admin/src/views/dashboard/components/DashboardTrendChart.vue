<script setup>
import { computed } from 'vue'

const props = defineProps({
  // [{ date: '2026-12-19', label: '12-19', value: 186 }]
  items: { type: Array, default: () => [] },
  unit: { type: String, default: '人次' }
})

const maxValue = computed(() => Math.max(...props.items.map((item) => Number(item.value) || 0), 1))

// 按当日最大值归一化柱高（最低 6% 保证可见）
const bars = computed(() =>
  props.items.map((item) => {
    const value = Number(item.value) || 0
    return {
      ...item,
      height: value > 0 ? Math.max(6, Math.round((value / maxValue.value) * 100)) : 0
    }
  })
)

const totalText = computed(() => {
  const total = props.items.reduce((sum, item) => sum + (Number(item.value) || 0), 0)
  return `${total.toLocaleString('zh-CN')} ${props.unit}`
})
</script>

<template>
  <div class="trend-chart">
    <div class="chart-body">
      <div class="chart-grid">
        <span v-for="line in 4" :key="line"></span>
      </div>
      <div class="chart-bars">
        <div v-for="item in bars" :key="item.date" class="bar-column">
          <el-tooltip :content="`${item.date}：${item.value} ${unit}`" placement="top">
            <div class="bar-track">
              <div class="bar-fill" :style="{ height: `${item.height}%` }"></div>
              <span class="bar-value">{{ item.value }}</span>
            </div>
          </el-tooltip>
          <span class="bar-label">{{ item.label }}</span>
        </div>
      </div>
    </div>
    <div class="chart-footer">
      <span>近 7 天合计</span>
      <strong>{{ totalText }}</strong>
    </div>
  </div>
</template>

<style scoped>
.trend-chart {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chart-body {
  position: relative;
  flex: 1;
  min-height: 220px;
  padding: 18px 0 0;
}

.chart-grid {
  position: absolute;
  top: 24px;
  right: 0;
  bottom: 28px;
  left: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  pointer-events: none;
}

.chart-grid span {
  border-top: 1px dashed #eef2f7;
}

.chart-bars {
  position: relative;
  display: flex;
  align-items: stretch;
  gap: 16px;
  height: 100%;
  min-height: 206px;
  padding: 0 6px;
}

.bar-column {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.bar-track {
  position: relative;
  display: flex;
  flex: 1;
  align-items: flex-end;
  justify-content: center;
  width: 100%;
  max-width: 44px;
}

.bar-fill {
  width: 100%;
  background: linear-gradient(180deg, #6ba1ff 0%, #3a7cf6 100%);
  border-radius: 6px 6px 2px 2px;
  transition: height 0.4s ease;
}

.bar-value {
  position: absolute;
  top: -4px;
  left: 50%;
  font-size: 12px;
  color: #5a6a7a;
  white-space: nowrap;
  transform: translate(-50%, -100%);
}

.bar-label {
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.chart-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  padding-top: 12px;
  font-size: 13px;
  color: var(--color-text-placeholder);
  border-top: 1px solid #f0f3f8;
}

.chart-footer strong {
  font-size: 15px;
  color: var(--color-text-main);
}
</style>
