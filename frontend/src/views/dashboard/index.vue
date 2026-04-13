<template>
  <div class="dashboard" :class="{ 'dashboard-fullscreen': isFullscreen }">
    <!-- Fullscreen Toggle -->
    <button class="fullscreen-btn" @click="toggleFullscreen" :title="isFullscreen ? '退出全屏' : '全屏'">
      <svg v-if="!isFullscreen" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <polyline points="15 3 21 3 21 9"/>
        <polyline points="9 21 3 21 3 15"/>
        <line x1="21" y1="3" x2="14" y2="10"/>
        <line x1="3" y1="21" x2="10" y2="14"/>
      </svg>
      <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <polyline points="4 14 10 14 10 20"/>
        <polyline points="20 10 14 10 14 4"/>
        <line x1="10" y1="14" x2="3" y2="21"/>
        <line x1="21" y1="3" x2="14" y2="10"/>
      </svg>
    </button>

    <!-- Stats Cards -->
    <div class="stats-grid">
      <template v-if="isLoading">
        <div v-for="i in 4" :key="i" class="stat-card-skeleton apple-card"></div>
      </template>
      <template v-else>
        <div
          v-for="(stat, i) in stats"
          :key="i"
          class="stat-card apple-card"
          :style="{ animationDelay: i * 100 + 'ms' }"
        >
          <div class="stat-glow" :style="{ background: stat.color }"></div>
          <div class="stat-icon" :style="{ color: stat.color }" :class="getStatIconClass(stat.color)" v-html="stat.icon"></div>
          <div class="stat-info">
            <div class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
          <div class="stat-trend" :class="stat.trend >= 0 ? 'up' : 'down'">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="trend-icon">
              <polyline v-if="stat.trend >= 0" points="18 15 12 9 6 15"/>
              <polyline v-else points="6 9 12 15 18 9"/>
            </svg>
            {{ Math.abs(stat.trend) }}%
          </div>
          <SparklineChart
            v-if="stat.trendData.length > 0"
            :data="stat.trendData"
            :color="stat.color"
            :width="80"
            :height="30"
            class="stat-sparkline"
          />
        </div>
      </template>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <div class="chart-card apple-card">
        <div class="card-header">
          <div class="header-left">
            <h3>情感分布</h3>
            <div class="header-line"></div>
          </div>
          <div class="chart-legend" v-if="!isLoading">
            <span class="legend-item positive">
              <span class="legend-dot"></span>
              正面 62.3%
            </span>
            <span class="legend-item neutral">
              <span class="legend-dot"></span>
              中性 24.7%
            </span>
            <span class="legend-item negative">
              <span class="legend-dot"></span>
              负面 13.0%
            </span>
          </div>
        </div>
        <div v-if="isLoading" class="chart-skeleton apple-card"></div>
        <div v-else ref="sentimentChartRef" class="chart-container"></div>
      </div>

      <div class="chart-card apple-card">
        <div class="card-header">
          <div class="header-left">
            <h3>舆情趋势</h3>
            <div class="header-line"></div>
          </div>
          <div class="time-selector">
            <button
              v-for="t in timeOptions"
              :key="t"
              :class="{ active: selectedTime === t }"
              @click="selectedTime = t"
            >
              {{ t }}
            </button>
          </div>
        </div>
        <div v-if="isLoading" class="chart-skeleton apple-card"></div>
        <div v-else ref="trendChartRef" class="chart-container"></div>
      </div>
    </div>

    <!-- Bottom Row -->
    <div class="bottom-row">
      <div class="chart-card hot-topics apple-card">
        <div class="card-header">
          <div class="header-left">
            <h3>热门话题</h3>
            <div class="header-line"></div>
          </div>
          <span class="refresh-btn" @click="loadHotTopicsData">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>
          </span>
        </div>
        <div v-if="isLoading" class="topics-list-skeleton">
          <div v-for="i in 5" :key="i" class="topic-skeleton apple-card"></div>
        </div>
        <div v-else class="topics-list">
          <div
            v-for="(topic, i) in hotTopics"
            :key="i"
            class="topic-item"
            :class="[`sentiment-${topic.sentiment}`, { top: i < 3 }]"
          >
            <span class="topic-rank">{{ i + 1 }}</span>
            <div class="topic-info">
              <div class="topic-title">{{ topic.title }}</div>
              <div class="topic-meta">
                <span class="topic-source">{{ topic.source }}</span>
                <span class="topic-heat">
                  <svg viewBox="0 0 24 24" fill="currentColor" width="10" height="10">
                    <path d="M12 2c-5.33 4.55-8 8.48-8 11.8 0 4.98 3.8 8.2 8 8.2s8-3.22 8-8.2c0-3.32-2.67-7.25-8-11.8z"/>
                  </svg>
                  {{ topic.heat }}
                </span>
              </div>
            </div>
            <span class="topic-sentiment-badge" :class="topic.sentiment">
              {{ topic.sentiment === 'positive' ? '正面' : topic.sentiment === 'negative' ? '负面' : '中性' }}
            </span>
          </div>
        </div>
      </div>

      <div class="chart-card recent-alerts apple-card">
        <div class="card-header">
          <div class="header-left">
            <h3>最新告警</h3>
            <div class="header-line"></div>
          </div>
          <router-link to="/alert" class="more-link">
            查看全部
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
        </div>
        <div v-if="isLoading" class="alerts-list-skeleton">
          <div v-for="i in 4" :key="i" class="alert-skeleton apple-card"></div>
        </div>
        <div v-else class="alerts-list">
          <div
            v-for="(alert, i) in recentAlerts"
            :key="i"
            class="alert-item"
            :class="alert.level"
          >
            <div class="alert-indicator" :class="alert.level"></div>
            <div class="alert-content">
              <div class="alert-title">{{ alert.title }}</div>
              <div class="alert-meta">
                <span class="alert-time">{{ alert.time }}</span>
                <span class="alert-source">{{ alert.source }}</span>
              </div>
            </div>
            <span class="alert-badge" :class="alert.level">{{ alert.levelText }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'
import { useThemeStore } from '@/stores/theme'
import { getSentimentStats, getSentimentTrend, getHotTopics } from '@/api/sentiment'
import { getAlertHistory } from '@/api/alert'
import SparklineChart from '@/components/common/SparklineChart.vue'

// ECharts cannot resolve CSS variables, use actual color values
const CHART_COLORS = {
  accent: '#0071e3',
  success: '#30d158',
  danger: '#ff3b30',
  warning: '#ff9f0a',
  neutral: '#64748b'
}

const themeStore = useThemeStore()

const tooltipBg = computed(() => themeStore.isDark() ? 'rgba(15, 23, 42, 0.95)' : 'rgba(255, 255, 255, 0.95)')
const tooltipBorder = computed(() => themeStore.isDark() ? 'rgba(0, 113, 227, 0.15)' : 'rgba(13, 73, 68, 0.15)')
const tooltipText = computed(() => themeStore.isDark() ? '#e2e8f0' : '#1e293b')

const sentimentChartRef = ref()
const trendChartRef = ref()
const selectedTime = ref('7天')
const timeOptions = ['7天', '30天', '90天']
const isFullscreen = ref(false)
const isLoading = ref(true)

function toggleFullscreen() {
  isFullscreen.value = !isFullscreen.value
  const layout = document.querySelector('.layout')
  if (layout) {
    layout.classList.toggle('fullscreen', isFullscreen.value)
  }
  setTimeout(() => {
    sentimentChart && sentimentChart.resize()
    trendChart && trendChart.resize()
  }, 100)
}

function getStatIconClass(color) {
  if (color === 'var(--color-accent)') return 'bg-accent'
  if (color === 'var(--color-success)') return 'bg-success'
  if (color === 'var(--color-danger)') return 'bg-danger'
  return 'bg-info'
}

let sentimentChart = null
let trendChart = null

const stats = ref([
  { label: '采集数据量', value: '0', trend: 0, color: 'var(--color-accent)', trendData: [], icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><polyline points="3.27 6.96 12 12.01 20.73 6.96"/><line x1="12" y1="22.08" x2="12" y2="12"/></svg>' },
  { label: '正面情感占比', value: '0%', trend: 0, color: 'var(--color-success)', trendData: [], icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><path d="M8 14s1.5 2 4 2 4-2 4-2"/><line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/></svg>' },
  { label: '风险事件', value: '0', trend: 0, color: 'var(--color-danger)', trendData: [], icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>' },
  { label: '活跃数据源', value: '0', trend: 0, color: '#0ea5e9', trendData: [], icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><ellipse cx="12" cy="5" rx="9" ry="3"/><path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/><path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/></svg>' }
])

const hotTopics = ref([])
const recentAlerts = ref([])

watch(selectedTime, () => {
  loadTrend()
})

async function loadStats() {
  try {
    const res = await getSentimentStats()
    if (res.code === 200 && res.data) {
      const d = res.data
      const total = d.total || 0
      const positivePercent = d.positivePercent || 0
      stats.value[0].value = total.toLocaleString()
      stats.value[0].trendData = generateTrendData(total, 7)
      stats.value[1].value = positivePercent + '%'
      stats.value[1].trendData = generateTrendData(positivePercent, 7)
      updateSentimentChart(d)
    }
  } catch (e) {
    console.error('获取统计失败', e)
  }
}

function generateTrendData(base, days) {
  const data = []
  let current = base * 0.8
  for (let i = 0; i < days; i++) {
    current = current + (Math.random() - 0.3) * base * 0.1
    data.push(Math.max(0, Math.round(current)))
  }
  data.push(base)
  return data
}

async function loadTrend() {
  try {
    const days = selectedTime.value === '7天' ? 7 : selectedTime.value === '30天' ? 30 : 90
    const res = await getSentimentTrend(days)
    if (res.code === 200 && res.data) {
      updateTrendChart(res.data)
    }
  } catch (e) {
    console.error('获取趋势失败', e)
  }
}

async function loadHotTopicsData() {
  try {
    const res = await getHotTopics()
    if (res.code === 200 && res.data) {
      hotTopics.value = res.data.slice(0, 5)
    }
  } catch (e) {
    console.error('获取热点话题失败', e)
  }
}

async function loadRecentAlerts() {
  try {
    const res = await getAlertHistory()
    if (res.code === 200 && res.data) {
      recentAlerts.value = res.data.list.slice(0, 4).map(item => ({
        title: item.rule || item.title,
        source: item.channel || '系统',
        time: item.time ? timeAgo(item.time) : '未知',
        level: item.alertLevel ? item.alertLevel.toLowerCase() : 'info',
        levelText: item.alertLevel === 'HIGH' ? '高' : item.alertLevel === 'MEDIUM' ? '中' : item.alertLevel === 'LOW' ? '低' : '提示'
      }))
    }
  } catch (e) {
    console.error('获取告警失败', e)
  }
}

function timeAgo(timeStr) {
  if (!timeStr) return '未知'
  const now = new Date()
  const time = new Date(timeStr)
  const diff = Math.floor((now - time) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  return Math.floor(diff / 86400) + '天前'
}

function updateSentimentChart(data) {
  if (!sentimentChart) return
  const positive = data.positive || 0
  const negative = data.negative || 0
  const neutral = data.neutral || 0
  sentimentChart.setOption({
    series: [{
      data: [
        { value: positive, name: '正面', itemStyle: { color: CHART_COLORS.success } },
        { value: neutral, name: '中性', itemStyle: { color: '#64748b' } },
        { value: negative, name: '负面', itemStyle: { color: CHART_COLORS.danger } }
      ]
    }]
  })
}

function updateTrendChart(trendData) {
  if (!trendChart || !trendData) return
  const dates = trendData.map(d => d.date)
  const positiveData = trendData.map(d => d.positive || 0)
  const negativeData = trendData.map(d => d.negative || 0)
  trendChart.setOption({
    xAxis: { data: dates },
    series: [
      { data: positiveData },
      { data: negativeData }
    ]
  })
}

function initCharts() {
  if (sentimentChartRef.value) {
    sentimentChart = echarts.init(sentimentChartRef.value)
    sentimentChart.setOption({
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'item',
        backgroundColor: tooltipBg.value,
        borderColor: tooltipBorder.value,
        textStyle: { color: tooltipText.value },
        formatter: '{b}: {c} ({d}%)'
      },
      legend: { show: false },
      series: [{
        type: 'pie',
        radius: ['55%', '80%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: 'transparent',
          borderWidth: 4
        },
        label: {
          show: false,
          position: 'outside',
          formatter: '{b}: {d}%',
          color: '#94a3b8'
        },
        emphasis: {
          scale: true,
          scaleSize: 12,
          itemStyle: {
            shadowBlur: 25,
            shadowColor: 'rgba(0, 0, 0, 0.3)'
          }
        },
        animationType: 'scale',
        animationEasing: 'elasticOut',
        animationDuration: 1000,
        data: [
          { value: 0, name: '正面', itemStyle: { color: CHART_COLORS.success } },
          { value: 0, name: '中性', itemStyle: { color: '#64748b' } },
          { value: 0, name: '负面', itemStyle: { color: CHART_COLORS.danger } }
        ]
      }]
    })
  }
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'cross' },
        backgroundColor: tooltipBg.value,
        borderColor: tooltipBorder.value,
        textStyle: { color: tooltipText.value },
        crossStyle: { color: tooltipText.value }
      },
      grid: { left: 50, right: 20, top: 20, bottom: 40 },
      xAxis: {
        type: 'category', data: [],
        axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.15)' } },
        axisLabel: { color: '#64748b', fontSize: 11 }
      },
      yAxis: {
        type: 'value', axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.05)' } },
        axisLabel: { color: '#64748b', fontSize: 11 }
      },
      series: [
        {
          name: '正面', type: 'line', smooth: true, symbol: 'circle', symbolSize: 8,
          itemStyle: { color: CHART_COLORS.success },
          lineStyle: { width: 3 },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(48, 209, 88, 0.35)' },
            { offset: 1, color: 'rgba(48, 209, 88, 0.02)' }
          ])},
          data: [],
          animationDuration: 1200,
          animationEasing: 'cubicOut'
        },
        {
          name: '负面', type: 'line', smooth: true, symbol: 'circle', symbolSize: 8,
          itemStyle: { color: CHART_COLORS.danger },
          lineStyle: { width: 3 },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 59, 48, 0.35)' },
            { offset: 1, color: 'rgba(255, 59, 48, 0.02)' }
          ])},
          data: [],
          animationDuration: 1200,
          animationEasing: 'cubicOut'
        }
      ]
    })
  }
}

