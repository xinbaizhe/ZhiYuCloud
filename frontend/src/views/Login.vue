<template>
  <div class="login-container">
    <!-- Animated Gradient Background -->
    <div class="gradient-bg"></div>

    <!-- Stars Background -->
    <div class="stars-container">
      <div v-for="i in 40" :key="'star'+i" class="star" :style="getStarStyle(i)"></div>
    </div>

    <!-- Corner Glow -->
    <div class="corner-glow top-left-glow"></div>
    <div class="corner-glow top-right-glow"></div>
    <div class="corner-glow bottom-left-glow"></div>
    <div class="corner-glow bottom-right-glow"></div>

    <!-- Grid Background -->
    <div class="grid-bg">
      <div class="scan-line"></div>
    </div>

    <!-- Hexagon Grid -->
    <div class="hexagon-grid">
      <svg viewBox="0 0 100 100" preserveAspectRatio="none">
        <defs>
          <pattern id="hexPattern" x="0" y="0" width="20" height="17.32" patternUnits="userSpaceOnUse">
            <polygon points="10,0 20,5 20,15 10,20 0,15 0,5" fill="none" stroke="rgba(0,240,255,0.08)" stroke-width="0.5"/>
          </pattern>
        </defs>
        <rect width="100%" height="100%" fill="url(#hexPattern)"/>
      </svg>
    </div>

    <!-- Radar Sweep -->
    <div class="radar-container">
      <div class="radar">
        <div class="radar-sweep"></div>
        <div class="radar-ring ring-1"></div>
        <div class="radar-ring ring-2"></div>
        <div class="radar-ring ring-3"></div>
      </div>
    </div>

    <!-- Ambient Light Orbs -->
    <div class="ambient-lighting">
      <div class="light-orb orb-1"></div>
      <div class="light-orb orb-2"></div>
      <div class="light-orb orb-3"></div>
      <div class="light-orb orb-4"></div>
      <div class="light-orb orb-5"></div>
    </div>

    <!-- Neon Lines -->
    <div class="neon-lines">
      <div class="neon-line horizontal h1"></div>
      <div class="neon-line horizontal h2"></div>
      <div class="neon-line vertical v1"></div>
      <div class="neon-line vertical v2"></div>
    </div>

    <!-- Circuit Network -->
    <div class="circuit-network">
      <svg class="circuit-svg" viewBox="0 0 1000 800" preserveAspectRatio="none">
        <line v-for="i in 6" :key="'ch'+i" x1="0" :y1="i*120+50" x2="1000" :y2="i*120+50" class="circuit-line h-line"/>
        <line v-for="i in 8" :key="'cv'+i" :x1="i*120+50" y1="0" :x2="i*120+50" y2="800" class="circuit-line v-line"/>
        <circle v-for="i in 12" :key="'cn'+i" :cx="(i * 80) % 1000" :cy="(i * 60) % 800" r="3" class="circuit-node"/>
      </svg>
    </div>

    <!-- Data Streams -->
    <div class="data-streams">
      <div v-for="i in 12" :key="'stream'+i" class="data-stream" :style="getStreamStyle(i)">
        <span v-for="j in 30" :key="j" class="stream-char">{{ streamChars[Math.floor(Math.random() * streamChars.length)] }}</span>
      </div>
    </div>

    <!-- Binary Rain -->
    <div class="binary-rain">
      <div v-for="i in 15" :key="'bin'+i" class="binary-column" :style="getBinaryStyle(i)">
        <span v-for="j in 20" :key="j" class="binary-char">{{ Math.random() > 0.5 ? '1' : '0' }}</span>
      </div>
    </div>

    <!-- Floating Particles -->
    <div class="particles">
      <div v-for="i in 80" :key="i" class="particle" :style="getParticleStyle(i)"></div>
    </div>

    <!-- Shooting Stars -->
    <div class="shooting-stars">
      <div v-for="i in 6" :key="'star'+i" class="shooting-star" :style="getShootingStarStyle(i)"></div>
    </div>

    <!-- 3D Floating Elements -->
    <div class="floating-elements">
      <div class="float-object obj-1">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
          <polygon points="12,2 22,8.5 22,15.5 12,22 2,15.5 2,8.5"/>
        </svg>
      </div>
      <div class="float-object obj-2">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
          <circle cx="12" cy="12" r="10"/>
          <line x1="12" y1="2" x2="12" y2="22"/>
          <line x1="2" y1="12" x2="22" y2="12"/>
        </svg>
      </div>
      <div class="float-object obj-3">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
          <rect x="3" y="3" width="18" height="18" rx="2"/>
        </svg>
      </div>
      <div class="float-object obj-4">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
          <polygon points="12,2 15,9 22,9 17,14 19,22 12,17 5,22 7,14 2,9 9,9"/>
        </svg>
      </div>
      <div class="float-object obj-5">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
          <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
        </svg>
      </div>
    </div>

    <!-- Wave Effect -->
    <div class="wave-container">
      <div class="wave wave-1"></div>
      <div class="wave wave-2"></div>
      <div class="wave wave-3"></div>
    </div>

    <!-- Noise Overlay -->
    <div class="noise-overlay">
      <canvas ref="noiseCanvas"></canvas>
    </div>
    <div class="interference-overlay"></div>

    <!-- Glitch Overlay -->
    <div class="glitch-overlay"></div>

    <!-- Corner Decorations -->
    <div class="corner-decoration top-left"></div>
    <div class="corner-decoration top-right"></div>
    <div class="corner-decoration bottom-left"></div>
    <div class="corner-decoration bottom-right"></div>

    <!-- Main Login Section -->
    <div class="login-section">
      <!-- Holographic Frame -->
      <div class="holo-frame">
        <!-- Frame Corners -->
        <div class="frame-corner tl"></div>
        <div class="frame-corner tr"></div>
        <div class="frame-corner bl"></div>
        <div class="frame-corner br"></div>

        <!-- Centered Content Block -->
        <div class="login-content">
          <!-- Logo Mark with Glow -->
          <div class="logo-container">
            <div class="logo-glow"></div>
            <div class="logo-mark">
              <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="24" cy="24" r="22" stroke="currentColor" stroke-width="1.5" class="ring ring-1"/>
                <circle cx="24" cy="24" r="14" stroke="currentColor" stroke-width="1.5" class="ring ring-2"/>
                <circle cx="24" cy="24" r="6" fill="currentColor" class="core"/>
                <line x1="24" y1="2" x2="24" y2="10" stroke="currentColor" stroke-width="1.5" class="tick"/>
                <line x1="24" y1="38" x2="24" y2="46" stroke="currentColor" stroke-width="1.5" class="tick"/>
                <line x1="2" y1="24" x2="10" y2="24" stroke="currentColor" stroke-width="1.5" class="tick"/>
                <line x1="38" y1="24" x2="46" y2="24" stroke="currentColor" stroke-width="1.5" class="tick"/>
              </svg>
            </div>
          </div>

          <!-- Product Name with Glitch Effect -->
          <h1 class="product-name">
            <span class="glitch-text" data-text="智舆云">智舆云</span>
          </h1>
          <p class="product-tagline">
            <span class="tagline-text">智能舆情分析平台</span>
            <span class="version">v3.2.1</span>
          </p>

          <!-- Login Form -->
          <form class="login-form" @submit.prevent="handleLogin">
            <!-- Username Field -->
            <div class="form-group">
              <label class="form-label">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="label-icon">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
                <span>用户名</span>
              </label>
              <input
                v-model="form.username"
                type="text"
                placeholder="请输入用户名"
                autocomplete="username"
                class="form-input"
                :class="{ 'has-error': errors.username }"
              />
              <span v-if="errors.username" class="error-message">{{ errors.username }}</span>
            </div>

            <!-- Password Field -->
            <div class="form-group">
              <label class="form-label">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="label-icon">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
                <span>密码</span>
              </label>
              <input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                autocomplete="current-password"
                class="form-input"
                :class="{ 'has-error': errors.password }"
              />
              <span v-if="errors.password" class="error-message">{{ errors.password }}</span>
            </div>

            <!-- Submit Button -->
            <button type="submit" class="btn-primary" :disabled="loading">
              <span v-if="!loading" class="btn-text">
                <span class="btn-text-inner">登 录</span>
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="btn-arrow">
                  <path d="M5 12h14M12 5l7 7-7 7"/>
                </svg>
              </span>
              <span v-else class="loading-container">
                <div class="loading-spinner"></div>
                <span>验证中</span>
              </span>
            </button>
          </form>

          <!-- Secondary Links -->
          <div class="form-footer">
            <a href="#" class="link-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="12" height="12">
                <circle cx="12" cy="12" r="10"/>
                <path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"/>
                <line x1="12" y1="17" x2="12.01" y2="17"/>
              </svg>
              找回密码
            </a>
            <span class="link-divider">|</span>
            <a href="#" class="link-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="12" height="12">
                <path d="M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                <circle cx="8.5" cy="7" r="4"/>
                <line x1="20" y1="8" x2="20" y2="14"/>
                <line x1="23" y1="11" x2="17" y2="11"/>
              </svg>
              注册账号
            </a>
          </div>
        </div>
      </div>

      <!-- System Status -->
      <div class="system-status">
        <div class="status-indicator">
          <span class="status-dot"></span>
          <span class="status-text">系统运行正常</span>
        </div>
        <div class="status-time">{{ currentTime }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const currentTime = ref('')
const noiseCanvas = ref(null)
const noiseAnimationId = ref(null)

// Data stream characters
const streamChars = '01001101010111001010010111001010100101011010101001010101010110100101011010101001010101011010100101011010100101'.split('')

const form = reactive({
  username: '',
  password: ''
})

const errors = reactive({
  username: '',
  password: ''
})

function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('en-US', { hour12: false }) + ' UTC+8'
}

