import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, register as apiRegister, logout as apiLogout, getUserInfo as apiGetUserInfo } from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('zhiyu_token') || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(username, password) {
    const res = await apiLogin({ username, password })
    if (res.code === 200 || res.code === 0) {
      token.value = res.data.token
      localStorage.setItem('zhiyu_token', res.data.token)
      return res.data
    }
    throw new Error(res.message || '登录失败')
  }

  async function register(data) {
    const res = await apiRegister(data)
    return res
  }

  async function logout() {
    try {
      await apiLogout(token.value)
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('zhiyu_token')
    }
  }

  async function fetchUserInfo() {
    if (!token.value) return
    const res = await apiGetUserInfo()
    if (res.code === 200 || res.code === 0) {
      userInfo.value = res.data
    }
    return res
  }

  return { token, userInfo, isLoggedIn, login, register, logout, fetchUserInfo }
})
