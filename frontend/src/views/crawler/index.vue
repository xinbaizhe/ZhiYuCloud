<template>
  <div class="crawler-page">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>数据采集</h2>
          <p class="header-subtitle">管理爬虫任务，监控采集状态</p>
        </div>
        <el-button type="primary" class="create-btn" @click="showAddDialog = true">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          新建任务
        </el-button>
      </div>

      <!-- Crawler Stats Summary -->
      <div class="crawler-summary">
        <div class="summary-item running">
          <div class="summary-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ runningCount }}</span>
            <span class="summary-label">采集中</span>
          </div>
        </div>
        <div class="summary-item stopped">
          <div class="summary-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <rect x="6" y="4" width="4" height="16"/>
              <rect x="14" y="4" width="4" height="16"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ spiders.length - runningCount }}</span>
            <span class="summary-label">已停止</span>
          </div>
        </div>
        <div class="summary-item total">
          <div class="summary-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ totalTodayCount.toLocaleString() }}</span>
            <span class="summary-label">今日采集</span>
          </div>
        </div>
        <div class="summary-item success">
          <div class="summary-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ avgSuccessRate }}%</span>
            <span class="summary-label">平均成功率</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Spider Cards Grid -->
    <div class="crawler-grid" v-if="spiders.length > 0">
      <div
        v-for="(spider, index) in spiders"
        :key="spider.name"
        class="spider-card apple-card"
        :class="{ running: spider.status === 'running' }"
        :style="{ animationDelay: index * 80 + 'ms' }"
      >
        <div class="card-glow" :class="spider.status"></div>

        <div class="spider-header">
          <div class="spider-icon" :class="spider.status">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <template v-if="spider.status === 'running'">
                <circle cx="12" cy="12" r="3"/>
                <path d="M12 1v4M12 19v4M4.22 4.22l2.83 2.83M16.95 16.95l2.83 2.83M1 12h4M19 12h4M4.22 19.78l2.83-2.83M16.95 7.05l2.83-2.83"/>
              </template>
              <template v-else>
                <circle cx="12" cy="12" r="10"/>
                <line x1="10" y1="15" x2="10" y2="9"/>
                <line x1="14" y1="15" x2="14" y2="9"/>
              </template>
            </svg>
          </div>
          <div class="spider-info">
            <div class="spider-name">{{ spider.name }}</div>
            <div class="spider-source">
              <span class="source-tag">{{ spider.source }}</span>
            </div>
          </div>
          <div class="spider-status-badge" :class="spider.status">
            <span class="status-dot"></span>
            {{ spider.status === 'running' ? '采集中' : '停止' }}
          </div>
        </div>

        <div class="spider-stats">
          <div class="stat-item">
            <div class="stat-value">{{ spider.todayCount.toLocaleString() }}</div>
            <div class="stat-label">今日采集</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">{{ spider.totalCount.toLocaleString() }}</div>
            <div class="stat-label">总采集量</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value" :class="getRateClass(spider.successRate)">{{ spider.successRate }}%</div>
            <div class="stat-label">成功率</div>
          </div>
        </div>

        <div class="spider-progress" v-if="spider.status === 'running'">
          <div class="progress-header">
            <span class="progress-label">采集进度</span>
            <span class="progress-value">{{ spider.progress }}%</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: spider.progress + '%' }">
              <div class="progress-glow"></div>
            </div>
          </div>
        </div>

        <div class="spider-meta" v-if="spider.lastHeartbeat">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="12" height="12">
            <circle cx="12" cy="12" r="10"/>
            <polyline points="12 6 12 12 16 14"/>
          </svg>
          <span>最后活跃: {{ formatTime(spider.lastHeartbeat) }}</span>
        </div>

        <div class="spider-actions">
          <el-button
            :type="spider.status === 'running' ? 'danger' : 'primary'"
            size="small"
            class="action-btn"
            @click="toggleSpider(spider)"
          >
            <svg v-if="spider.status === 'running'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
              <rect x="6" y="4" width="4" height="16"/>
              <rect x="14" y="4" width="4" height="16"/>
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
              <polygon points="5 3 19 12 5 21 5 3"/>
            </svg>
            {{ spider.status === 'running' ? '停止' : '启动' }}
          </el-button>
          <el-button size="small" class="action-btn secondary" @click="viewStats(spider)">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
              <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
              <circle cx="12" cy="12" r="3"/>
            </svg>
            详情
          </el-button>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else class="empty-state apple-card">
      <div class="empty-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <circle cx="12" cy="12" r="3"/>
          <path d="M12 1v4M12 19v4M4.22 4.22l2.83 2.83M16.95 16.95l2.83 2.83M1 12h4M19 12h4M4.22 19.78l2.83-2.83M16.95 7.05l2.83-2.83"/>
        </svg>
      </div>
      <h3>暂无采集任务</h3>
      <p>点击上方按钮创建第一个采集任务</p>
    </div>

    <!-- Create Task Dialog -->
    <el-dialog v-model="showAddDialog" title="新建采集任务" width="520px" class="apple-dialog">
      <el-form :model="newSpider" label-position="top" class="spider-form">
        <el-form-item label="任务名称">
          <el-input v-model="newSpider.name" placeholder="输入任务名称" class="apple-input" />
        </el-form-item>
        <el-form-item label="数据源">
          <el-select v-model="newSpider.source" placeholder="选择数据源" style="width:100%" class="apple-select">
            <el-option label="微博" value="weibo">
              <span class="source-option"><span class="source-dot weibo"></span>微博</span>
            </el-option>
            <el-option label="知乎" value="zhihu">
              <span class="source-option"><span class="source-dot zhihu"></span>知乎</span>
            </el-option>
            <el-option label="新闻网站" value="news">
              <span class="source-option"><span class="source-dot news"></span>新闻网站</span>
            </el-option>
            <el-option label="贴吧" value="tieba">
              <span class="source-option"><span class="source-dot tieba"></span>贴吧</span>
            </el-option>
            <el-option label="B站" value="bilibili">
              <span class="source-option"><span class="source-dot bilibili"></span>B站</span>
            </el-option>
            <el-option label="抖音" value="douyin">
              <span class="source-option"><span class="source-dot douyin"></span>抖音</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="newSpider.keywords" placeholder="输入关键词，多个用逗号分隔" class="apple-input" />
        </el-form-item>
        <el-form-item label="采集频率">
          <el-select v-model="newSpider.frequency" style="width:100%" class="apple-select">
            <el-option label="每5分钟" value="5m"/>
            <el-option label="每30分钟" value="30m"/>
            <el-option label="每小时" value="1h"/>
            <el-option label="每天" value="1d"/>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="createTask" class="submit-btn">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getCrawlerList, startCrawler, stopCrawler, getCrawlerStats } from '@/api/crawler'

