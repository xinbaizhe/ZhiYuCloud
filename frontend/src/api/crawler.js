import axios from './auth'

export const getCrawlerStatus = (spiderName) => axios.get(`/api/crawler/status/${spiderName}`)
export const getCrawlerStats = (spiderName) => axios.get(`/api/crawler/stats/${spiderName}`)
export const startCrawler = (spiderName) => axios.post(`/api/crawler/start/${spiderName}`)
export const stopCrawler = (spiderName) => axios.post(`/api/crawler/stop/${spiderName}`)
export const getCrawlerList = () => axios.get('/api/crawler/list')
