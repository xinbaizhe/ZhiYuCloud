import axios from './auth'

export const getSentimentList = (params) => axios.get('/api/sentiment/list', { params })
export const getSentimentTrend = (params) => axios.get('/api/sentiment/trend', { params })
export const getSentimentStats = () => axios.get('/api/sentiment/stats')
export const getHotTopics = () => axios.get('/api/sentiment/hot-topics')
export const deleteSentiment = (id) => axios.delete(`/api/sentiment/${id}`)
