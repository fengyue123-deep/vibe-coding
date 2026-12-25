<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: { type: String, default: '' },
  value: { type: [Number, String], default: 0 },
  unit: { type: String, default: '' },
  icon: { type: String, default: 'DataLine' },
  theme: { type: String, default: 'blue' },
  tip: { type: String, default: '' }
})

// 带千分位的数值展示
const displayValue = computed(() => {
  const num = Number(props.value)
  if (Number.isNaN(num)) {
    return props.value
  }
  return num.toLocaleString('zh-CN')
})
</script>

<template>
  <div class="stat-card">
    <div class="stat-icon" :class="`theme-${theme}`">
      <el-icon :size="24"><component :is="icon" /></el-icon>
    </div>
    <div class="stat-info">
      <p class="stat-label">{{ label }}</p>
      <p class="stat-value">
        {{ displayValue }}<span v-if="unit" class="stat-unit">{{ unit }}</span>
      </p>
      <p v-if="tip" class="stat-tip">{{ tip }}</p>
    </div>
  </div>
</template>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 22px;
  background: var(--color-white);
  border-radius: 12px;
  box-shadow: var(--shadow-base);
  transition: box-shadow 0.2s, transform 0.2s;
}

.stat-card:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 52px;
  height: 52px;
  border-radius: 14px;
}

.theme-blue {
  color: #3a7cf6;
  background: #eaf2ff;
}

.theme-green {
  color: #12b886;
  background: #e6f8f1;
}

.theme-orange {
  color: #f5a623;
  background: #fff5e0;
}

.theme-purple {
  color: #9775fa;
  background: #f1ecff;
}

.theme-cyan {
  color: #22b8cf;
  background: #e4f8fb;
}

.theme-red {
  color: #f56c6c;
  background: #ffefef;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-label {
  margin: 0 0 4px;
  font-size: 13px;
  color: var(--color-text-placeholder);
}

.stat-value {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--color-text-main);
}

.stat-unit {
  margin-left: 4px;
  font-size: 13px;
  font-weight: 400;
  color: var(--color-text-placeholder);
}

.stat-tip {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--color-text-placeholder);
}
</style>
