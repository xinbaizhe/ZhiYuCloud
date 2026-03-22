import axios from 'axios'

const instance = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 30000
})

instance.interceptors.request.use(config => {
  const token = localStorage.getItem('zhiyu_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

instance.interceptors.response.use(
  res => res.data,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('zhiyu_token')
      window.location.href = '/login'
    }
    // 返回 response.data 以便调用者获取正确的错误信息
    return Promise.reject(err.response?.data || err)
  }
)

export const login = (data) => instance.post('/api/auth/login', data)
export const register = (data) => instance.post('/api/auth/register', data)
export const logout = (token) => instance.post('/api/auth/logout', {}, { headers: { Authorization: `Bearer ${token}` } })
export const getUserInfo = () => instance.get('/api/auth/userinfo')

export default instance