const loading = ref(false)
const showAddDialog = ref(false)
const newSpider = reactive({ name: '', source: '', keywords: '', frequency: '1h' })

const spiders = ref([])

const sourceMap = {
  'WEIBO': '微博',
  'ZHIHU': '知乎',
  'NEWS': '新闻',
  'TIEBA': '贴吧',
  'BILIBILI': 'B站',
  'DOUYIN': '抖音'
}

const spiderNameMap = {
  'weibo_spider': '微博舆情采集',
  'zhihu_spider': '知乎热点追踪',
  'news_spider': '新闻媒体聚合',
  'tieba_spider': '贴吧社区监测',
  'bilibili_spider': 'B站视频监测',
  'douyin_spider': '抖音监测'
}

const runningCount = computed(() => spiders.value.filter(s => s.status === 'running').length)
const totalTodayCount = computed(() => spiders.value.reduce((sum, s) => sum + (s.todayCount || 0), 0))
const avgSuccessRate = computed(() => {
  if (spiders.value.length === 0) return 0
  const total = spiders.value.reduce((sum, s) => sum + (s.successRate || 0), 0)
  return Math.round(total / spiders.value.length)
})

function getRateClass(rate) {
  if (rate >= 90) return 'excellent'
  if (rate >= 70) return 'good'
  if (rate >= 50) return 'fair'
  return 'poor'
}

