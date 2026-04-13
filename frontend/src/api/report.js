import axios from './auth'

export const getReportList = (params) => axios.get('/api/report/list', { params })
export const getReportById = (id) => axios.get(`/api/report/${id}`)
export const generateReport = (data) => axios.post('/api/report/generate', data)
export const downloadReport = (id) => axios.get(`/api/report/download/${id}`)
export const deleteReport = (id) => axios.delete(`/api/report/${id}`)
export const getReportStats = () => axios.get('/api/report/stats')