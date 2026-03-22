<template>
  <div class="layout" :class="{ 'sidebar-collapsed': sidebarCollapsed, 'fullscreen': isFullscreen }">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <svg viewBox="0 0 48 48" fill="none">
            <circle cx="24" cy="24" r="22" stroke="currentColor" stroke-width="1.5" opacity="0.4"/>
            <circle cx="24" cy="24" r="14" stroke="currentColor" stroke-width="1.5" opacity="0.6"/>
            <circle cx="24" cy="24" r="6" fill="currentColor"/>
          </svg>
          <span class="logo-text">智舆云</span>
        </div>
        <button class="collapse-btn" @click="toggleSidebar" :title="sidebarCollapsed ? '展开侧边栏' : '收起侧边栏'">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <template v-if="sidebarCollapsed">
              <line x1="5" y1="12" x2="19" y2="12"/>
              <polyline points="12 5 19 12 12 19"/>
            </template>
            <template v-else>
              <line x1="19" y1="12" x2="5" y2="12"/>
              <polyline points="12 19 5 12 12 5"/>
            </template>
          </svg>
        </button>
      </div>

      <nav class="sidebar-nav">
        <template v-for="item in navItems" :key="item.path">
          <!-- 有子菜单的父菜单 -->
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
          <!-- 普通菜单项 -->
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
    <el-dialog v-model="profileDialogVisible" title="个人信息" width="450px">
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
    <el-dialog v-model="changePasswordDialogVisible" title="修改密码" width="400px">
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
      <header class="top-bar">
        <div class="page-title">
          <h2>{{ currentNav?.label || '控制台' }}</h2>
        </div>
        <div class="top-bar-right">
          <div class="time-display">{{ currentTime }}</div>
          <div class="status-dot" :class="{ online: isOnline }"></div>
          <button class="theme-toggle" @click="toggleTheme" :title="isDark ? '切换白天模式' : '切换夜间模式'">
            <svg v-if="isDark" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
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
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'
import { resetUserPassword } from '../api/system'

const router = useRouter()
const authStore = useAuthStore()
const currentTime = ref('')
const isOnline = ref(navigator.onLine)
const sidebarCollapsed = ref(false)
const isDark = ref(true)
const isFullscreen = ref(false)

function toggleTheme() {
  isDark.value = !isDark.value
  document.documentElement.setAttribute('data-theme', isDark.value ? 'dark' : 'light')
  localStorage.setItem('theme', isDark.value ? 'dark' : 'light')
}

function toggleSidebar() {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

function toggleFullscreen() {
  isFullscreen.value = !isFullscreen.value
}

// 用户信息对话框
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

const navItems = [
  {
    path: '/',
    label: '控制台',
    icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/></svg>`
  },
  {
    path: '/crawler',
    label: '数据采集',
    icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="3"/><path d="M12 1v4M12 19v4M4.22 4.22l2.83 2.83M16.95 16.95l2.83 2.83M1 12h4M19 12h4M4.22 19.78l2.83-2.83M16.95 7.05l2.83-2.83"/></svg>`
  },
  {
    path: '/sentiment',
    label: '舆情分析',
    icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>`
  },
  {
    path: '/alert',
    label: '告警管理',
    icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>`
  },
  {
    path: '/report',
    label: '报告管理',
    icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>`
  },
  {
    path: '/system',
    label: '系统管理',
    icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L2 7l10 5 10-5-10-5z"/><path d="M2 17l10 5 10-5"/><path d="M2 12l10 5 10-5"/></svg>`,
    children: [
      { path: '/system/user', label: '用户管理' },
      { path: '/system/role', label: '角色管理' },
      { path: '/system/menu', label: '菜单管理' },
      { path: '/settings', label: '系统配置' }
    ]
  }
]

const currentNav = computed(() => navItems.find(item => item.path === router.currentRoute.value.path))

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

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  window.addEventListener('online', () => isOnline.value = true)
  window.addEventListener('offline', () => isOnline.value = false)
  authStore.fetchUserInfo()
  // Initialize theme from localStorage
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme) {
    isDark.value = savedTheme === 'dark'
    document.documentElement.setAttribute('data-theme', savedTheme)
  }
})

onUnmounted(() => {
  clearInterval(timeInterval)
})
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg);
  transition: all 0.3s ease;
}

.sidebar {
  width: 240px;
  background: var(--color-sidebar-bg);
  border-right: 1px solid var(--color-sidebar-border);
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  transition: width 0.3s ease, background 0.3s ease;
}

