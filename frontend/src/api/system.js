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
    if (err.response?.status === 403) {
      // 权限不足，不跳转，但返回错误信息让页面显示具体提示
      const errorData = err.response?.data
      if (errorData && typeof errorData === 'object') {
        return Promise.reject(errorData)
      }
      return Promise.reject({ code: 403, message: '权限不足，拒绝访问' })
    }
    return Promise.reject(err.response?.data || err)
  }
)

// ============ 用户管理 ============
export const getUserList = () => instance.get('/api/admin/users')
export const getUserById = (id) => instance.get(`/api/admin/users/${id}`)
export const createUser = (data) => instance.post('/api/admin/users', data)
export const updateUser = (id, data) => instance.put(`/api/admin/users/${id}`, data)
export const deleteUser = (id) => instance.delete(`/api/admin/users/${id}`)
export const resetUserPassword = (id, newPassword) => instance.put(`/api/admin/users/${id}/password`, null, { params: { newPassword } })
export const assignUserRoles = (id, roleIds) => instance.put(`/api/admin/users/${id}/roles`, roleIds)

// ============ 角色管理 ============
export const getRoleList = () => instance.get('/api/admin/roles')
export const getRoleById = (id) => instance.get(`/api/admin/roles/${id}`)
export const createRole = (data) => instance.post('/api/admin/roles', data)
export const updateRole = (id, data) => instance.put(`/api/admin/roles/${id}`, data)
export const deleteRole = (id) => instance.delete(`/api/admin/roles/${id}`)
export const assignRolePermissions = (id, permissionIds) => instance.put(`/api/admin/roles/${id}/permissions`, permissionIds)

// ============ 菜单管理 ============
export const getMenuTree = () => instance.get('/api/admin/menus/tree')
export const getMenuById = (id) => instance.get(`/api/admin/menus/${id}`)
export const createMenu = (data) => instance.post('/api/admin/menus', data)
export const updateMenu = (id, data) => instance.put(`/api/admin/menus/${id}`, data)
export const deleteMenu = (id) => instance.delete(`/api/admin/menus/${id}`)

// ============ 系统配置 ============
export const getAllConfigs = () => instance.get('/api/config/all')
export const getConfigsByType = (type) => instance.get(`/api/config/type/${type}`)
export const getConfigValue = (key) => instance.get(`/api/config/${key}`)
export const getConfigsByPrefix = (prefix) => instance.get(`/api/config/prefix/${prefix}`)
export const updateConfig = (key, value) => instance.put('/api/config', { configKey: key, configValue: value })
export const batchUpdateConfigs = (configs) => instance.put('/api/config/batch', { configs })
export const getConfigHistory = (key, limit) => instance.get(`/api/config/history/${key}`, { params: { limit } })
export const refreshCache = () => instance.post('/api/config/refresh')

export default instance
