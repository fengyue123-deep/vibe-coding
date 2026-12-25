<script setup>
import { computed } from 'vue'

const props = defineProps({
  // [{ name: '必修课', value: 36, color: '#3a7cf6' }]
  items: { type: Array, default: () => [] },
  centerLabel: { type: String, default: '' }
})

const total = computed(() => props.items.reduce((sum, item) => sum + (Number(item.value) || 0), 0))

// 按各分段占比拼接 conic-gradient
const gradient = computed(() => {
  if (!total.value) {
    return '#eef2f7'
  }
  let acc = 0
  const parts = props.items.map((item) => {
    const start = (acc / total.value) * 100
    acc += Number(item.value) || 0
    const end = (acc / total.value) * 100
    return `${item.color} ${start}% ${end}%`
  })
  return `conic-gradient(${parts.join(', ')})`
})

function percent(value) {
  if (!total.value) {
    return 0
  }
  return Math.round(((Number(value) || 0) * 100) / total.value)
}
</script>

<template>
  <div class="donut-wrap">
    <div class="donut" :style="{ background: gradient }">
      <div class="donut-hole">
        <span class="donut-total">{{ total }}</span>
        <span class="donut-label">{{ centerLabel }}</span>
      </div>
    </div>
    <ul class="donut-legend">
      <li v-for="item in items" :key="item.name">
        <span class="legend-dot" :style="{ background: item.color }"></span>
        <span class="legend-name">{{ item.name }}</span>
        <span class="legend-value">{{ item.value }} · {{ percent(item.value) }}%</span>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.donut-wrap {
  display: flex;
  align-items: center;
  gap: 24px;
}

.donut {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 132px;
  height: 132px;
  border-radius: 50%;
}

.donut-hole {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 86px;
  height: 86px;
  background: var(--color-white);
  border-radius: 50%;
}

.donut-total {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.1;
  color: var(--color-text-main);
}

.donut-label {
  margin-top: 2px;
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.donut-legend {
  flex: 1;
  min-width: 0;
  margin: 0;
  padding: 0;
  list-style: none;
}

.donut-legend li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 0;
  font-size: 13px;
}

.legend-dot {
  flex-shrink: 0;
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-name {
  flex: 1;
  min-width: 0;
  color: #5a6a7a;
}

.legend-value {
  flex-shrink: 0;
  color: var(--color-text-placeholder);
}
</style>