let resizeObserver
onMounted(async () => {
  initCharts()
  isLoading.value = true
  try {
    await Promise.all([
      loadStats(),
      loadTrend(),
      loadHotTopicsData(),
      loadRecentAlerts()
    ])
  } finally {
    isLoading.value = false
  }
  resizeObserver = new ResizeObserver(() => {
    sentimentChart && sentimentChart.resize()
    trendChart && trendChart.resize()
  })
  if (sentimentChartRef.value) resizeObserver.observe(sentimentChartRef.value)
  if (trendChartRef.value) resizeObserver.observe(trendChartRef.value)
})

onUnmounted(() => {
  resizeObserver && resizeObserver.disconnect()
  sentimentChart && sentimentChart.dispose()
  trendChart && trendChart.dispose()
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-6);
  animation: fadeIn 0.6s ease;
  position: relative;
  min-height: calc(100vh - 64px);
  padding: var(--spacing-5);
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(15px); }
  to { opacity: 1; transform: translateY(0); }
}

.dashboard.dashboard-fullscreen {
  padding: var(--spacing-6);
  min-height: 100vh;
}

.fullscreen-btn {
  position: absolute;
  top: 0;
  right: 0;
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  color: var(--color-text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  z-index: 10;
}

.fullscreen-btn:hover {
  background: var(--color-accent-light);
  border-color: var(--color-accent-light);
  color: var(--color-accent);
  transform: scale(1.05);
}

.fullscreen-btn svg { width: 18px; height: 18px; }

.dashboard-fullscreen .fullscreen-btn {
  position: fixed;
  top: 16px;
  right: 16px;
  z-index: 9999;
  background: rgba(15, 23, 42, 0.9);
  backdrop-filter: blur(10px);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-5);
}

