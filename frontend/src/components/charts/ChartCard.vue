<template>
  <div class="chart-card apple-card" :class="{ 'is-loading': loading }">
    <!-- Card Header -->
    <div class="card-header" v-if="title || $slots.header">
      <div class="header-left">
        <h3>{{ title }}</h3>
        <div class="header-line" v-if="title"></div>
      </div>
      <slot name="header"></slot>
    </div>

    <!-- Chart Content -->
    <div class="chart-wrapper" ref="chartRef">
      <div v-if="loading" class="chart-skeleton">
        <div class="skeleton-shimmer"></div>
      </div>
      <div v-else-if="!hasData" class="chart-empty">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="empty-icon">
          <path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/>
        </svg>
        <span>{{ emptyText }}</span>
      </div>
    </div>

    <!-- Tooltip Portal -->
    <div
      ref="tooltipRef"
      class="chart-tooltip"
      :class="{ 'is-visible': tooltipVisible }"
      :style="tooltipStyle"
    >
      <div class="tooltip-title" v-if="tooltipData.title">{{ tooltipData.title }}</div>
      <div class="tooltip-items">
        <div v-for="(item, i) in tooltipData.items" :key="i" class="tooltip-item">
          <span class="tooltip-dot" :style="{ background: item.color }"></span>
          <span class="tooltip-label">{{ item.label }}</span>
          <span class="tooltip-value">{{ item.value }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'

const props = defineProps({
  title: String,
  loading: Boolean,
  emptyText: {
    type: String,
    default: '暂无数据'
  },
  empty: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref()
const tooltipRef = ref()
const tooltipVisible = ref(false)
const tooltipData = ref({ title: '', items: [] })
const tooltipStyle = ref({ left: '0px', top: '0px' })

const hasData = computed(() => !props.empty && !props.loading)

function showTooltip(data, event) {
  tooltipData.value = data
  tooltipVisible.value = true

  const rect = chartRef.value?.getBoundingClientRect()
  if (rect) {
    tooltipStyle.value = {
      left: `${event.clientX - rect.left + 10}px`,
      top: `${event.clientY - rect.top - 10}px`
    }
  }
}

function hideTooltip() {
  tooltipVisible.value = false
}

function moveTooltip(event) {
  const rect = chartRef.value?.getBoundingClientRect()
  if (rect && tooltipVisible.value) {
    tooltipStyle.value = {
      left: `${event.clientX - rect.left + 10}px`,
      top: `${event.clientY - rect.top - 10}px`
    }
  }
}

// Expose methods for parent components
defineExpose({
  showTooltip,
  hideTooltip,
  moveTooltip
})
</script>

<style scoped>
.chart-card {
  padding: 24px;
  animation: slideUp 0.6s ease both;
  position: relative;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text, #f1f5f9);
  margin: 0;
}

.header-line {
  width: 4px;
  height: 16px;
  background: var(--color-accent);
  border-radius: 2px;
}

.chart-wrapper {
  position: relative;
  min-height: 200px;
}

/* Skeleton Loading */
.chart-skeleton {
  position: absolute;
  inset: 0;
  background: var(--color-surface);
  border-radius: 8px;
  overflow: hidden;
}

.skeleton-shimmer {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.08) 50%,
    transparent 100%
  );
  animation: shimmer 1.5s ease-in-out infinite;
}

@keyframes shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

/* Empty State */
.chart-empty {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--color-text-muted, #64748b);
}

.empty-icon {
  width: 48px;
  height: 48px;
  opacity: 0.5;
}

.chart-empty span {
  font-size: 14px;
}

/* Tooltip */
.chart-tooltip {
  position: absolute;
  z-index: 100;
  padding: 12px 16px;
  background: rgba(15, 23, 42, 0.95);
  border: 1px solid var(--color-accent-light);
  border-radius: 10px;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4);
  pointer-events: none;
  opacity: 0;
  transform: translateY(5px);
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.chart-tooltip.is-visible {
  opacity: 1;
  transform: translateY(0);
}

.tooltip-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text, #f1f5f9);
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.tooltip-items {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.tooltip-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.tooltip-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.tooltip-label {
  color: var(--color-text-secondary, #94a3b8);
}

.tooltip-value {
  margin-left: auto;
  font-weight: 600;
  color: var(--color-text, #f1f5f9);
  font-family: var(--font-mono, monospace);
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