function formatTime(time) {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

async function fetchCrawlerList() {
  loading.value = true
  try {
    const res = await getCrawlerList()
    if (res.code === 200 && res.data) {
      const spiderList = res.data.map(item => ({
        name: spiderNameMap[item.spiderName] || item.spiderName,
        spiderName: item.spiderName,
        source: sourceMap[item.sourceType] || item.sourceType || '未知',
        status: item.status === 'RUNNING' ? 'running' : 'stopped',
        todayCount: item.todayCount || 0,
        totalCount: item.totalCount || 0,
        successRate: item.successRate || 0,
        progress: item.progress ? parseInt(item.progress) : 0,
        lastHeartbeat: item.lastHeartbeat,
        instanceIp: item.instanceIp
      }))
      spiders.value = spiderList

      for (const spider of spiderList) {
        fetchSpiderStats(spider)
      }
    }
  } catch (e) {
    console.error('获取爬虫列表失败', e)
  } finally {
    loading.value = false
  }
}

async function fetchSpiderStats(spider) {
  try {
    const res = await getCrawlerStats(spider.spiderName)
    if (res.code === 200 && res.data) {
      spider.todayCount = res.data.todayCount || 0
      spider.totalCount = res.data.totalCount || 0
      spider.todaySuccess = res.data.todaySuccess || 0
      spider.todayFailed = res.data.todayFailed || 0
      spider.successRate = res.data.successRate || 0
      spider.avgSpeed = res.data.avgSpeed || 0
      spider.queueRemaining = res.data.queueRemaining || 0
    }
  } catch (e) {
    console.error('获取爬虫统计失败', e)
  }
}

async function toggleSpider(spider) {
  try {
    if (spider.status === 'running') {
      await stopCrawler(spider.spiderName)
      spider.status = 'stopped'
      spider.progress = 0
    } else {
      await startCrawler(spider.spiderName)
      spider.status = 'running'
      spider.progress = 0
    }
  } catch (e) {
    console.error('操作爬虫失败', e)
  }
}

function viewStats(spider) {
  console.log('查看统计', spider)
}

function createTask() {
  showAddDialog.value = false
}

onMounted(() => {
  fetchCrawlerList()
})
</script>

<style scoped>
.crawler-page {
  padding: 20px;
  animation: fadeIn 0.6s ease;
  min-height: calc(100vh - 64px);
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(15px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Page Header */
.page-header {
  padding: var(--spacing-6) 28px;
  margin-bottom: var(--spacing-5);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.header-left h2 {
  font-size: var(--font-size-title3);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-1) 0;
  letter-spacing: var(--letter-spacing-title);
}

.header-subtitle {
  font-size: var(--font-size-footnote);
  color: var(--color-text-secondary);
  margin: 0;
}

.create-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Crawler Summary */
.crawler-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-4);
}

.summary-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-4) var(--spacing-5);
  border-radius: var(--radius-large);
  background: var(--color-surface);
  border: 1px solid var(--color-border-subtle);
  transition: all var(--transition-normal);
}

.summary-item:hover {
  background: var(--color-surface-hover);
  transform: translateY(-2px);
}

.summary-item.running {
  border-color: var(--color-success-light);
  background: var(--color-success-light);
}

.summary-item.stopped {
  border-color: var(--color-border);
  background: var(--color-surface);
}

.summary-item.total {
  border-color: var(--color-info-light);
  background: var(--color-info-light);
}

.summary-item.success {
  border-color: var(--color-accent-light);
  background: var(--color-accent-light);
}

.summary-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-medium);
  display: flex;
  align-items: center;
  justify-content: center;
}

.summary-item.running .summary-icon { background: var(--color-success-light); color: var(--color-success); }
.summary-item.stopped .summary-icon { background: rgba(100, 116, 139, 0.15); color: var(--color-text-tertiary); }
.summary-item.total .summary-icon { background: var(--color-info-light); color: var(--color-info); }
.summary-item.success .summary-icon { background: var(--color-accent-light); color: var(--color-accent); }

.summary-icon svg { width: 22px; height: 22px; }

.summary-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.summary-value {
  font-size: var(--font-size-title2);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  font-variant-numeric: tabular-nums;
  letter-spacing: var(--letter-spacing-headline);
}

.summary-label {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

/* Spider Cards Grid */
.crawler-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-5);
}

.spider-card {
  padding: var(--spacing-5);
  position: relative;
  overflow: hidden;
  animation: slideUp 0.5s ease both;
}

.spider-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.spider-card.running::before {
  opacity: 1;
  background: var(--color-success);
}

.card-glow {
  position: absolute;
  top: -40px;
  right: -40px;
  width: 120px;
  height: 120px;
  border-radius: var(--radius-full);
  opacity: 0.06;
  filter: blur(50px);
  transition: opacity var(--transition-normal);
}

.spider-card:hover .card-glow {
  opacity: 0.12;
}

.card-glow.running { background: var(--color-success); }
.card-glow.stopped { background: var(--color-text-tertiary); }

@keyframes slideUp {
  from { opacity: 0; transform: translateY(25px); }
  to { opacity: 1; transform: translateY(0); }
}

.spider-header {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-3);
  margin-bottom: var(--spacing-5);
}

.spider-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all var(--transition-normal);
}

.spider-card:hover .spider-icon {
  transform: scale(1.05);
}

.spider-icon svg { width: 24px; height: 24px; }