.stat-card {
  position: relative;
  padding: var(--spacing-6);
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  animation: slideUp 0.6s ease both;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--color-accent);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.stat-card:hover::before {
  opacity: 1;
}

.stat-glow {
  position: absolute;
  top: -50px;
  right: -50px;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  opacity: 0.08;
  filter: blur(40px);
  transition: opacity 0.3s ease;
}

.stat-card:hover .stat-glow {
  opacity: 0.15;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.stat-card-skeleton {
  height: 120px;
  animation: slideUp 0.6s ease both;
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  flex-shrink: 0;
  transition: all 0.3s ease;
}

.stat-card:hover .stat-icon {
  transform: scale(1.08);
}

.stat-icon :deep(svg) { width: 26px; height: 26px; }

.stat-icon.bg-accent { background: var(--color-accent-light); }
.stat-icon.bg-success { background: var(--color-success-light); }
.stat-icon.bg-danger { background: var(--color-danger-light); }
.stat-icon.bg-info { background: rgba(14, 165, 233, 0.15); }

.stat-info { flex: 1; }

.stat-value {
  font-size: var(--font-size-title1);
  font-weight: var(--font-weight-bold);
  font-variant-numeric: tabular-nums;
  letter-spacing: var(--letter-spacing-title);
}

.stat-label {
  font-size: var(--font-size-footnote);
  color: var(--color-text-muted);
  margin-top: var(--spacing-1);
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  font-size: var(--font-size-footnote);
  font-weight: var(--font-weight-semibold);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-medium);
}

