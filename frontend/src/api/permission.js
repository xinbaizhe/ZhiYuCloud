import axios from './auth'

/**
 * 获取用户菜单权限
 * @param {number} userId - 用户ID
 * @returns {Promise} 菜单树形结构
 */
export const getUserMenus = (userId) => axios.get(`/api/admin/menus/user/${userId}`)

/**
 * 获取所有菜单树
 * @returns {Promise} 菜单树形结构
 */
export const getMenuTree = () => axios.get('/api/admin/menus/tree')

/**
 * 获取菜单详情
 * @param {number} id - 菜单ID
 * @returns {Promise} 菜单详情
 */
export const getMenuById = (id) => axios.get(`/api/admin/menus/${id}`)

/**
 * 创建菜单
 * @param {Object} data - 菜单数据
 * @returns {Promise}
 */
export const createMenu = (data) => axios.post('/api/admin/menus', data)

/**
 * 更新菜单
 * @param {number} id - 菜单ID
 * @param {Object} data - 菜单数据
 * @returns {Promise}
 */
export const updateMenu = (id, data) => axios.put(`/api/admin/menus/${id}`, data)

/**
 * 删除菜单
 * @param {number} id - 菜单ID
 * @returns {Promise}
 */
export const deleteMenu = (id) => axios.delete(`/api/admin/menus/${id}`)