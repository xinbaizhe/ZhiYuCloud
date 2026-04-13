<template>
  <transition name="loader-fade">
    <div v-if="loading" class="page-loader">
      <div class="loader-content">
        <!-- Animated Logo -->
        <div class="loader-logo">
          <div class="loader-ring ring-1"></div>
          <div class="loader-ring ring-2"></div>
          <div class="loader-ring ring-3"></div>
          <div class="loader-core"></div>
        </div>

        <!-- Loading Text -->
        <div class="loader-text">
          <span class="loader-char" v-for="(char, i) in 'LOADING'" :key="i" :style="{ animationDelay: i * 0.1 + 's' }">
            {{ char }}
          </span>
        </div>

        <!-- Progress Bar -->
        <div class="loader-progress" v-if="showProgress">
          <div class="progress-track">
            <div class="progress-fill" :style="{ width: progress + '%' }"></div>
          </div>
          <span class="progress-text">{{ progress }}%</span>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'

const props = defineProps({
  loading: {
    type: Boolean,
    default: true
  },
  duration: {
    type: Number,
    default: 0
  },
  showProgress: {
    type: Boolean,
    default: false
  }
})

const progress = ref(0)

watch(() => props.loading, (isLoading) => {
  if (isLoading && props.showProgress) {
    progress.value = 0
    animateProgress()
  }
}, { immediate: true })

function animateProgress() {
  if (!props.loading) return

  const step = Math.random() * 15 + 5
  progress.value = Math.min(progress.value + step, 95)

  setTimeout(animateProgress, 200)
}

watch(() => props.loading, (isLoading) => {
  if (!isLoading) {
    progress.value = 100
  }
})
</script>

<style scoped>
.page-loader {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg, #030712);
}

.loader-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 32px;
}

/* Logo Animation */
.loader-logo {
  position: relative;
  width: 80px;
  height: 80px;
}

.loader-ring {
  position: absolute;
  border-radius: 50%;
  border: 2px solid transparent;
  border-top-color: var(--color-accent, #0071e3);
}

.loader-ring.ring-1 {
  inset: 0;
  animation: spin 1.5s linear infinite;
}

.loader-ring.ring-2 {
  inset: 8px;
  animation: spin 2s linear infinite reverse;
  border-top-color: rgba(0, 113, 227, 0.6);
}

.loader-ring.ring-3 {
  inset: 16px;
  animation: spin 2.5s linear infinite;
  border-top-color: rgba(0, 113, 227, 0.3);
}

.loader-core {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 16px;
  height: 16px;
  transform: translate(-50%, -50%);
  background: var(--color-accent, #0071e3);
  border-radius: 50%;
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes pulse {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.3);
    opacity: 0.6;
  }
}

/* Loading Text */
.loader-text {
  display: flex;
  gap: 4px;
  font-family: var(--font-mono, monospace);
  font-size: 14px;
  letter-spacing: 4px;
  color: var(--color-text-muted, #64748b);
}

.loader-char {
  animation: charFade 1s ease-in-out infinite;
}

.loader-char:nth-child(odd) {
  color: var(--color-accent, #0071e3);
}

@keyframes charFade {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

/* Progress Bar */
.loader-progress {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  width: 200px;
}

.progress-track {
  width: 100%;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: var(--color-accent);
  border-radius: 2px;
  transition: width 0.2s ease;
}

.progress-text {
  font-family: var(--font-mono, monospace);
  font-size: 12px;
  color: var(--color-text-muted, #64748b);
}

/* Transitions */
.loader-fade-enter-active,
.loader-fade-leave-active {
  transition: opacity 0.5s ease;
}

.loader-fade-enter-from,
.loader-fade-leave-to {
  opacity: 0;
}
</style>
