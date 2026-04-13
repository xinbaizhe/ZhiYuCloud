<template>
  <div class="skeleton-loader" :class="{ 'is-animated': animated }">
    <div v-if="type === 'card'" class="skeleton-card">
      <div class="skeleton-header">
        <el-skeleton-item variant="circle" class="skeleton-avatar" />
        <div class="skeleton-header-text">
          <el-skeleton-item variant="text" class="skeleton-title" />
          <el-skeleton-item variant="text" class="skeleton-subtitle" />
        </div>
      </div>
      <el-skeleton-item variant="paragraph" class="skeleton-body" />
      <div class="skeleton-footer">
        <el-skeleton-item variant="button" class="skeleton-btn" />
        <el-skeleton-item variant="button" class="skeleton-btn" />
      </div>
    </div>

    <div v-else-if="type === 'chart'" class="skeleton-chart">
      <el-skeleton-item variant="rect" class="skeleton-chart-area" />
    </div>

    <div v-else-if="type === 'table'" class="skeleton-table">
      <div class="skeleton-table-header">
        <el-skeleton-item v-for="i in 5" :key="i" variant="text" class="skeleton-table-cell" />
      </div>
      <div v-for="row in rows" :key="row" class="skeleton-table-row">
        <el-skeleton-item v-for="i in 5" :key="i" variant="text" class="skeleton-table-cell" />
      </div>
    </div>

    <div v-else-if="type === 'stats'" class="skeleton-stats">
      <el-skeleton-item variant="text" class="skeleton-stats-value" />
      <el-skeleton-item variant="text" class="skeleton-stats-label" />
    </div>

    <div v-else class="skeleton-default">
      <slot>
        <el-skeleton :rows="3" animated />
      </slot>
    </div>
  </div>
</template>

<script setup>
defineProps({
  type: {
    type: String,
    default: 'default',
    validator: (val) => ['default', 'card', 'chart', 'table', 'stats'].includes(val)
  },
  rows: {
    type: Number,
    default: 5
  },
  animated: {
    type: Boolean,
    default: true
  }
})
</script>

<style scoped>
.skeleton-loader {
  width: 100%;
}

.skeleton-card {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 20px;
}

.skeleton-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.skeleton-avatar {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
}

.skeleton-header-text {
  flex: 1;
}

.skeleton-title {
  width: 60%;
  height: 16px;
  margin-bottom: 8px;
}

.skeleton-subtitle {
  width: 40%;
  height: 12px;
}

.skeleton-body {
  height: 80px;
  margin-bottom: 16px;
}

.skeleton-footer {
  display: flex;
  gap: 12px;
}

.skeleton-btn {
  width: 80px;
  height: 32px;
}

.skeleton-chart {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 20px;
}

.skeleton-chart-area {
  width: 100%;
  height: 300px;
}

.skeleton-table {
  background: var(--bg-card);
  border-radius: 12px;
  overflow: hidden;
}

.skeleton-table-header {
  display: flex;
  gap: 16px;
  padding: 16px 20px;
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
}

.skeleton-table-cell {
  flex: 1;
  height: 14px;
}

.skeleton-table-row {
  display: flex;
  gap: 16px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
}

.skeleton-table-row:last-child {
  border-bottom: none;
}

.skeleton-stats {
  background: var(--bg-card);
  border-radius: 12px;
  padding: 24px;
  text-align: center;
}

.skeleton-stats-value {
  width: 60%;
  height: 32px;
  margin: 0 auto 12px;
}

.skeleton-stats-label {
  width: 40%;
  height: 14px;
  margin: 0 auto;
}

.is-animated :deep(.el-skeleton__item) {
  background: linear-gradient(
    90deg,
    var(--skeleton-base) 25%,
    var(--skeleton-highlight) 50%,
    var(--skeleton-base) 75%
  );
  background-size: 200% 100%;
  animation: skeleton-shimmer 1.5s ease-in-out infinite;
}

@keyframes skeleton-shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}
</style>