let timeInterval

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  initNoise()
})

onBeforeUnmount(() => {
  cleanupNoise()
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
})

function getParticleStyle(i) {
  const size = Math.random() * 3 + 1
  const x = Math.random() * 100
  const y = Math.random() * 100
  const delay = Math.random() * 5
  const duration = Math.random() * 10 + 10
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${x}%`,
    top: `${y}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}

function getStarStyle(i) {
  const size = Math.random() * 2 + 1
  const x = Math.random() * 100
  const y = Math.random() * 100
  const delay = Math.random() * 3
  const duration = Math.random() * 2 + 2
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${x}%`,
    top: `${y}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}

function getShootingStarStyle(i) {
  const startX = Math.random() * 100
  const startY = Math.random() * 50
  const duration = Math.random() * 2 + 1
  const delay = Math.random() * 8
  return {
    left: `${startX}%`,
    top: `${startY}%`,
    animationDuration: `${duration}s`,
    animationDelay: `${delay}s`
  }
}

function getStreamStyle(i) {
  const left = i * 12.5
  const duration = 8 + Math.random() * 4
  const delay = Math.random() * 5
  return {
    left: `${left}%`,
    animationDuration: `${duration}s`,
    animationDelay: `${delay}s`
  }
}

function getBinaryStyle(i) {
  const left = i * 6.5
  const duration = 5 + Math.random() * 5
  const delay = Math.random() * 3
  return {
    left: `${left}%`,
    animationDuration: `${duration}s`,
    animationDelay: `${delay}s`
  }
}