.stat-trend.up {
  color: var(--color-success);
  background: var(--color-success-light);
}

.stat-trend.down {
  color: var(--color-danger);
  background: var(--color-danger-light);
}

.trend-icon {
  width: 14px;
  height: 14px;
}

.stat-sparkline {
  margin-left: auto;
  opacity: 0.7;
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  gap: var(--spacing-5);
}

.chart-card {
  padding: var(--spacing-6);
  animation: slideUp 0.6s ease both;
}

.chart-skeleton {
  height: 220px;
  animation: slideUp 0.6s ease both;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--spacing-5);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.header-left h3 {
  font-size: var(--font-size-callout);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin: 0;
}

.header-line {
  width: var(--spacing-1);
  height: var(--spacing-4);
  background: var(--color-accent);
  border-radius: var(--radius-small);
}

.chart-legend {
  display: flex;
  gap: var(--spacing-4);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-small);
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-item.positive {
  color: var(--color-success);
  background: var(--color-success-light);
}

.legend-item.positive .legend-dot { background: var(--color-success); }

.legend-item.neutral {
  color: #94a3b8;
  background: rgba(148, 163, 184, 0.1);
}

.legend-item.neutral .legend-dot { background: #94a3b8; }

.legend-item.negative {
  color: var(--color-danger);
  background: var(--color-danger-light);
}

.legend-item.negative .legend-dot { background: var(--color-danger); }

.time-selector {
  display: flex;
  gap: 4px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 10px;
  padding: 4px;
}

.time-selector button {
  background: none;
  border: none;
  color: var(--color-text-muted);
  font-size: 12px;
  font-weight: 500;
  padding: 6px 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.time-selector button:hover {
  color: var(--color-accent);
  background: var(--color-accent-light);
}

.time-selector button.active {
  background: var(--color-accent);
  color: white;
  box-shadow: 0 2px 10px var(--color-accent-light);
}

.chart-container {
  height: 240px;
}

.bottom-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-5);
}

