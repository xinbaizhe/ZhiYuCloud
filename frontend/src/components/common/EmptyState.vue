<template>
  <div class="empty-state">
    <div class="empty-illustration">
      <svg v-if="type === 'data'" viewBox="0 0 200 160" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect x="30" y="40" width="140" height="100" rx="8" stroke="currentColor" stroke-width="2" stroke-dasharray="6 4"/>
        <path d="M60 90h80M60 70h60M60 110h40" stroke="currentColor" stroke-width="2" stroke-linecap="round" opacity="0.5"/>
        <circle cx="100" cy="40" r="20" stroke="currentColor" stroke-width="2"/>
        <path d="M100 30v20M90 40h20" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      </svg>
      <svg v-else-if="type === 'search'" viewBox="0 0 200 160" fill="none" xmlns="http://www.w3.org/2000/svg">
        <circle cx="85" cy="70" r="35" stroke="currentColor" stroke-width="2"/>
        <path d="M110 95l40 40" stroke="currentColor" stroke-width="3" stroke-linecap="round"/>
        <path d="M70 60h30M70 80h20" stroke="currentColor" stroke-width="2" stroke-linecap="round" opacity="0.5"/>
      </svg>
      <svg v-else-if="type === 'error'" viewBox="0 0 200 160" fill="none" xmlns="http://www.w3.org/2000/svg">
        <circle cx="100" cy="70" r="40" stroke="currentColor" stroke-width="2"/>
        <path d="M100 50v25M100 85v5" stroke="currentColor" stroke-width="3" stroke-linecap="round"/>
      </svg>
      <svg v-else viewBox="0 0 200 160" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect x="50" y="30" width="100" height="80" rx="8" stroke="currentColor" stroke-width="2"/>
        <path d="M50 50h100" stroke="currentColor" stroke-width="2"/>
        <circle cx="70" cy="40" r="4" fill="currentColor"/>
        <circle cx="85" cy="40" r="4" fill="currentColor"/>
        <path d="M70 70h60M70 85h40" stroke="currentColor" stroke-width="2" stroke-linecap="round" opacity="0.5"/>
      </svg>
    </div>

    <div class="empty-content">
      <h3 class="empty-title">{{ title }}</h3>
      <p class="empty-description">{{ description }}</p>

      <div v-if="$slots.action" class="empty-action">
        <slot name="action" />
      </div>
      <el-button v-else-if="showRefresh" type="primary" @click="$emit('refresh')">
        <el-icon class="el-icon--left"><Refresh /></el-icon>
        刷新
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { Refresh } from '@element-plus/icons-vue'

defineProps({
  type: {
    type: String,
    default: 'default',
    validator: (val) => ['default', 'data', 'search', 'error'].includes(val)
  },
  title: {
    type: String,
    default: '暂无数据'
  },
  description: {
    type: String,
    default: '当前没有可显示的内容，请稍后再试'
  },
  showRefresh: {
    type: Boolean,
    default: false
  }
})

defineEmits(['refresh'])
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
  animation: fadeIn 0.3s ease-out;
}

.empty-illustration {
  width: 200px;
  height: 160px;
  margin-bottom: 24px;
  color: var(--color-text-secondary);
  opacity: 0.6;
}

.empty-illustration svg {
  width: 100%;
  height: 100%;
}

.empty-content {
  max-width: 400px;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text);
  margin: 0 0 8px 0;
}

.empty-description {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 20px 0;
  line-height: 1.6;
}

.empty-action {
  display: flex;
  gap: 12px;
  justify-content: center;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
