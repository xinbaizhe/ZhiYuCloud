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
      <div v-for="(stat, i) in stats" :key="i" class="stat-card" :style="{ animationDelay: i * 100 + 'ms' }">
        <div class="stat-icon" :style="{ color: stat.color }" v-html="stat.icon"></div>
        <div class="stat-info">
          <div class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div class="stat-trend" :class="stat.trend >= 0 ? 'up' : 'down'">
          {{ stat.trend >= 0 ? '+' : '' }}{{ stat.trend }}%
        </div>
      </div>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="card-header">
          <h3>情感分布</h3>
          <div class="chart-legend">
            <span class="legend-item positive">正面 62.3%</span>
            <span class="legend-item neutral">中性 24.7%</span>
            <span class="legend-item negative">负面 13.0%</span>
          </div>
        </div>
        <div ref="sentimentChartRef" class="chart-container"></div>
      </div>

      <div class="chart-card">
        <div class="card-header">
          <h3>舆情趋势</h3>
          <div class="time-selector">
            <button v-for="t in timeOptions" :key="t" :class="{ active: selectedTime === t }" @click="selectedTime = t">{{ t }}</button>
          </div>
        </div>
        <div ref="trendChartRef" class="chart-container"></div>
      </div>
    </div>

    <!-- Bottom Row -->
    <div class="bottom-row">
      <div class="chart-card hot-topics">
        <div class="card-header">
          <h3>热门话题</h3>
          <span class="refresh-btn" @click="loadHotTopics">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>
          </span>
        </div>
        <div class="topics-list">
          <div v-for="(topic, i) in hotTopics" :key="i" class="topic-item">
            <span class="topic-rank" :class="{ top: i < 3 }">{{ i + 1 }}</span>
            <div class="topic-info">
              <div class="topic-title">{{ topic.title }}</div>
              <div class="topic-meta">
                <span>{{ topic.source }}</span>
                <span class="topic-heat">{{ topic.heat }} 热</span>
              </div>
            </div>
            <span class="topic-sentiment" :class="topic.sentiment">
              {{ topic.sentiment === 'positive' ? '正面' : topic.sentiment === 'negative' ? '负面' : '中性' }}
            </span>
          </div>
        </div>
      </div>

      <div class="chart-card recent-alerts">
        <div class="card-header">
          <h3>最新告警</h3>
          <router-link to="/alert" class="more-link">查看全部</router-link>
        </div>
        <div class="alerts-list">
          <div v-for="(alert, i) in recentAlerts" :key="i" class="alert-item" :class="alert.level">
            <div class="alert-indicator"></div>
            <div class="alert-content">
              <div class="alert-title">{{ alert.title }}</div>
              <div class="alert-meta"><span>{{ alert.time }}</span><span>{{ alert.source }}</span></div>
            </div>
            <span class="alert-badge" :class="alert.level">{{ alert.levelText }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'

const sentimentChartRef = ref()
const trendChartRef = ref()
const selectedTime = ref('7天')
const timeOptions = ['7天', '30天', '90天']
const isFullscreen = ref(false)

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

let sentimentChart = null
let trendChart = null

const stats = [
  { label: '采集数据量', value: '12,847', trend: 23.5, color: '#14b8a6', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/></svg>' },
  { label: '正面情感占比', value: '62.3%', trend: 5.2, color: '#22c55e', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><path d="M8 14s1.5 2 4 2 4-2 4-2"/><line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/></svg>' },
  { label: '风险事件', value: '28', trend: -12.3, color: '#ef4444', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>' },
  { label: '活跃数据源', value: '156', trend: 8.7, color: '#0ea5e9', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><ellipse cx="12" cy="5" rx="9" ry="3"/><path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/><path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/></svg>' }
]

const hotTopics = reactive([
  { title: '某科技公司发布新一代AI大模型', source: '微博', heat: 98.5, sentiment: 'positive' },
  { title: '某地区房地产市场调控政策出台', source: '知乎', heat: 86.2, sentiment: 'neutral' },
  { title: '某企业食品安全问题引发关注', source: '新闻', heat: 79.8, sentiment: 'negative' },
  { title: '某城市公共交通发展规划公布', source: '新闻', heat: 65.4, sentiment: 'neutral' },
  { title: '某品牌新品发布会引发热议', source: '微博', heat: 58.1, sentiment: 'positive' }
])

const recentAlerts = reactive([
  { title: '负面情感激增预警', source: '微博', time: '5分钟前', level: 'high', levelText: '高' },
  { title: '风险关键词命中', source: '知乎', time: '12分钟前', level: 'medium', levelText: '中' },
  { title: '数据采集异常', source: '新闻', time: '1小时前', level: 'low', levelText: '低' },
  { title: '热点话题新增', source: '贴吧', time: '2小时前', level: 'info', levelText: '提示' }
])

function getSentimentOption() {
  return {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie',
      radius: ['55%', '80%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 6, borderColor: '#0f172a', borderWidth: 3 },
      label: { show: false },
      emphasis: { scale: true, scaleSize: 10 },
      data: [
        { value: 62.3, name: '正面', itemStyle: { color: '#22c55e' } },
        { value: 24.7, name: '中性', itemStyle: { color: '#64748b' } },
        { value: 13.0, name: '负面', itemStyle: { color: '#ef4444' } }
      ]
    }]
  }
}

function getTrendOption() {
  const days = ['15日', '16日', '17日', '18日', '19日', '20日', '21日']
  return {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    grid: { left: 50, right: 20, top: 20, bottom: 40 },
    xAxis: {
      type: 'category', data: days,
      axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.1)' } },
      axisLabel: { color: '#64748b', fontSize: 11 }
    },
    yAxis: {
      type: 'value', axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.05)' } },
      axisLabel: { color: '#64748b', fontSize: 11 }
    },
    series: [
      {
        name: '正面', type: 'line', smooth: true, symbol: 'circle', symbolSize: 6,
        itemStyle: { color: '#22c55e' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(34, 197, 94, 0.3)' },
          { offset: 1, color: 'rgba(34, 197, 94, 0)' }
        ])},
        data: [820, 932, 901, 1234, 1290, 1330, 1520]
      },
      {
        name: '负面', type: 'line', smooth: true, symbol: 'circle', symbolSize: 6,
        itemStyle: { color: '#ef4444' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(239, 68, 68, 0.3)' },
          { offset: 1, color: 'rgba(239, 68, 68, 0)' }
        ])},
        data: [210, 312, 280, 234, 390, 320, 280]
      }
    ]
  }
}