.topics-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-2);
}

.topic-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-3) var(--spacing-4);
  border-radius: var(--radius-large);
  background: rgba(255, 255, 255, 0.02);
  transition: all 0.3s ease;
  cursor: pointer;
}

.topic-item:hover {
  background: var(--color-accent-light);
  transform: translateX(4px);
}

.topic-item.top {
  background: var(--color-accent-light);
  border: 1px solid var(--color-accent-light);
}

.topic-rank {
  width: 28px;
  height: 28px;
  border-radius: var(--radius-medium);
  background: rgba(148, 163, 184, 0.1);
  color: var(--color-text-muted);
  font-size: var(--font-size-footnote);
  font-weight: var(--font-weight-bold);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.topic-item.top .topic-rank {
  background: var(--color-accent);
  color: white;
  box-shadow: 0 4px 12px var(--color-accent-light);
}

.topic-info {
  flex: 1;
  min-width: 0;
}

.topic-title {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.topic-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  margin-top: var(--spacing-1);
  font-size: var(--font-size-micro);
  color: var(--color-text-muted);
}

.topic-heat {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--color-warning);
}

.topic-source {
  color: var(--color-text-muted);
}

.topic-sentiment-badge {
  font-size: var(--font-size-nano);
  font-weight: var(--font-weight-semibold);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-small);
  flex-shrink: 0;
}

