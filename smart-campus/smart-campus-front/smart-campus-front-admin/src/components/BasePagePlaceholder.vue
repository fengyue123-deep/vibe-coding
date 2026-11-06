<script setup>
defineProps({
  title: {
    type: String,
    required: true
  }
})
</script>

<template>
  <div class="page-placeholder">
    <div class="page-title">
      <span class="page-title-bar"></span>
      <span>{{ title }}</span>
    </div>
    <el-empty description="功能建设中，敬请期待" />
  </div>
</template>

<style scoped lang="scss">
.page-placeholder {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 420px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-main);

  .page-title-bar {
    width: 4px;
    height: 16px;
    border-radius: 2px;
    background: var(--gradient-primary);
  }
}

.page-placeholder :deep(.el-empty) {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
</style>