function initNoise() {
  const canvas = noiseCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  canvas.width = window.innerWidth
  canvas.height = window.innerHeight

  function drawNoise() {
    const imageData = ctx.createImageData(canvas.width, canvas.height)
    const data = imageData.data
    for (let i = 0; i < data.length; i += 4) {
      const noise = Math.random() * 255
      data[i] = noise
      data[i + 1] = noise
      data[i + 2] = noise
      data[i + 3] = 8
    }
    ctx.putImageData(imageData, 0, 0)
    noiseAnimationId.value = requestAnimationFrame(drawNoise)
  }
  drawNoise()
}

function cleanupNoise() {
  if (noiseAnimationId.value) {
    cancelAnimationFrame(noiseAnimationId.value)
  }
}

function validateForm() {
  let isValid = true
  errors.username = ''
  errors.password = ''

  if (!form.username.trim()) {
    errors.username = '请输入用户名'
    isValid = false
  }

  if (!form.password) {
    errors.password = '请输入密码'
    isValid = false
  } else if (form.password.length < 6) {
    errors.password = '密码长度至少为6位'
    isValid = false
  }

  return isValid
}

async function handleLogin() {
  if (!validateForm()) return

  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    ElMessage.error(e.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ==========================================================================
   Sci-Fi Cyberpunk Login Page
   ========================================================================== */

/* CSS Variables */
.login-container {
  --cyber-cyan: #00f0ff;
  --cyber-cyan-dim: rgba(0, 240, 255, 0.6);
  --cyber-cyan-glow: rgba(0, 240, 255, 0.3);
  --cyber-pink: #ff00aa;
  --cyber-dark: #0a0a0f;
  --cyber-gray: #1a1a2e;
  --cyber-text: #e0e0e0;
  --cyber-text-dim: rgba(224, 224, 224, 0.5);
  --cyber-border: rgba(0, 240, 255, 0.3);
  --cyber-error: #ff3366;

  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  box-sizing: border-box;
  font-family: 'JetBrains Mono', 'SF Mono', 'Fira Code', 'Consolas', monospace;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* Animated Gradient Background */
.gradient-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    #0a0e1a 0%,
    #0f1525 40%,
    #0a0e1a 100%
  );
  z-index: 0;
}

/* Stars Background */
.stars-container {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 1;
}

.star {
  position: absolute;
  width: 1px;
  height: 1px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
  animation: twinkle 4s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.8; }
}

/* Corner Glow - Subtle */
.corner-glow {
  position: absolute;
  width: 300px;
  height: 300px;
  pointer-events: none;
  z-index: 2;
}

.top-left-glow {
  top: 0;
  left: 0;
  background: radial-gradient(circle at top left, rgba(0, 150, 255, 0.08) 0%, transparent 60%);
}

.top-right-glow {
  top: 0;
  right: 0;
  background: radial-gradient(circle at top right, rgba(120, 80, 255, 0.08) 0%, transparent 60%);
}