.spider-icon.running { background: var(--color-success-light); color: var(--color-success); }
.spider-icon.stopped { background: rgba(100, 116, 139, 0.12); color: var(--color-text-tertiary); }

.spider-info {
  flex: 1;
  min-width: 0;
}

.spider-name {
  font-size: var(--font-size-callout);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin-bottom: var(--spacing-1);
}

.spider-source {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

.source-tag {
  font-size: var(--font-size-nano);
  padding: 2px var(--spacing-2);
  border-radius: var(--radius-small);
  background: var(--color-info-light);
  color: var(--color-accent);
}

.spider-status-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-semibold);
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-medium);
  flex-shrink: 0;
}

.spider-status-badge .status-dot {
  width: 6px;
  height: 6px;
  border-radius: var(--radius-full);
}

.spider-status-badge.running {
  color: var(--color-success);
  background: var(--color-success-light);
}

.spider-status-badge.running .status-dot {
  background: var(--color-success);
  animation: pulse 2s ease-in-out infinite;
}

.spider-status-badge.stopped {
  color: var(--color-text-tertiary);
  background: rgba(100, 116, 139, 0.1);
}

.spider-status-badge.stopped .status-dot {
  background: var(--color-text-tertiary);
}

@keyframes pulse {
  0%, 100% { opacity: 1; box-shadow: 0 0 0 0 rgba(34, 197, 94, 0.4); }
  50% { opacity: 0.8; box-shadow: 0 0 0 4px rgba(34, 197, 94, 0); }
}

.spider-stats {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  padding: var(--spacing-4);
  background: var(--color-surface);
  border-radius: var(--radius-medium);
  margin-bottom: var(--spacing-4);
}

.stat-item {
  flex: 1;
  text-align: center;
}

.stat-value {
  font-size: var(--font-size-headline);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  font-variant-numeric: tabular-nums;
}

.stat-value.excellent { color: var(--color-success); }
.stat-value.good { color: var(--color-info); }
.stat-value.fair { color: var(--color-warning); }
.stat-value.poor { color: var(--color-danger); }

.stat-label {
  font-size: var(--font-size-nano);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: var(--color-border-subtle);
}

.spider-progress {
  margin-bottom: var(--spacing-4);
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-2);
}

.progress-label {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

.progress-value {
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-semibold);
  color: var(--color-accent);
}

.progress-bar {
  height: 6px;
  background: var(--color-border-subtle);
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: var(--color-success);
  border-radius: 3px;
  transition: width 0.5s ease;
  position: relative;
}

.progress-glow {
  position: absolute;
  top: 0;
  right: 0;
  width: 30px;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3));
  animation: progressShine 1.5s ease-in-out infinite;
}

@keyframes progressShine {
  0% { opacity: 0; transform: translateX(-100%); }
  50% { opacity: 1; }
  100% { opacity: 0; transform: translateX(100%); }
}

.spider-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  font-size: var(--font-size-nano);
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-4);
}

.spider-actions {
  display: flex;
  gap: var(--spacing-2);
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-1);
  transition: all var(--transition-fast);
}

.action-btn:hover {
  transform: translateY(-2px);
}

.action-btn.secondary {
  background: var(--color-surface);
  border-color: var(--color-border);
  color: var(--color-text-secondary);
}

.action-btn.secondary:hover {
  background: var(--color-surface-hover);
  border-color: var(--color-border);
}

/* Empty State */
.empty-state {
  padding: 60px 40px;
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--spacing-5);
  background: var(--color-accent-light);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-accent);
}

.empty-icon svg {
  width: 40px;
  height: 40px;
}

.empty-state h3 {
  font-size: var(--font-size-callout);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-2) 0;
}

.empty-state p {
  font-size: var(--font-size-footnote);
  color: var(--color-text-secondary);
  margin: 0;
}

/* Source Option */
.source-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.source-dot {
  width: 8px;
  height: 8px;
  border-radius: var(--radius-full);
}

.source-dot.weibo { background: #ff6b6b; }
.source-dot.zhihu { background: #0084ff; }
.source-dot.news { background: var(--color-success); }
.source-dot.tieba { background: #ffc107; }
.source-dot.bilibili { background: #fb7299; }
.source-dot.douyin { background: #000; }

/* Responsive */
@media (max-width: 1400px) {
  .crawler-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .crawler-summary {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .crawler-page {
    padding: var(--spacing-3);
  }

  .page-header {
    padding: var(--spacing-4);
  }

  .crawler-grid {
    grid-template-columns: 1fr;
  }

  .crawler-summary {
    grid-template-columns: 1fr;
  }
}
</style>
