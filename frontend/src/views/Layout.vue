<template>
  <div class="layout" :class="{ 'sidebar-collapsed': sidebarCollapsed, 'fullscreen': isFullscreen }">
    <!-- Animated Background -->
    <div class="animated-bg">
      <!-- Grid Background -->
      <div class="grid-bg">
        <div class="grid-lines"></div>
        <div class="scan-line"></div>
      </div>

      <!-- Ambient Light Orbs -->
      <div class="ambient-lighting">
        <div class="light-orb orb-1"></div>
        <div class="light-orb orb-2"></div>
        <div class="light-orb orb-3"></div>
        <div class="light-orb orb-4"></div>
      </div>

      <!-- Circuit Network -->
      <div class="circuit-network">
        <svg class="circuit-svg" viewBox="0 0 1000 800" preserveAspectRatio="none">
          <line v-for="i in 6" :key="'ch'+i" x1="0" :y1="i*120+50" x2="1000" :y2="i*120+50" class="circuit-line h-line"/>
          <line v-for="i in 8" :key="'cv'+i" :x1="i*120+50" y1="0" :x2="i*120+50" y2="800" class="circuit-line v-line"/>
        </svg>
      </div>

      <!-- Data Streams -->
      <div class="data-streams">
        <div v-for="i in 6" :key="'stream'+i" class="data-stream" :style="getStreamStyle(i)">
          <span v-for="j in 20" :key="j" class="stream-char">{{ streamChars[Math.floor(Math.random() * streamChars.length)] }}</span>
        </div>
      </div>

      <!-- Floating Particles -->
      <div class="particles">
        <div v-for="i in 40" :key="i" class="particle" :style="getParticleStyle(i)"></div>
      </div>

      <!-- Shooting Stars -->
      <div class="shooting-stars">
        <div v-for="i in 3" :key="'star'+i" class="shooting-star" :style="getShootingStarStyle(i)"></div>
      </div>

      <!-- Noise Overlay -->
      <div class="noise-overlay">
        <canvas ref="noiseCanvas"></canvas>
      </div>
      <div class="interference-overlay"></div>
    </div>

    <!-- Sidebar -->
    <aside class="sidebar glass">
      <div class="sidebar-header">
        <div class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 48 48" fill="none">
              <circle cx="24" cy="24" r="22" stroke="currentColor" stroke-width="1.5" opacity="0.4"/>
              <circle cx="24" cy="24" r="14" stroke="currentColor" stroke-width="1.5" opacity="0.6"/>
              <circle cx="24" cy="24" r="6" fill="currentColor"/>
            </svg>
          </div>
          <span class="logo-text">智舆云</span>
        </div>
        <button class="collapse-btn" @click="toggleSidebar" :title="sidebarCollapsed ? '展开侧边栏' : '收起侧边栏'">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <template v-if="sidebarCollapsed">
              <polyline points="9 18 15 12 9 6"/>
            </template>
            <template v-else>
              <polyline points="15 18 9 12 15 6"/>
            </template>
          </svg>
        </button>
      </div>

      <nav class="sidebar-nav">
        <template v-for="item in navItems" :key="item.path">
          <div v-if="item.children" class="nav-group">
            <div class="nav-group-label">{{ item.label }}</div>
            <router-link
              v-for="child in item.children"
              :key="child.path"
              :to="child.path"
              class="nav-item"
              :class="{ active: $route.path === child.path }"
            >
              <span class="nav-label">{{ child.label }}</span>
              <div class="nav-indicator"></div>
            </router-link>
          </div>
          <router-link
            v-else
            :to="item.path"
            class="nav-item"
            :class="{ active: $route.path === item.path }"
          >
            <div class="nav-icon" v-html="item.icon"></div>
            <span class="nav-label">{{ item.label }}</span>
            <div class="nav-indicator"></div>
          </router-link>
        </template>
      </nav>

      <div class="sidebar-footer">
        <div class="user-card" @click="showProfileDialog">
          <div class="user-avatar">
            {{ userInitials }}
          </div>
          <div class="user-info">
            <div class="user-name">{{ authStore.userInfo?.username || 'Admin' }}</div>
            <div class="user-role">{{ authStore.userInfo?.roles?.[0] || '管理员' }}</div>
          </div>
        </div>
        <button class="logout-btn" @click="handleLogout" title="退出登录">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
            <polyline points="16 17 21 12 16 7"/>
            <line x1="21" y1="12" x2="9" y2="12"/>
          </svg>
        </button>
      </div>
    </aside>

    <!-- 用户信息对话框 -->
    <el-dialog v-model="profileDialogVisible" title="个人信息" width="450px" class="apple-dialog">
      <div class="profile-content">
        <div class="profile-avatar">
          {{ userInitials }}
        </div>
        <div class="profile-info">
          <div class="info-item">
            <label>用户名</label>
            <span>{{ authStore.userInfo?.username }}</span>
          </div>
          <div class="info-item">
            <label>昵称</label>
            <span>{{ authStore.userInfo?.nickname || '-' }}</span>
          </div>
          <div class="info-item">
            <label>邮箱</label>
            <span>{{ authStore.userInfo?.email || '-' }}</span>
          </div>
          <div class="info-item">
            <label>手机号</label>
            <span>{{ authStore.userInfo?.phone || '-' }}</span>
          </div>
          <div class="info-item">
            <label>角色</label>
            <span>{{ authStore.userInfo?.roles?.[0] || '管理员' }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="profileDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="showChangePasswordDialog">修改密码</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="changePasswordDialogVisible" title="修改密码" width="400px" class="apple-dialog">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="80px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changePasswordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- Main Content -->
    <main class="main-content">
      <header class="top-bar glass">
        <div class="page-title">
          <h2>{{ currentNav?.label || '控制台' }}</h2>
        </div>
        <div class="top-bar-right">
          <div class="time-display">{{ currentTime }}</div>
          <div class="status-dot" :class="{ online: isOnline }"></div>
          <button class="theme-toggle" @click="toggleTheme" :title="themeStore.isDark() ? '切换白天模式' : '切换夜间模式'">
            <svg v-if="themeStore.isDark()" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="12" cy="12" r="5"/>
              <line x1="12" y1="1" x2="12" y2="3"/>
              <line x1="12" y1="21" x2="12" y2="23"/>
              <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/>
              <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/>
              <line x1="1" y1="12" x2="3" y2="12"/>
              <line x1="21" y1="12" x2="23" y2="12"/>
              <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/>
              <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
            </svg>
          </button>
        </div>
      </header>

      <div class="content-area">
        <router-view v-slot="{ Component, route }">
          <transition name="page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useThemeStore } from '../stores/theme'
import { ElMessage } from 'element-plus'
import { resetUserPassword } from '../api/system'
import { getUserMenus } from '../api/permission'

const router = useRouter()
const authStore = useAuthStore()
const themeStore = useThemeStore()
const currentTime = ref('')
const isOnline = ref(navigator.onLine)
const sidebarCollapsed = ref(false)
const isFullscreen = ref(false)
const navItems = ref([])

// Sci-fi effects refs
const noiseCanvas = ref(null)
const noiseAnimationId = ref(null)

// Data stream characters
const streamChars = '01001101010111001010010111001010100101011010101001010101010110100101011010101001010101011010100101011010100101'.split('')

// Sci-fi effect functions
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
  const left = i * 16.67
  const duration = 8 + Math.random() * 4
  const delay = Math.random() * 5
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

function toggleTheme() {
  themeStore.toggleTheme()
}

function toggleSidebar() {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

function toggleFullscreen() {
  isFullscreen.value = !isFullscreen.value
}

const profileDialogVisible = ref(false)
const changePasswordDialogVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref()

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function showProfileDialog() {
  profileDialogVisible.value = true
}

function showChangePasswordDialog() {
  profileDialogVisible.value = false
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  changePasswordDialogVisible.value = true
}

async function handleChangePassword() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  passwordLoading.value = true
  try {
    await resetUserPassword(authStore.userInfo.id, passwordForm.newPassword)
    ElMessage.success('密码修改成功')
    changePasswordDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e.message || '密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

const iconMap = {
  'Monitor': `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/></svg>`,
  'Connection': `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="3"/><path d="M12 1v4M12 19v4M4.22 4.22l2.83 2.83M16.95 16.95l2.83 2.83M1 12h4M19 12h4M4.22 19.78l2.83-2.83M16.95 7.05l2.83-2.83"/></svg>`,
  'Document': `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>`,
  'Setting': `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>`,
  'DocumentCopy': `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>`,
  'Bell': `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>`
}

const defaultIcon = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/></svg>`

async function fetchUserMenus() {
  if (!authStore.userInfo?.id) return

  try {
    const res = await getUserMenus(authStore.userInfo.id)
    if (res.code === 200 && res.data) {
      navItems.value = convertMenusToNavItems(res.data)
    } else {
      navItems.value = getDefaultNavItems()
    }
  } catch (e) {
    console.error('获取用户菜单失败', e)
    navItems.value = getDefaultNavItems()
  }
}

function getIconForPermission(permission) {
  // Try to find icon by permission code or name
  const code = permission.permissionCode?.toLowerCase() || ''
  const name = permission.permissionName || ''

  if (code.includes('dashboard') || name.includes('监控')) {
    return iconMap['Monitor'] || defaultIcon
  }
  if (code.includes('crawler') || code.includes('爬虫') || name.includes('采集')) {
    return iconMap['Connection'] || defaultIcon
  }
  if (code.includes('sentiment') || name.includes('舆情')) {
    return iconMap['Document'] || defaultIcon
  }
  if (code.includes('report') || name.includes('报告')) {
    return iconMap['DocumentCopy'] || defaultIcon
  }
  if (code.includes('alert') || name.includes('告警')) {
    return iconMap['Bell'] || defaultIcon
  }
  if (code.includes('system') || name.includes('系统')) {
    return iconMap['Setting'] || defaultIcon
  }

  // Try to use icon field from backend if available
  if (permission.icon && iconMap[permission.icon]) {
    return iconMap[permission.icon]
  }

  return defaultIcon
}

function convertMenusToNavItems(menus) {
  if (!menus || menus.length === 0) {
    return getDefaultNavItems()
  }

  const nav = []

  for (const menu of menus) {
    if (!menu.permissionName) continue

    // Build the nav item from backend data
    const navItem = {
      path: menu.path || '/',
      label: menu.permissionName,
      icon: getIconForPermission(menu),
      permissionCode: menu.permissionCode
    }

    // Handle children (sub-menus)
    if (menu.children && menu.children.length > 0) {
      navItem.children = menu.children
        .filter(child => child.permissionName)
        .map(child => ({
          path: child.path || '',
          label: child.permissionName,
          permissionCode: child.permissionCode
        }))
    }

    nav.push(navItem)
  }

  return nav
}

function getDefaultNavItems() {
  return [
    { path: '/', label: '控制台', icon: iconMap['Monitor'] || defaultIcon },
    { path: '/crawler', label: '数据采集', icon: iconMap['Connection'] || defaultIcon },
    { path: '/sentiment', label: '舆情分析', icon: iconMap['Document'] || defaultIcon },
    { path: '/alert', label: '告警管理', icon: iconMap['Bell'] || defaultIcon },
    { path: '/report', label: '报告管理', icon: iconMap['DocumentCopy'] || defaultIcon },
    {
      path: '/system',
      label: '系统管理',
      icon: iconMap['Setting'] || defaultIcon,
      children: [
        { path: '/system/user', label: '用户管理' },
        { path: '/system/role', label: '角色管理' },
        { path: '/system/menu', label: '菜单管理' },
        { path: '/settings', label: '系统配置' }
      ]
    }
  ]
}

const currentNav = computed(() => {
  const path = router.currentRoute.value.path
  let found = navItems.value.find(item => item.path === path)
  if (found) return found

  for (const item of navItems.value) {
    if (item.children) {
      found = item.children.find(child => child.path === path)
      if (found) return item
    }
  }
  return null
})

const userInitials = computed(() => {
  const name = authStore.userInfo?.username || 'A'
  return name.charAt(0).toUpperCase()
})

let timeInterval
function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
}

async function handleLogout() {
  await authStore.logout()
  router.push('/login')
}

onMounted(async () => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  window.addEventListener('online', () => isOnline.value = true)
  window.addEventListener('offline', () => isOnline.value = false)

  await authStore.fetchUserInfo()
  await fetchUserMenus()

  themeStore.initTheme()
  themeStore.watchSystemTheme()

  // Initialize sci-fi noise effect
  initNoise()
})

watch(() => authStore.userInfo, (newInfo) => {
  if (newInfo?.id) {
    fetchUserMenus()
  }
}, { immediate: true })

onUnmounted(() => {
  clearInterval(timeInterval)
  cleanupNoise()
})
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: var(--gradient-bg);
  position: relative;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.animated-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
  z-index: 0;
}

/* Grid Background */
.grid-bg {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, transparent 98%, rgba(0, 240, 255, 0.02) 100%),
    linear-gradient(0deg, transparent 98%, rgba(0, 240, 255, 0.02) 100%);
  background-size: 50px 50px;
}

.grid-lines {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at center, transparent 0%, transparent 70%);
}

/* Scan Line Effect */
.scan-line {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    transparent 0%,
    rgba(0, 240, 255, 0.05) 50%,
    transparent 100%
  );
  background-size: 100% 4px;
  animation: scanMove 8s linear infinite;
  pointer-events: none;
}

@keyframes scanMove {
  0% { transform: translateY(-100%); }
  100% { transform: translateY(100vh); }
}

/* Ambient Light Orbs */
.ambient-lighting {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.light-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.08;
  animation: orbFloat 15s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: var(--color-accent);
  top: -100px;
  left: -100px;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: var(--color-info);
  bottom: -50px;
  right: -50px;
  animation-delay: -3s;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: var(--color-success);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -7s;
}

.orb-4 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, var(--color-accent), var(--color-info));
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

/* Circuit Network */
.circuit-network {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.1;
}

.circuit-svg {
  width: 100%;
  height: 100%;
}

.circuit-line {
  stroke: var(--color-accent);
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

/* Data Streams */
.data-streams {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
  opacity: 0.05;
}

.data-stream {
  position: absolute;
  top: -20px;
  font-family: inherit;
  font-size: 0.7rem;
  color: var(--color-accent);
  white-space: nowrap;
  animation: streamMove 12s linear infinite;
  text-shadow: 0 0 5px var(--color-accent);
}

@keyframes streamMove {
  0% { transform: translateY(-100vh); }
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
  background: var(--color-accent);
  border-radius: 50%;
  opacity: 0.4;
  animation: particleFloat linear infinite;
  box-shadow: 0 0 6px var(--color-accent);
}

@keyframes particleFloat {
  0%, 100% { transform: translateY(0) translateX(0); opacity: 0.4; }
  25% { transform: translateY(-20px) translateX(10px); opacity: 0.6; }
  50% { transform: translateY(-10px) translateX(-5px); opacity: 0.3; }
  75% { transform: translateY(-30px) translateX(15px); opacity: 0.5; }
}

.particle::after {
  content: '';
  position: absolute;
  width: 150%;
  height: 150%;
  background: var(--color-accent);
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
  background: linear-gradient(90deg, var(--color-accent), transparent);
  border-radius: 50%;
  animation: shoot linear infinite;
  box-shadow: 0 0 10px var(--color-accent), 0 0 20px var(--color-accent);
}

@keyframes shoot {
  0% { transform: translateX(0) translateY(0); opacity: 1; }
  70% { opacity: 1; }
  100% { transform: translateX(400px) translateY(200px); opacity: 0; }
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
    rgba(0, 240, 255, 0.02) 2px,
    rgba(0, 240, 255, 0.02) 4px
  );
  animation: interference 0.1s linear infinite;
  z-index: 6;
}

@keyframes interference {
  0% { transform: translateY(0); }
  100% { transform: translateY(4px); }
}

.sidebar {
  width: 260px;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 16px;
  left: 16px;
  bottom: 16px;
  z-index: 100;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 20px !important;
  overflow: hidden;
  box-shadow: none !important;
}

.layout.sidebar-collapsed .sidebar {
  width: 80px;
}

.layout.sidebar-collapsed .sidebar .logo-text,
.layout.sidebar-collapsed .sidebar .nav-label,
.layout.sidebar-collapsed .sidebar .nav-group-label,
.layout.sidebar-collapsed .sidebar .user-info {
  display: none;
}

.layout.sidebar-collapsed .sidebar .logout-btn {
  opacity: 0;
  pointer-events: none;
}

.layout.sidebar-collapsed .sidebar .nav-item {
  padding: var(--spacing-3);
  justify-content: center;
}

.layout.sidebar-collapsed .sidebar .nav-group .nav-item {
  padding-left: var(--spacing-3);
}

.layout.sidebar-collapsed .sidebar .sidebar-header {
  justify-content: center;
  padding: var(--spacing-6) var(--spacing-3);
}

.layout.sidebar-collapsed .sidebar .user-card {
  justify-content: center;
  padding: 0;
}

.layout.fullscreen .sidebar {
  display: none;
}

.layout.fullscreen .main-content {
  margin-left: 0 !important;
  max-width: 100vw !important;
  padding: 0;
}

.layout.fullscreen .top-bar {
  display: none;
}

.sidebar-header {
  padding: var(--spacing-6) var(--spacing-5);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.logo-icon {
  width: 42px;
  height: 42px;
  background: var(--color-accent);
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px var(--color-accent-light);
}

.logo-icon svg {
  width: 26px;
  height: 26px;
  color: white;
}

.collapse-btn {
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  color: var(--color-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.collapse-btn:hover {
  background: var(--color-accent-light);
  border-color: var(--color-accent);
  color: var(--color-accent);
  transform: scale(1.05);
}

.collapse-btn svg {
  width: 16px;
  height: 16px;
}

.logo-text {
  font-family: var(--font-serif);
  font-size: var(--font-size-title3);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  letter-spacing: 3px;
}

.sidebar-nav {
  flex: 1;
  padding: var(--spacing-3);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1);
  overflow-y: auto;
}

.nav-group {
  margin-bottom: var(--spacing-2);
  max-height: calc(100vh - 300px);
  overflow-y: auto;
}

.nav-group-label {
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 1.5px;
  padding: var(--spacing-3) var(--spacing-4) var(--spacing-2);
}

.nav-group .nav-item {
  padding-left: var(--spacing-9);
  font-size: var(--font-size-footnote);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-3) var(--spacing-4);
  border-radius: var(--radius-large);
  text-decoration: none;
  color: var(--color-text-secondary);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
  margin-bottom: var(--spacing-1);
}

.nav-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 0;
  height: 0;
  background: var(--color-accent);
  border-radius: 0 var(--radius-small) var(--radius-small) 0;
  opacity: 0;
  transition: all var(--transition-fast);
}

.nav-item:hover {
  color: var(--color-text);
  background: var(--color-accent-light);
}

.nav-item:hover::before {
  width: 3px;
  height: 50%;
  opacity: 0.6;
}

.nav-item.active {
  color: var(--color-accent);
  background: var(--color-accent-light);
}

.nav-item.active::before {
  width: 3px;
  height: 70%;
  opacity: 1;
  box-shadow: 0 0 12px var(--color-accent);
}

.nav-item.active .nav-icon {
  color: var(--color-accent);
}

.nav-indicator {
  position: absolute;
  right: -20px;
  width: 4px;
  height: 24px;
  background: var(--color-accent);
  border-radius: 2px;
  opacity: 0;
  transition: all var(--transition-fast);
  box-shadow: 0 0 10px var(--color-accent);
}

.nav-item.active .nav-indicator {
  right: var(--spacing-2);
  opacity: 1;
}

.nav-icon {
  width: 22px;
  height: 22px;
  flex-shrink: 0;
  transition: all var(--transition-fast);
}

.nav-icon :deep(svg) {
  width: 100%;
  height: 100%;
}

.nav-label {
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-medium);
  white-space: nowrap;
}

.sidebar-footer {
  padding: var(--spacing-4);
  border-top: 1px solid var(--color-border-subtle);
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.user-card {
  flex: 1;
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  cursor: pointer;
  transition: all var(--transition-fast);
  padding: var(--spacing-2);
  border-radius: var(--radius-large);
}

.user-card:hover {
  background: var(--color-surface-hover);
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: var(--color-accent);
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-callout);
  font-weight: var(--font-weight-semibold);
  color: #fff;
  box-shadow: 0 4px 12px var(--color-accent-light);
}

.user-name {
  font-size: var(--font-size-subhead);
  color: var(--color-text);
  font-weight: var(--font-weight-semibold);
}

.user-role {
  font-size: var(--font-size-micro);
  color: var(--color-text-muted);
}

.logout-btn {
  width: 40px;
  height: 40px;
  background: var(--color-danger-light);
  border: 1px solid var(--color-danger);
  border-radius: var(--radius-medium);
  color: var(--color-danger);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}

.logout-btn:hover {
  background: var(--color-danger);
  transform: scale(1.05);
  box-shadow: 0 4px 15px var(--color-danger-light);
}

.logout-btn svg {
  width: 18px;
  height: 18px;
}

.main-content {
  flex: 1;
  margin-left: 276px;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  max-width: calc(100vw - 292px);
  position: relative;
  z-index: 1;
}

.layout.sidebar-collapsed .main-content {
  margin-left: 96px;
  max-width: calc(100vw - 112px);
}

.top-bar {
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-8);
  position: sticky;
  top: var(--spacing-4);
  z-index: 50;
  margin: var(--spacing-4) var(--spacing-4) 0;
  border-radius: var(--radius-large) !important;
}

.page-title h2 {
  font-size: var(--font-size-title3);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  margin: 0;
}

.top-bar-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-5);
}

.time-display {
  font-size: var(--font-size-subhead);
  color: var(--color-text-muted);
  font-variant-numeric: tabular-nums;
  font-weight: var(--font-weight-medium);
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--color-danger);
  transition: all var(--transition-fast);
  box-shadow: 0 0 0 3px var(--color-danger-light);
}

.status-dot.online {
  background: var(--color-success);
  box-shadow: 0 0 0 3px var(--color-success-light), 0 0 12px var(--color-success);
  animation: pulseGlow 2s ease-in-out infinite;
}

@keyframes pulseGlow {
  0%, 100% { box-shadow: 0 0 0 3px var(--color-success-light), 0 0 12px var(--color-success); }
  50% { box-shadow: 0 0 0 5px var(--color-success-light), 0 0 20px var(--color-success); }
}

.theme-toggle {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  color: var(--color-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.theme-toggle:hover {
  background: var(--color-accent-light);
  border-color: var(--color-accent);
  color: var(--color-accent);
  transform: scale(1.05);
}

.theme-toggle svg {
  width: 18px;
  height: 18px;
}

.content-area {
  flex: 1;
  width: 100%;
  padding: var(--spacing-6);
  overflow-y: auto;
  box-sizing: border-box;
}

.layout.fullscreen .content-area {
  padding: 0;
}

/* Page Transitions */
.page-enter-active {
  transition: opacity 0.4s cubic-bezier(0.4, 0, 0.2, 1),
              transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-leave-active {
  transition: opacity 0.3s cubic-bezier(0.4, 0, 0.2, 1),
              transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* Smooth scroll */
html {
  scroll-behavior: smooth;
}

/* Apple Dialog */
:deep(.apple-dialog) {
  border-radius: var(--radius-large) !important;
  overflow: hidden;
}

:deep(.apple-dialog .el-dialog__header) {
  background: linear-gradient(135deg, var(--color-accent-light), transparent);
  padding: var(--spacing-5) var(--spacing-6) !important;
  margin: 0 !important;
  border-bottom: 1px solid var(--color-border-subtle);
}

:deep(.apple-dialog .el-dialog__body) {
  padding: var(--spacing-7) var(--spacing-6) !important;
}

:deep(.apple-dialog .el-dialog__footer) {
  padding: var(--spacing-4) var(--spacing-6) !important;
  border-top: 1px solid var(--color-border-subtle);
}

/* Profile */
.profile-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: var(--spacing-3) 0;
}

.profile-avatar {
  width: 90px;
  height: 90px;
  background: var(--color-accent);
  border-radius: var(--spacing-5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-title2);
  font-weight: var(--font-weight-bold);
  color: #fff;
  margin-bottom: var(--spacing-6);
  box-shadow: 0 8px 25px var(--color-accent-light);
}

.profile-info {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: var(--spacing-3) 0;
  border-bottom: 1px solid var(--color-border-subtle);
  transition: background var(--transition-fast);
}

.info-item:hover {
  background: var(--color-surface-hover);
  margin: 0 calc(var(--spacing-3) * -1);
  padding-left: var(--spacing-3);
  padding-right: var(--spacing-3);
  border-radius: var(--radius-medium);
}

.info-item:last-child {
  border-bottom: none;
}

.info-item label {
  color: var(--color-text-muted);
  font-size: var(--font-size-subhead);
}

.info-item span {
  color: var(--color-text);
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-medium);
}

/* Responsive */
@media (max-width: 1024px) {
  .sidebar {
    width: var(--sidebar-collapsed-width);
  }

  .sidebar .logo-text,
  .sidebar .nav-label,
  .sidebar .nav-group-label,
  .sidebar .user-info {
    display: none;
  }

  .sidebar .logout-btn {
    opacity: 0;
    pointer-events: none;
  }

  .sidebar .nav-item {
    padding: var(--spacing-3);
    justify-content: center;
  }

  .sidebar .nav-group .nav-item {
    padding-left: var(--spacing-3);
  }

  .sidebar .sidebar-header {
    justify-content: center;
    padding: var(--spacing-6) var(--spacing-3);
  }

  .sidebar .user-card {
    justify-content: center;
    padding: 0;
  }

  .main-content {
    margin-left: 96px;
    max-width: calc(100vw - 112px);
  }
}

@media (max-width: 768px) {
  .sidebar {
    display: none;
  }

  .main-content {
    margin-left: 0 !important;
    max-width: 100vw !important;
  }

  .top-bar {
    margin: var(--spacing-2);
    padding: 0 var(--spacing-4);
  }

  .content-area {
    padding: var(--spacing-4);
  }
}
</style>