.bottom-left-glow {
  bottom: 0;
  left: 0;
  background: radial-gradient(circle at bottom left, rgba(0, 150, 255, 0.06) 0%, transparent 60%);
}

.bottom-right-glow {
  bottom: 0;
  right: 0;
  background: radial-gradient(circle at bottom right, rgba(120, 80, 255, 0.06) 0%, transparent 60%);
}

/* Full Screen Container */
.login-section {
  height: 100vh;
  background: transparent;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
  overflow: hidden;
  box-sizing: border-box;
  z-index: 100;
}

/* Animated Grid Background */
.grid-bg {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, transparent 99%, rgba(0, 150, 255, 0.02) 100%),
    linear-gradient(0deg, transparent 99%, rgba(0, 150, 255, 0.02) 100%);
  background-size: 80px 80px;
  z-index: 3;
}

.grid-lines {
  position: absolute;
  inset: 0;
  background: transparent;
}

/* Scan Line Effect */
.scan-line {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    transparent 0%,
    rgba(0, 150, 255, 0.03) 50%,
    transparent 100%
  );
  background-size: 100% 8px;
  animation: scanMove 12s linear infinite;
  pointer-events: none;
  z-index: 4;
}

@keyframes scanMove {
  0% { transform: translateY(-100%); }
  100% { transform: translateY(100vh); }
}