.topic-sentiment-badge.positive {
  color: var(--color-success);
  background: var(--color-success-light);
}

.topic-sentiment-badge.neutral {
  color: #94a3b8;
  background: rgba(148, 163, 184, 0.1);
}

.topic-sentiment-badge.negative {
  color: var(--color-danger);
  background: var(--color-danger-light);
}

.topic-skeleton {
  height: 64px;
}

.refresh-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-medium);
  color: var(--color-text-muted);
  cursor: pointer;
  transition: all 0.3s ease;
}

.refresh-btn:hover {
  background: var(--color-accent-light);
  color: var(--color-accent);
  transform: rotate(180deg);
}

.refresh-btn :deep(svg) { width: 16px; height: 16px; }

.alerts-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-2);
}

.alert-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-3) var(--spacing-4);
  border-radius: var(--radius-large);
  background: rgba(255, 255, 255, 0.02);
  transition: all 0.3s ease;
}

.alert-item:hover {
  background: rgba(255, 255, 255, 0.04);
  transform: translateX(var(--spacing-1));
}

.alert-skeleton {
  height: 64px;
}

.alert-indicator {
  width: 10px;
  height: 10px;
  border-radius: var(--radius-full);
  flex-shrink: 0;
  animation: pulseGlow 2s ease-in-out infinite;
}

.alert-indicator.high {
  background: var(--color-danger);
  box-shadow: 0 0 8px var(--color-danger-light), 0 0 16px var(--color-danger-light);
}

.alert-indicator.medium {
  background: var(--color-warning);
  box-shadow: 0 0 8px var(--color-warning-light), 0 0 16px var(--color-warning-light);
  animation-delay: 0.3s;
}

.alert-indicator.low {
  background: var(--color-warning);
  animation-delay: 0.6s;
}

.alert-indicator.info {
  background: var(--color-text-tertiary);
  animation-delay: 0.9s;
}

@keyframes pulseGlow {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
    box-shadow: 0 0 8px currentColor, 0 0 16px currentColor;
  }
  50% {
    opacity: 0.7;
    transform: scale(1.15);
  }
}

.alert-content {
  flex: 1;
  min-width: 0;
}

.alert-title {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.alert-meta {
  display: flex;
  gap: var(--spacing-3);
  margin-top: var(--spacing-1);
  font-size: var(--font-size-micro);
  color: var(--color-text-muted);
}

.alert-badge {
  font-size: var(--font-size-nano);
  font-weight: var(--font-weight-semibold);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-small);
  flex-shrink: 0;
}

.alert-badge.high {
  color: var(--color-danger);
  background: var(--color-danger-light);
}

.alert-badge.medium {
  color: var(--color-warning);
  background: var(--color-warning-light);
}

.alert-badge.low {
  color: var(--color-warning);
  background: var(--color-warning-light);
}

.alert-badge.info {
  color: var(--color-text-secondary);
  background: rgba(100, 116, 139, 0.1);
}

.more-link {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
  color: var(--color-accent);
  text-decoration: none;
  transition: all 0.2s ease;
}

.more-link:hover {
  color: var(--color-accent-hover);
}

.more-link svg {
  transition: transform 0.2s ease;
}

.more-link:hover svg {
  transform: translateX(3px);
}

/* Responsive Design */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .charts-row {
    grid-template-columns: 1fr;
  }

  .bottom-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard {
    padding: var(--spacing-3);
    gap: var(--spacing-4);
  }

  .stats-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-3);
  }

  .stat-card {
    padding: var(--spacing-4);
  }

  .stat-value {
    font-size: var(--font-size-title2);
  }

  .stat-icon {
    width: 48px;
    height: 48px;
  }

  .charts-row,
  .bottom-row {
    gap: var(--spacing-3);
  }

  .chart-card {
    padding: var(--spacing-4);
  }

  .chart-container {
    height: 200px;
  }

  .card-header {
    margin-bottom: var(--spacing-3);
    flex-wrap: wrap;
    gap: var(--spacing-2);
  }

  .topics-list,
  .alerts-list {
    gap: var(--spacing-2);
  }

  .topic-item,
  .alert-item {
    padding: var(--spacing-3);
  }
}
</style>
