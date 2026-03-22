import axios from './auth'

export const getAlertRules = () => axios.get('/api/alert/rules')
export const createAlertRule = (data) => axios.post('/api/alert/rules', data)
export const updateAlertRule = (id, data) => axios.put(`/api/alert/rules/${id}`, data)
export const deleteAlertRule = (id) => axios.delete(`/api/alert/rules/${id}`)
export const getAlertHistory = (params) => axios.get('/api/alert/history', { params })
export const getAlertStats = () => axios.get('/api/alert/stats')