/* Floating Particles */
.particles {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.particle {
  position: absolute;
  background: var(--cyber-cyan);
  border-radius: 50%;
  opacity: 0.4;
  animation: float linear infinite;
  box-shadow: 0 0 6px var(--cyber-cyan);
}

@keyframes float {
  0%, 100% { transform: translateY(0) translateX(0); opacity: 0.4; }
  25% { transform: translateY(-20px) translateX(10px); opacity: 0.6; }
  50% { transform: translateY(-10px) translateX(-5px); opacity: 0.3; }
  75% { transform: translateY(-30px) translateX(15px); opacity: 0.5; }
}

/* Particle Trail Effect */
.particle::after {
  content: '';
  position: absolute;
  width: 150%;
  height: 150%;
  background: var(--cyber-cyan);
  border-radius: 50%;
  transform: translateX(-50%);
  opacity: 0;
  animation: trail 0.8s ease-out forwards;
}

@keyframes trail {
  0% { opacity: 0.6; transform: translateX(-50%) scale(1); }
  100% { opacity: 0; transform: translateX(-100%) scale(0.5); }
}

/* Shooting Stars */
.shooting-stars {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.shooting-star {
  position: absolute;
  width: 2px;
  height: 2px;
  background: linear-gradient(90deg, var(--cyber-cyan), transparent);
  border-radius: 50%;
  animation: shoot linear infinite;
  box-shadow: 0 0 10px var(--cyber-cyan), 0 0 20px var(--cyber-cyan);
}

@keyframes shoot {
  0% { transform: translateX(0) translateY(0); opacity: 1; }
  70% { opacity: 1; }
  100% { transform: translateX(400px) translateY(200px); opacity: 0; }
}

/* Circuit Network */
.circuit-network {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.15;
}

.circuit-svg {
  width: 100%;
  height: 100%;
}

.circuit-line {
  stroke: var(--cyber-cyan);
  stroke-width: 1;
  stroke-dasharray: 10 20;
  animation: circuitFlow 2s linear infinite;
}

.circuit-line.v-line {
  animation-direction: reverse;
}

@keyframes circuitFlow {
  0% { stroke-dashoffset: 0; }
  100% { stroke-dashoffset: 30; }
}

/* Hexagon Grid */
.hexagon-grid {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.5;
}

.hexagon-grid svg {
  width: 100%;
  height: 100%;
}

/* Radar Container */
.radar-container {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  pointer-events: none;
  opacity: 0.08;
}

.radar {
  width: 600px;
  height: 600px;
  border-radius: 50%;
  position: relative;
  background: conic-gradient(from 0deg, transparent 0deg, var(--cyber-cyan) 30deg, transparent 60deg);
  animation: radarRotate 8s linear infinite;
}

.radar-sweep {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: conic-gradient(from 0deg, transparent 0deg, rgba(0, 240, 255, 0.3) 30deg, transparent 60deg);
  animation: radarSweep 4s linear infinite;
}

.radar-ring {
  position: absolute;
  border-radius: 50%;
  border: 1px solid var(--cyber-cyan);
  opacity: 0.3;
}

.ring-1 {
  inset: 20%;
  animation: ringPulse 2s ease-in-out infinite;
}

.ring-2 {
  inset: 40%;
  animation: ringPulse 2s ease-in-out infinite 0.5s;
}

.ring-3 {
  inset: 60%;
  animation: ringPulse 2s ease-in-out infinite 1s;
}

@keyframes radarRotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes radarSweep {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes ringPulse {
  0%, 100% { opacity: 0.1; transform: scale(1); }
  50% { opacity: 0.3; transform: scale(1.02); }
}

/* Neon Lines */
.neon-lines {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.neon-line {
  position: absolute;
  background: linear-gradient(90deg, transparent, var(--cyber-cyan), transparent);
  opacity: 0.1;
  animation: neonPulse 3s ease-in-out infinite;
}

.neon-line.horizontal {
  height: 1px;
  width: 100%;
  left: 0;
}

.neon-line.horizontal.h1 { top: 20%; }
.neon-line.horizontal.h2 { top: 80%; animation-delay: -1.5s; }

.neon-line.vertical {
  width: 1px;
  height: 100%;
  top: 0;
  background: linear-gradient(180deg, transparent, var(--cyber-cyan), transparent);
}

.neon-line.vertical.v1 { left: 15%; animation-delay: -0.75s; }
.neon-line.vertical.v2 { left: 85%; animation-delay: -2.25s; }

@keyframes neonPulse {
  0%, 100% { opacity: 0.05; }
  50% { opacity: 0.15; }
}

/* Binary Rain */
.binary-rain {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
  opacity: 0.06;
}

.binary-column {
  position: absolute;
  top: -100px;
  font-family: inherit;
  font-size: 0.8rem;
  color: var(--cyber-cyan);
  writing-mode: vertical-rl;
  text-shadow: 0 0 5px var(--cyber-cyan);
  animation: binaryFall linear infinite;
}

.binary-char {
  display: block;
  line-height: 1.2;
}

@keyframes binaryFall {
  0% { transform: translateY(0); }
  100% { transform: translateY(200vh); }
}

/* Wave Effect */
.wave-container {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.wave {
  position: absolute;
  width: 200%;
  height: 200px;
  left: -50%;
  bottom: 0;
  background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.1), transparent);
  transform-origin: center bottom;
  animation: waveMove 10s ease-in-out infinite;
}

.wave-1 {
  animation-delay: 0s;
  opacity: 0.3;
}

.wave-2 {
  animation-delay: -3s;
  opacity: 0.2;
  animation-duration: 12s;
}

.wave-3 {
  animation-delay: -6s;
  opacity: 0.15;
  animation-duration: 15s;
}

@keyframes waveMove {
  0%, 100% { transform: translateX(-25%) scaleY(1); }
  50% { transform: translateX(25%) scaleY(0.8); }
}

/* Glitch Overlay */
.glitch-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 10;
  animation: glitchFlash 5s steps(1) infinite;
}

.glitch-overlay::before,
.glitch-overlay::after {
  content: '';
  position: absolute;
  inset: 0;
  background: transparent;
}

.glitch-overlay::before {
  animation: glitchBefore 3s steps(1) infinite;
}

.glitch-overlay::after {
  animation: glitchAfter 4s steps(1) infinite;
}

@keyframes glitchFlash {
  0%, 95%, 100% { opacity: 0; }
  96% { opacity: 0.1; background: var(--cyber-cyan); }
  97% { opacity: 0; }
  98% { opacity: 0.05; background: var(--cyber-pink); }
}

@keyframes glitchBefore {
  0%, 90%, 100% { clip-path: inset(0 0 100% 0); transform: translate(0); }
  91% { clip-path: inset(20% 0 60% 0); transform: translate(-5px); background: rgba(0, 240, 255, 0.1); }
  92% { clip-path: inset(50% 0 30% 0); transform: translate(5px); background: rgba(0, 240, 255, 0.15); }
  93% { clip-path: inset(0 0 0 0); transform: translate(0); }
}

@keyframes glitchAfter {
  0%, 88%, 100% { clip-path: inset(0 0 100% 0); transform: translate(0); }
  89% { clip-path: inset(60% 0 20% 0); transform: translate(3px); background: rgba(255, 0, 170, 0.1); }
  90% { clip-path: inset(30% 0 50% 0); transform: translate(-3px); background: rgba(255, 0, 170, 0.08); }
  91% { clip-path: inset(0 0 0 0); transform: translate(0); }
}

/* 3D Floating Elements - obj-4 and obj-5 */
.obj-4 {
  bottom: 20%;
  left: 5%;
  animation-delay: -1s;
  animation-duration: 14s;
  color: var(--cyber-pink);
}

.obj-5 {
  top: 40%;
  left: 3%;
  animation-delay: -6s;
  animation-duration: 9s;
}

/* Data Streams */
.data-streams {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
  opacity: 0.08;
}

.data-stream {
  position: absolute;
  top: -20px;
  font-family: inherit;
  font-size: 0.7rem;
  color: var(--cyber-cyan);
  white-space: nowrap;
  animation: streamMove 12s linear infinite;
  text-shadow: 0 0 5px var(--cyber-cyan);
}

@keyframes streamMove {
  0% { transform: translateY(-100vh); }
  100% { transform: translateY(100vh); }
}

/* Ambient Light Orbs */
.ambient-lighting {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
  z-index: 5;
}

.light-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.06;
}

.orb-1 {
  width: 200px;
  height: 200px;
  background: #0088ff;
  top: 10%;
  left: 10%;
}

.orb-2 {
  width: 150px;
  height: 150px;
  background: #6644ff;
  bottom: 20%;
  right: 15%;
}

.orb-3, .orb-4, .orb-5 {
  display: none;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: #8b5cf6;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -7s;
}

.orb-4 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, var(--cyber-cyan), var(--cyber-pink));
  top: 30%;
  right: 10%;
  animation-delay: -10s;
}

