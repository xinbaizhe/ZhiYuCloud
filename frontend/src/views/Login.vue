<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="grid-overlay"></div>
      <div class="glow-orb orb1"></div>
      <div class="glow-orb orb2"></div>
    </div>

    <div class="login-card">
      <div class="login-header">
        <div class="logo-mark">
          <svg viewBox="0 0 48 48" fill="none">
            <circle cx="24" cy="24" r="22" stroke="currentColor" stroke-width="2" opacity="0.3"/>
            <circle cx="24" cy="24" r="16" stroke="currentColor" stroke-width="2" opacity="0.5"/>
            <circle cx="24" cy="24" r="8" fill="currentColor"/>
            <path d="M24 2v8M24 38v8M2 24h8M38 24h8" stroke="currentColor" stroke-width="2" opacity="0.4"/>
          </svg>
        </div>
        <h1 class="title">智舆云</h1>
        <p class="subtitle">Sentiment Monitoring Platform</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="login-form" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
            </div>
            <input v-model="form.username" placeholder="用户名 / Username" autocomplete="username"/>
          </div>
        </el-form-item>

        <el-form-item prop="password">
          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <rect x="3" y="11" width="18" height="11" rx="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
            </div>
            <input v-model="form.password" type="password" placeholder="密码 / Password" autocomplete="current-password"/>
          </div>
        </el-form-item>

        <el-button type="primary" native-type="submit" :loading="loading" class="login-btn">
          <span v-if="!loading">登 录</span>
          <span v-else>验证中...</span>
        </el-button>
      </el-form>

      <div class="login-footer">
        <span class="version">v1.0.0</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #030712;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.grid-overlay {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(20, 184, 166, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(20, 184, 166, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
}

.glow-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.15;
}

.orb1 {
  width: 600px;
  height: 600px;
  background: #14b8a6;
  top: -200px;
  left: -200px;
  animation: pulse 8s ease-in-out infinite;
}

.orb2 {
  width: 500px;
  height: 500px;
  background: #0ea5e9;
  bottom: -200px;
  right: -200px;
  animation: pulse 10s ease-in-out infinite reverse;
}

@keyframes pulse {
  0%, 100% { opacity: 0.1; transform: scale(1); }
  50% { opacity: 0.2; transform: scale(1.1); }
}

.login-card {
  position: relative;
  z-index: 10;
  width: 420px;
  padding: 48px;
  background: rgba(15, 23, 42, 0.8);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(20, 184, 166, 0.15);
  border-radius: 16px;
  box-shadow:
    0 0 60px rgba(20, 184, 166, 0.1),
    0 25px 50px -12px rgba(0, 0, 0, 0.5);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-mark {
  width: 64px;
  height: 64px;
  margin: 0 auto 20px;
  color: #14b8a6;
  animation: rotate 20s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.title {
  font-family: 'Noto Serif SC', 'SimHei', serif;
  font-size: 36px;
  font-weight: 700;
  color: #f1f5f9;
  margin: 0;
  letter-spacing: 8px;
}

.subtitle {
  font-size: 12px;
  color: rgba(148, 163, 184, 0.6);
  margin-top: 8px;
  letter-spacing: 3px;
  text-transform: uppercase;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
}

.input-group {
  display: flex;
  align-items: center;
  width: 100%;
  background: rgba(30, 41, 59, 0.6);
  border: 1px solid rgba(51, 65, 85, 0.5);
  border-radius: 10px;
  padding: 0 16px;
  height: 52px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.input-group:focus-within {
  border-color: #14b8a6;
  box-shadow: 0 0 0 3px rgba(20, 184, 166, 0.1);
}

.input-icon {
  width: 20px;
  height: 20px;
  color: #64748b;
  flex-shrink: 0;
  margin-right: 12px;
}

.input-group input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  font-size: 15px;
  color: #f1f5f9;
  height: 100%;
}

.input-group input::placeholder {
  color: #475569;
}

/* 确保 el-form-item 的表单项也占满宽度 */
:deep(.el-form-item) {
  margin-bottom: 0;
}

:deep(.el-form-item__content) {
  width: 100%;
}

.login-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #0d9488, #14b8a6) !important;
  border: none !important;
  border-radius: 10px !important;
  font-size: 16px !important;
  font-weight: 600 !important;
  letter-spacing: 6px !important;
  color: #fff !important;
  cursor: pointer;
  transition: all 0.3s ease !important;
  margin-top: 8px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(20, 184, 166, 0.3) !important;
}

.login-btn:active {
  transform: translateY(0);
}

.login-footer {
  margin-top: 32px;
  text-align: center;
}

.version {
  font-size: 11px;
  color: rgba(148, 163, 184, 0.3);
  letter-spacing: 2px;
}
</style>