/* 侧边栏收起状态 */
.layout.sidebar-collapsed .sidebar {
  width: 64px;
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
  padding: 12px;
  justify-content: center;
}

.layout.sidebar-collapsed .sidebar .nav-group .nav-item {
  padding-left: 12px;
}

.layout.sidebar-collapsed .sidebar .sidebar-header {
  justify-content: center;
  padding: 28px 12px;
}

.layout.sidebar-collapsed .sidebar .user-card {
  justify-content: center;
  padding: 0;
}

.layout.sidebar-collapsed .collapse-btn {
  margin-left: 0;
}

/* 全屏模式 */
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
  padding: 28px 24px;
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-btn {
  width: 28px;
  height: 28px;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 6px;
  color: var(--color-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  margin-left: 8px;
  flex-shrink: 0;
}

.collapse-btn:hover {
  background: var(--color-nav-hover);
  color: var(--color-primary);
}

.collapse-btn svg {
  width: 16px;
  height: 16px;
}

.logo svg {
  width: 36px;
  height: 36px;
  color: var(--color-primary);
}

.logo-text {
  font-family: 'Noto Serif SC', 'SimHei', serif;
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text);
  letter-spacing: 4px;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-group {
  margin-bottom: 8px;
}

.nav-group-label {
  font-size: 11px;
  font-weight: 600;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
  padding: 8px 16px 4px;
  margin-top: 8px;
}

.nav-group .nav-item {
  padding-left: 32px;
  font-size: 13px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 10px;
  text-decoration: none;
  color: var(--color-text-muted);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.nav-item:hover {
  color: var(--color-text-secondary);
  background: var(--color-nav-hover);
}

.nav-item.active {
  color: var(--color-primary);
  background: var(--color-nav-active);
}

.nav-indicator {
  position: absolute;
  right: -20px;
  width: 4px;
  height: 24px;
  background: var(--color-primary);
  border-radius: 2px;
  opacity: 0;
  transition: all 0.3s ease;
}

.nav-item.active .nav-indicator {
  right: 8px;
  opacity: 1;
}

.nav-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.nav-icon :deep(svg) {
  width: 100%;
  height: 100%;
}

.nav-label {
  font-size: 14px;
  font-weight: 500;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-card {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, var(--color-primary-hover), var(--color-primary));
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.user-name {
  font-size: 13px;
  color: var(--color-text);
  font-weight: 500;
}

.user-role {
  font-size: 11px;
  color: var(--color-text-muted);
}

.logout-btn {
  width: 36px;
  height: 36px;
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 8px;
  color: #ef4444;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.logout-btn:hover {
  background: rgba(239, 68, 68, 0.2);
}

.logout-btn svg {
  width: 16px;
  height: 16px;
}

.main-content {
  flex: 1;
  margin-left: 240px;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.3s ease;
  max-width: calc(100vw - 240px);
}

/* 侧边栏收起时右侧内容正常显示 */
.layout.sidebar-collapsed .main-content {
  margin-left: 64px;
  max-width: calc(100vw - 64px);
}

.top-bar {
  height: 64px;
  background: var(--color-topbar-bg);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  position: sticky;
  top: 0;
  z-index: 50;
}

.page-title h2 {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text);
  margin: 0;
}

.top-bar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.time-display {
  font-size: 13px;
  color: var(--color-text-muted);
  font-variant-numeric: tabular-nums;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #ef4444;
  transition: background 0.3s ease;
}

.status-dot.online {
  background: #22c55e;
  box-shadow: 0 0 8px rgba(34, 197, 94, 0.5);
}

.theme-toggle {
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 6px;
  color: var(--color-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.theme-toggle:hover {
  background: var(--color-nav-hover);
  color: var(--color-primary);
}

.theme-toggle svg {
  width: 16px;
  height: 16px;
}

.content-area {
  flex: 1;
  width: 100%;
  padding: 24px 32px;
  overflow-y: auto;
  box-sizing: border-box;
}

.layout.fullscreen .content-area {
  padding: 0;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 用户卡片可点击 */
.user-card {
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-card:hover {
  opacity: 0.8;
}

/* 个人信息对话框 */
.profile-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.profile-avatar {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, var(--color-primary-hover), var(--color-primary));
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 20px;
}

.profile-info {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid var(--color-border);
}

.info-item label {
  color: var(--color-text-muted);
  font-size: 13px;
}

.info-item span {
  color: var(--color-text);
  font-size: 13px;
}
</style>