@keyframes orbFloat {
  0%, 100% { transform: translate(0, 0) scale(1); opacity: 0.1; }
  25% { transform: translate(30px, -30px) scale(1.1); opacity: 0.2; }
  50% { transform: translate(-20px, 20px) scale(0.95); opacity: 0.15; }
  75% { transform: translate(10px, -10px) scale(1.05); opacity: 0.18; }
}

/* 3D Floating Elements */
.floating-elements {
  position: absolute;
  inset: 0;
  pointer-events: none;
  perspective: 1000px;
}

.float-object {
  position: absolute;
  width: 40px;
  height: 40px;
  color: var(--cyber-cyan);
  opacity: 0.2;
  transform-style: preserve-3d;
  animation: float3D 8s ease-in-out infinite;
}

.float-object svg {
  width: 100%;
  height: 100%;
}

.obj-1 { top: 15%; left: 10%; }
.obj-2 { top: 70%; right: 15%; animation-delay: -2s; animation-duration: 10s; }
.obj-3 { top: 25%; right: 8%; animation-delay: -4s; animation-duration: 12s; color: var(--cyber-pink); }

@keyframes float3D {
  0%, 100% { transform: translateY(0) rotateX(0deg) rotateY(0deg) rotateZ(0deg); }
  25% { transform: translateY(-20px) rotateX(15deg) rotateY(10deg) rotateZ(5deg); }
  50% { transform: translateY(-10px) rotateX(-10deg) rotateY(-15deg) rotateZ(-5deg); }
  75% { transform: translateY(-25px) rotateX(20deg) rotateY(5deg) rotateZ(10deg); }
}

/* Noise Overlay */
.noise-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
  mix-blend-mode: overlay;
  z-index: 5;
}

.noise-overlay canvas {
  width: 100%;
  height: 100%;
}

.interference-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 2px,
    rgba(0, 240, 255, 0.03) 2px,
    rgba(0, 240, 255, 0.03) 4px
  );
  animation: interference 0.1s linear infinite;
  z-index: 6;
}

@keyframes interference {
  0% { transform: translateY(0); }
  100% { transform: translateY(4px); }
}

/* Corner Decorations */
.corner-decoration {
  position: absolute;
  width: 50px;
  height: 50px;
  pointer-events: none;
}

.corner-decoration::before,
.corner-decoration::after {
  content: '';
  position: absolute;
  background: var(--cyber-cyan);
}

.corner-decoration.top-left {
  top: 10px;
  left: 10px;
}
.corner-decoration.top-left::before {
  width: 30px;
  height: 2px;
  top: 0;
  left: 0;
}
.corner-decoration.top-left::after {
  width: 2px;
  height: 30px;
  top: 0;
  left: 0;
}

.corner-decoration.top-right {
  top: 10px;
  right: 10px;
}
.corner-decoration.top-right::before {
  width: 30px;
  height: 2px;
  top: 0;
  right: 0;
}
.corner-decoration.top-right::after {
  width: 2px;
  height: 30px;
  top: 0;
  right: 0;
}

.corner-decoration.bottom-left {
  bottom: 10px;
  left: 10px;
}
.corner-decoration.bottom-left::before {
  width: 30px;
  height: 2px;
  bottom: 0;
  left: 0;
}
.corner-decoration.bottom-left::after {
  width: 2px;
  height: 30px;
  bottom: 0;
  left: 0;
}

.corner-decoration.bottom-right {
  bottom: 10px;
  right: 10px;
}
.corner-decoration.bottom-right::before {
  width: 30px;
  height: 2px;
  bottom: 0;
  right: 0;
}
.corner-decoration.bottom-right::after {
  width: 2px;
  height: 30px;
  bottom: 0;
  right: 0;
}

/* Holographic Frame */
.holo-frame {
  position: relative;
  width: 100%;
  max-width: 380px;
  padding: 30px;
  background: rgba(10, 10, 15, 0.6);
  border: 1px solid var(--cyber-border);
  border-radius: 4px;
  box-sizing: border-box;
}

/* Frame Corners */
.frame-corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border-color: var(--cyber-cyan);
  border-style: solid;
}