function initCharts() {
  if (sentimentChartRef.value) {
    sentimentChart = echarts.init(sentimentChartRef.value)
    sentimentChart.setOption(getSentimentOption())
  }
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption(getTrendOption())
  }
}

function loadHotTopics() {}

let resizeObserver
onMounted(() => {
  initCharts()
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
  gap: 24px;
  animation: fadeIn 0.5s ease;
  position: relative;
  min-height: calc(100vh - 64px);
}
.dashboard.dashboard-fullscreen {
  padding: 24px;
  min-height: 100vh;
}
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

.fullscreen-btn {
  position: absolute;
  top: 0;
  right: 0;
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 6px;
  color: #64748b;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  z-index: 10;
}
.fullscreen-btn:hover {
  background: rgba(20, 184, 166, 0.1);
  color: #14b8a6;
}
.fullscreen-btn svg { width: 16px; height: 16px; }

.dashboard-fullscreen .fullscreen-btn {
  position: fixed;
  top: 16px;
  right: 16px;
  z-index: 9999;
  background: rgba(15, 23, 42, 0.8);
  backdrop-filter: blur(8px);
}

.stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }

.stat-card {
  background: rgba(15, 23, 42, 0.6); border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 14px; padding: 24px; display: flex; align-items: center; gap: 16px;
  transition: all 0.3s ease; animation: slideUp 0.5s ease both;
}
@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
.stat-card:hover { border-color: rgba(20, 184, 166, 0.2); transform: translateY(-2px); box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3); }
.stat-icon { width: 48px; height: 48px; display: flex; align-items: center; justify-content: center; background: rgba(255, 255, 255, 0.05); border-radius: 12px; }
.stat-icon :deep(svg) { width: 24px; height: 24px; }
.stat-info { flex: 1; }
.stat-value { font-size: 28px; font-weight: 700; font-variant-numeric: tabular-nums; }
.stat-label { font-size: 13px; color: #64748b; margin-top: 2px; }
.stat-trend { font-size: 12px; font-weight: 600; padding: 4px 8px; border-radius: 6px; }
.stat-trend.up { color: #22c55e; background: rgba(34, 197, 94, 0.1); }
.stat-trend.down { color: #ef4444; background: rgba(239, 68, 68, 0.1); }

.charts-row { display: grid; grid-template-columns: 1fr 1.5fr; gap: 20px; }
.chart-card { background: rgba(15, 23, 42, 0.6); border: 1px solid rgba(255, 255, 255, 0.06); border-radius: 14px; padding: 24px; animation: slideUp 0.5s ease both; }
.card-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.card-header h3 { font-size: 15px; font-weight: 600; color: #e2e8f0; margin: 0; }
.chart-legend { display: flex; gap: 12px; }
.legend-item { font-size: 11px; padding: 3px 8px; border-radius: 4px; }
.legend-item.positive { color: #22c55e; background: rgba(34, 197, 94, 0.1); }
.legend-item.neutral { color: #94a3b8; background: rgba(148, 163, 184, 0.1); }
.legend-item.negative { color: #ef4444; background: rgba(239, 68, 68, 0.1); }
.time-selector { display: flex; gap: 4px; background: rgba(255, 255, 255, 0.03); border-radius: 8px; padding: 3px; }
.time-selector button { background: none; border: none; color: #64748b; font-size: 12px; padding: 4px 10px; border-radius: 6px; cursor: pointer; transition: all 0.2s ease; }
.time-selector button.active { background: rgba(20, 184, 166, 0.15); color: #14b8a6; }
.chart-container { height: 220px; }

.bottom-row { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.topics-list { display: flex; flex-direction: column; gap: 12px; }
.topic-item { display: flex; align-items: center; gap: 12px; padding: 12px; background: rgba(255, 255, 255, 0.02); border-radius: 10px; transition: all 0.2s ease; }
.topic-item:hover { background: rgba(20, 184, 166, 0.05); }
.topic-rank { width: 24px; height: 24px; border-radius: 6px; background: rgba(148, 163, 184, 0.1); color: #64748b; font-size: 12px; font-weight: 600; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.topic-rank.top { background: rgba(20, 184, 166, 0.15); color: #14b8a6; }
.topic-info { flex: 1; min-width: 0; }
.topic-title { font-size: 13px; color: #e2e8f0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.topic-meta { display: flex; gap: 8px; margin-top: 2px; font-size: 11px; color: #475569; }
.topic-heat { color: #f97316; }
.topic-sentiment { font-size: 11px; padding: 3px 8px; border-radius: 4px; flex-shrink: 0; }
.topic-sentiment.positive { color: #22c55e; background: rgba(34, 197, 94, 0.1); }
.topic-sentiment.neutral { color: #94a3b8; background: rgba(148, 163, 184, 0.1); }
.topic-sentiment.negative { color: #ef4444; background: rgba(239, 68, 68, 0.1); }

.refresh-btn { width: 28px; height: 28px; display: flex; align-items: center; justify-content: center; border-radius: 6px; color: #64748b; cursor: pointer; transition: all 0.2s ease; }
.refresh-btn:hover { background: rgba(20, 184, 166, 0.1); color: #14b8a6; }
.refresh-btn :deep(svg) { width: 14px; height: 14px; }

.alerts-list { display: flex; flex-direction: column; gap: 10px; }
.alert-item { display: flex; align-items: center; gap: 12px; padding: 12px; background: rgba(255, 255, 255, 0.02); border-radius: 10px; transition: all 0.2s ease; }
.alert-item:hover { background: rgba(255, 255, 255, 0.04); }
.alert-indicator { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
.alert-item.high .alert-indicator { background: #ef4444; box-shadow: 0 0 8px rgba(239, 68, 68, 0.5); }
.alert-item.medium .alert-indicator { background: #f97316; box-shadow: 0 0 8px rgba(249, 115, 22, 0.5); }
.alert-item.low .alert-indicator { background: #eab308; }
.alert-item.info .alert-indicator { background: #64748b; }
.alert-content { flex: 1; min-width: 0; }
.alert-title { font-size: 13px; color: #e2e8f0; }
.alert-meta { display: flex; gap: 8px; margin-top: 2px; font-size: 11px; color: #475569; }
.alert-badge { font-size: 11px; padding: 3px 8px; border-radius: 4px; flex-shrink: 0; }
.alert-badge.high { color: #ef4444; background: rgba(239, 68, 68, 0.1); }
.alert-badge.medium { color: #f97316; background: rgba(249, 115, 22, 0.1); }
.alert-badge.low { color: #eab308; background: rgba(234, 179, 8, 0.1); }
.alert-badge.info { color: #64748b; background: rgba(100, 116, 139, 0.1); }
.more-link { font-size: 12px; color: #14b8a6; text-decoration: none; }
</style>