.frame-corner.tl { top: -1px; left: -1px; border-width: 2px 0 0 2px; }
.frame-corner.tr { top: -1px; right: -1px; border-width: 2px 2px 0 0; }
.frame-corner.bl { bottom: -1px; left: -1px; border-width: 0 0 2px 2px; }
.frame-corner.br { bottom: -1px; right: -1px; border-width: 0 2px 2px 0; }

/* Logo Container */
.logo-container {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 24px;
}

.logo-glow {
  position: absolute;
  inset: -20px;
  background: radial-gradient(circle, var(--cyber-cyan-glow) 0%, transparent 70%);
  animation: logoPulse 2s ease-in-out infinite;
}

@keyframes logoPulse {
  0%, 100% { transform: scale(1); opacity: 0.5; }
  50% { transform: scale(1.2); opacity: 0.8; }
}

.logo-mark {
  position: relative;
  width: 100%;
  height: 100%;
  color: var(--cyber-cyan);
  filter: drop-shadow(0 0 10px var(--cyber-cyan-glow));
}

.logo-mark svg {
  width: 100%;
  height: 100%;
}

.logo-mark .ring {
  transform-origin: center;
  animation: ringRotate 10s linear infinite;
}

.logo-mark .ring-2 {
  animation-direction: reverse;
  animation-duration: 15s;
}

.logo-mark .core {
  animation: corePulse 1.5s ease-in-out infinite;
}

@keyframes ringRotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes corePulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* Product Name */
.product-name {
  font-size: 2.5rem;
  font-weight: 700;
  text-align: center;
  margin: 0 0 8px 0;
  line-height: 1.2;
}

.glitch-text {
  position: relative;
  color: #ffffff;
  text-shadow: 0 0 10px var(--cyber-cyan-glow);
  animation: glitchSkew 3s infinite;
}

.glitch-text::before,
.glitch-text::after {
  content: attr(data-text);
  position: absolute;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
}

.glitch-text::before {
  color: var(--cyber-cyan);
  animation: glitch1 2s infinite;
  clip-path: polygon(0 0, 100% 0, 100% 35%, 0 35%);
}

.glitch-text::after {
  color: var(--cyber-pink);
  animation: glitch2 2s infinite;
  clip-path: polygon(0 65%, 100% 65%, 100% 100%, 0 100%);
}

@keyframes glitch1 {
  0%, 90%, 100% { transform: translate(0); opacity: 1; }
  91% { transform: translate(-5px, 2px); }
  92% { transform: translate(5px, -2px); }
  93% { transform: translate(-3px, 1px); }
  94% { transform: translate(3px, -1px); opacity: 0.8; }
  95% { transform: translate(-2px, 2px); opacity: 1; }
}

@keyframes glitch2 {
  0%, 88%, 100% { transform: translate(0); opacity: 1; }
  89% { transform: translate(4px, -1px); }
  90% { transform: translate(-4px, 1px); }
  91% { transform: translate(2px, -2px); opacity: 0.9; }
  92% { transform: translate(-2px, 2px); opacity: 1; }
}

@keyframes glitchSkew {
  0%, 95%, 100% { transform: skewX(0deg); }
  96% { transform: skewX(-2deg); }
  97% { transform: skewX(2deg); }
  98% { transform: skewX(-1deg); }
}

/* Product Tagline */
.product-tagline {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  margin: 0 0 40px 0;
}

.tagline-text {
  font-size: 0.75rem;
  font-weight: 500;
  letter-spacing: 0.3em;
  color: var(--cyber-cyan-dim);
}

.version {
  font-size: 0.65rem;
  letter-spacing: 0.2em;
  color: var(--cyber-text-dim);
}

/* Login Form */
.login-form {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* Form Group */
.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* Form Label */
.form-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.7rem;
  font-weight: 600;
  letter-spacing: 0.15em;
  color: var(--cyber-cyan);
  text-transform: uppercase;
}

.label-icon {
  width: 14px;
  height: 14px;
  opacity: 0.8;
}

/* Form Input */
.form-input {
  width: 100%;
  height: 48px;
  padding: 0 16px;
  font-family: inherit;
  font-size: 0.95rem;
  color: #ffffff;
  background: rgba(0, 240, 255, 0.05);
  border: 1px solid var(--cyber-border);
  border-radius: 2px;
  outline: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-sizing: border-box;
  position: relative;
  overflow: hidden;
}

.form-input::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 240, 255, 0.1), transparent);
  transition: left 0.5s ease;
}

.form-input:hover::before {
  left: 100%;
}

.form-input::placeholder {
  color: var(--cyber-text-dim);
  font-size: 0.85rem;
}

.form-input:hover {
  border-color: var(--cyber-cyan);
  background: rgba(0, 240, 255, 0.08);
}

.form-input:focus {
  border-color: var(--cyber-cyan);
  background: rgba(0, 240, 255, 0.1);
  box-shadow:
    0 0 0 1px var(--cyber-cyan),
    0 0 20px var(--cyber-cyan-glow),
    0 0 40px rgba(0, 240, 255, 0.1),
    inset 0 0 20px rgba(0, 240, 255, 0.05);
  transform: scale(1.01);
}

.form-input.has-error {
  border-color: var(--cyber-error);
  animation: inputShake 0.3s ease;
}

@keyframes inputShake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-4px); }
  75% { transform: translateX(4px); }
}

/* Error Message */
.error-message {
  font-size: 0.7rem;
  font-weight: 500;
  letter-spacing: 0.1em;
  color: var(--cyber-error);
  text-transform: uppercase;
}

/* Primary Button */
.btn-primary {
  width: 100%;
  height: 48px;
  margin-top: 8px;
  font-family: inherit;
  font-size: 0.85rem;
  font-weight: 600;
  letter-spacing: 0.2em;
  color: #000000;
  background: linear-gradient(135deg, var(--cyber-cyan) 0%, #00c8ff 100%);
  border: none;
  border-radius: 2px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.btn-primary::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transform: translateX(-100%);
  transition: transform 0.5s ease;
}

.btn-primary:hover:not(:disabled)::before {
  transform: translateX(100%);
}

.btn-primary::after {
  content: '';
  position: absolute;
  inset: -2px;
  background: linear-gradient(45deg, transparent 30%, rgba(0, 240, 255, 0.3) 50%, transparent 70%);
  animation: btnShine 2s linear infinite;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.btn-primary:hover::after {
  opacity: 1;
}

@keyframes btnShine {
  0% { transform: translateX(-100%) rotate(45deg); }
  100% { transform: translateX(100%) rotate(45deg); }
}

.btn-primary:hover:not(:disabled) {
  box-shadow:
    0 0 30px var(--cyber-cyan-glow),
    0 0 60px var(--cyber-cyan-glow),
    0 0 90px rgba(0, 240, 255, 0.2);
  transform: translateY(-2px) scale(1.02);
}

.btn-primary:active:not(:disabled) {
  transform: translateY(0);
}

.btn-primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-primary:focus-visible {
  outline: none;
  box-shadow: 0 0 0 2px var(--cyber-dark), 0 0 0 4px var(--cyber-cyan);
}

.btn-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.btn-text-inner {
  letter-spacing: 0.3em;
}

.btn-arrow {
  width: 18px;
  height: 18px;
  transition: transform 0.3s ease;
}

.btn-primary:hover .btn-arrow {
  transform: translateX(4px);
}

/* Loading Container */
.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  letter-spacing: 0.2em;
}

.loading-spinner {
  width: 18px;
  height: 18px;
  border: 2px solid transparent;
  border-top-color: #000000;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Form Footer */
.form-footer {
  margin-top: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.link-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.65rem;
  font-weight: 500;
  letter-spacing: 0.1em;
  color: var(--cyber-text-dim);
  text-decoration: none;
  transition: color 0.2s ease;
  position: relative;
}

.link-item::before {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 1px;
  background: var(--cyber-cyan);
  transition: width 0.3s ease;
  box-shadow: 0 0 5px var(--cyber-cyan);
}

.link-item:hover {
  color: var(--cyber-cyan);
}

.link-item:hover::before {
  width: 100%;
}

.link-divider {
  color: var(--cyber-border);
  font-size: 0.75rem;
}

/* System Status */
.system-status {
  position: absolute;
  bottom: 32px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 6px;
  height: 6px;
  background: #00ff88;
  border-radius: 50%;
  animation: statusPulse 2s ease-in-out infinite;
  box-shadow: 0 0 8px #00ff88;
}

@keyframes statusPulse {
  0%, 100% { opacity: 1; box-shadow: 0 0 8px #00ff88; }
  50% { opacity: 0.5; box-shadow: 0 0 4px #00ff88; }
}

.status-text {
  font-size: 0.65rem;
  font-weight: 500;
  letter-spacing: 0.2em;
  color: var(--cyber-text-dim);
}

.status-time {
  font-size: 0.6rem;
  letter-spacing: 0.1em;
  color: rgba(224, 224, 224, 0.3);
}

/* ==========================================================================
   Responsive Design
   ========================================================================== */

@media (max-width: 480px) {
  .holo-frame {
    padding: 30px 24px;
  }

  .product-name {
    font-size: 2rem;
  }

  .logo-container {
    width: 64px;
    height: 64px;
  }

  .form-footer {
    flex-direction: column;
    gap: 12px;
  }

  .link-divider {
    display: none;
  }
}

@media (max-width: 360px) {
  .product-name {
    font-size: 1.75rem;
  }

  .login-section {
    padding: 24px 16px;
  }
}
</style>
