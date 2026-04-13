<template>
  <div class="sentiment-page">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>舆情分析</h2>
          <p class="header-subtitle">实时监控网络舆情动态</p>
        </div>
        <div class="header-stats">
          <div class="header-stat">
            <span class="stat-number">{{ total.toLocaleString() }}</span>
            <span class="stat-label">数据总量</span>
          </div>
        </div>
      </div>
      <div class="header-actions">
        <div class="search-box">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="search-icon">
            <circle cx="11" cy="11" r="8"/>
            <line x1="21" y1="21" x2="16.65" y2="16.65"/>
          </svg>
          <input
            v-model="filter.keyword"
            placeholder="搜索关键词..."
            class="search-input"
          />
        </div>
        <el-select v-model="filter.source" placeholder="数据源" class="filter-select">
          <el-option label="全部数据源" value=""/>
          <el-option label="微博" value="weibo">
            <span class="source-option"><span class="source-dot weibo"></span>微博</span>
          </el-option>
          <el-option label="知乎" value="zhihu">
            <span class="source-option"><span class="source-dot zhihu"></span>知乎</span>
          </el-option>
          <el-option label="新闻" value="news">
            <span class="source-option"><span class="source-dot news"></span>新闻</span>
          </el-option>
        </el-select>
        <el-select v-model="filter.sentiment" placeholder="情感" class="filter-select">
          <el-option label="全部情感" value=""/>
          <el-option label="正面" value="positive">
            <span class="sentiment-option positive">正面</span>
          </el-option>
          <el-option label="中性" value="neutral">
            <span class="sentiment-option neutral">中性</span>
          </el-option>
          <el-option label="负面" value="negative">
            <span class="sentiment-option negative">负面</span>
          </el-option>
        </el-select>
      </div>
    </div>

    <!-- Stats Summary -->
    <div class="sentiment-summary">
      <div class="summary-card positive apple-card">
        <div class="summary-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <circle cx="12" cy="12" r="10"/>
            <path d="M8 14s1.5 2 4 2 4-2 4-2"/>
            <line x1="9" y1="9" x2="9.01" y2="9"/>
            <line x1="15" y1="9" x2="15.01" y2="9"/>
          </svg>
        </div>
        <div class="summary-info">
          <span class="summary-value">{{ positiveCount }}</span>
          <span class="summary-label">正面</span>
        </div>
        <div class="summary-bar">
          <div class="bar-fill positive" :style="{ width: positivePercent + '%' }"></div>
        </div>
      </div>
      <div class="summary-card neutral apple-card">
        <div class="summary-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <circle cx="12" cy="12" r="10"/>
            <line x1="8" y1="15" x2="16" y2="15"/>
            <line x1="9" y1="9" x2="9.01" y2="9"/>
            <line x1="15" y1="9" x2="15.01" y2="9"/>
          </svg>
        </div>
        <div class="summary-info">
          <span class="summary-value">{{ neutralCount }}</span>
          <span class="summary-label">中性</span>
        </div>
        <div class="summary-bar">
          <div class="bar-fill neutral" :style="{ width: neutralPercent + '%' }"></div>
        </div>
      </div>
      <div class="summary-card negative apple-card">
        <div class="summary-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <circle cx="12" cy="12" r="10"/>
            <path d="M16 16s-1.5-2-4-2-4 2-4 2"/>
            <line x1="9" y1="9" x2="9.01" y2="9"/>
            <line x1="15" y1="9" x2="15.01" y2="9"/>
          </svg>
        </div>
        <div class="summary-info">
          <span class="summary-value">{{ negativeCount }}</span>
          <span class="summary-label">负面</span>
        </div>
        <div class="summary-bar">
          <div class="bar-fill negative" :style="{ width: negativePercent + '%' }"></div>
        </div>
      </div>
    </div>

    <!-- Data Table -->
    <div class="table-container apple-card">
      <el-table
        :data="tableData"
        stripe
        style="width:100%"
        :row-class-name="tableRowClassName"
        v-loading="loading"
        class="sentiment-table"
      >
        <el-table-column prop="title" label="标题" min-width="300">
          <template #default="{ row }">
            <div class="title-cell">
              <span class="title-text">{{ row.title }}</span>
              <span class="title-source" v-if="row.source">{{ row.source }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sentiment" label="情感" width="100">
          <template #default="{ row }">
            <span class="sentiment-tag" :class="row.sentiment">
              <span class="tag-dot"></span>
              {{ row.sentiment === 'positive' ? '正面' : row.sentiment === 'negative' ? '负面' : '中性' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="情感分" width="110" sortable>
          <template #default="{ row }">
            <div class="score-container">
              <span class="score-value" :class="getScoreClass(row.score)">{{ row.score?.toFixed(2) || '0.00' }}</span>
              <div class="score-bar">
                <div class="score-bar-fill" :class="getScoreClass(row.score)" :style="{ width: (row.score * 100) + '%' }"></div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="heat" label="热度" width="100" sortable>
          <template #default="{ row }">
            <span class="heat-value">
              <svg viewBox="0 0 24 24" fill="currentColor" width="12" height="12">
                <path d="M12 2c-5.33 4.55-8 8.48-8 11.8 0 4.98 3.8 8.2 8 8.2s8-3.22 8-8.2c0-3.32-2.67-7.25-8-11.8z"/>
              </svg>
              {{ row.heat || 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="170">
          <template #default="{ row }">
            <span class="time-value">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="12" height="12">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
              {{ formatTime(row.publishTime) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link type="primary" size="small" class="action-btn detail-btn">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
                详情
              </el-button>
              <el-button link type="danger" size="small" @click="handleDelete(row)" class="action-btn delete-btn">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <polyline points="3 6 5 6 21 6"/>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                </svg>
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <EmptyState
            type="data"
            title="暂无舆情数据"
            description="当前没有舆情数据，请稍后再试或调整筛选条件"
            :show-refresh="true"
            @refresh="fetchData"
          />
        </template>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          background
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted, computed } from 'vue'
import { getSentimentList, deleteSentiment } from '@/api/sentiment'
import EmptyState from '@/components/common/EmptyState.vue'
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()

const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const loading = ref(false)
const filter = reactive({ source: '', sentiment: '', keyword: '' })

const tableData = ref([])
const positiveCount = ref(0)
const neutralCount = ref(0)
const negativeCount = ref(0)

const positivePercent = computed(() => {
  if (!total.value) return 0
  return Math.round((positiveCount.value / total.value) * 100)
})

const neutralPercent = computed(() => {
  if (!total.value) return 0
  return Math.round((neutralCount.value / total.value) * 100)
})

const negativePercent = computed(() => {
  if (!total.value) return 0
  return Math.round((negativeCount.value / total.value) * 100)
})

function formatTime(time) {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function getScoreClass(score) {
  if (!score) return 'neutral'
  if (score >= 0.6) return 'positive'
  if (score <= 0.3) return 'negative'
  return 'neutral'
}

async function fetchData() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      keyword: filter.keyword || undefined,
      source: filter.source || undefined,
      sentiment: filter.sentiment || undefined
    }
    const res = await getSentimentList(params)
    if (res.code === 200) {
      tableData.value = res.data?.list || []
      total.value = res.data?.total || 0

      // Calculate sentiment counts from data
      let pos = 0, neu = 0, neg = 0
      tableData.value.forEach(item => {
        if (item.sentiment === 'positive') pos++
        else if (item.sentiment === 'negative') neg++
        else neu++
      })
      positiveCount.value = pos
      neutralCount.value = neu
      negativeCount.value = neg
    }
  } catch (e) {
    console.error('获取舆情列表失败', e)
  } finally {
    loading.value = false
  }
}

async function handleDelete(row) {
  try {
    await deleteSentiment(row.id)
    fetchData()
  } catch (e) {
    console.error('删除失败', e)
  }
}

function tableRowClassName({ row }) {
  if (row.sentiment === 'negative' && row.score < 0.3) return 'danger-row'
  return ''
}

watch([currentPage, () => filter.keyword, () => filter.source, () => filter.sentiment], () => {
  fetchData()
})

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.sentiment-page {
  padding: var(--spacing-5);
  animation: fadeIn 0.6s ease;
  min-height: calc(100vh - 64px);
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(15px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Page Header */
.page-header {
  padding: var(--spacing-6) var(--spacing-7);
  margin-bottom: var(--spacing-5);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-5);
}

.header-left h2 {
  font-size: var(--font-size-title3);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-1) 0;
  letter-spacing: var(--letter-spacing-title);
  line-height: var(--line-height-title);
}

.header-subtitle {
  font-size: var(--font-size-caption);
  color: var(--color-text-secondary);
  margin: 0;
  letter-spacing: var(--letter-spacing-caption);
}

.header-stats {
  display: flex;
  gap: var(--spacing-6);
}

.header-stat {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.stat-number {
  font-size: var(--font-size-title2);
  font-weight: var(--font-weight-bold);
  color: var(--color-accent);
  font-variant-numeric: tabular-nums;
  letter-spacing: var(--letter-spacing-headline);
}

.stat-label {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

.header-actions {
  display: flex;
  gap: var(--spacing-3);
  flex-wrap: wrap;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 14px;
  width: 18px;
  height: 18px;
  color: var(--color-text-secondary);
  pointer-events: none;
}

.search-input {
  width: 240px;
  height: 40px;
  padding: 0 16px 0 42px;
  font-size: var(--font-size-subhead);
  color: var(--color-text);
  background: var(--color-input-bg);
  border: 1px solid var(--color-input-border);
  border-radius: var(--radius-medium);
  outline: none;
  transition: all var(--transition-fast);
}

.search-input:focus {
  border-color: var(--color-accent);
  box-shadow: var(--focus-ring);
  background: var(--color-input-bg);
}

.search-input::placeholder {
  color: var(--color-input-placeholder);
}

.filter-select {
  width: 140px;
}

.filter-select :deep(.el-select__wrapper) {
  height: 40px !important;
  border-radius: var(--radius-medium) !important;
}

.source-option {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

.source-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.source-dot.weibo { background: #ff6b6b; }
.source-dot.zhihu { background: #0084ff; }
.source-dot.news { background: var(--color-success); }

.sentiment-option {
  padding: 2px var(--spacing-2);
  border-radius: var(--radius-small);
  font-size: var(--font-size-micro);
}

.sentiment-option.positive { color: var(--color-success); background: var(--color-success-light); }
.sentiment-option.neutral { color: var(--color-text-secondary); background: var(--color-surface); }
.sentiment-option.negative { color: var(--color-danger); background: var(--color-danger-light); }

/* Summary Cards */
.sentiment-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-4);
  margin-bottom: var(--spacing-5);
}

.summary-card {
  padding: var(--spacing-5);
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
}

.summary-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
}

.summary-card.positive .summary-icon {
  background: var(--color-success-light);
  color: var(--color-success);
}

.summary-card.neutral .summary-icon {
  background: var(--color-surface);
  color: var(--color-text-secondary);
}

.summary-card.negative .summary-icon {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.summary-icon svg {
  width: 24px;
  height: 24px;
}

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
}

.summary-label {
  font-size: var(--font-size-caption);
  color: var(--color-text-secondary);
}

.summary-bar {
  flex: 1;
  height: 6px;
  background: var(--color-surface);
  border-radius: 3px;
  overflow: hidden;
  margin-left: auto;
}

.bar-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.6s ease;
}

.bar-fill.positive { background: var(--color-success); }
.bar-fill.neutral { background: var(--color-text-secondary); }
.bar-fill.negative { background: var(--color-danger); }

/* Table Container */
.table-container {
  padding: 0;
  overflow: hidden;
}

.sentiment-table {
  border-radius: var(--radius-large);
}

/* Title Cell */
.title-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title-text {
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}

.title-source {
  font-size: var(--font-size-nano);
  color: var(--color-text-secondary);
}

/* Sentiment Tag */
.sentiment-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: var(--radius-small);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-semibold);
}

.sentiment-tag .tag-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.sentiment-tag.positive {
  color: var(--color-success);
  background: var(--color-success-light);
}

.sentiment-tag.positive .tag-dot { background: var(--color-success); }

.sentiment-tag.neutral {
  color: var(--color-text-secondary);
  background: var(--color-surface);
}

.sentiment-tag.neutral .tag-dot { background: var(--color-text-secondary); }

.sentiment-tag.negative {
  color: var(--color-danger);
  background: var(--color-danger-light);
}

.sentiment-tag.negative .tag-dot { background: var(--color-danger); }

/* Score */
.score-container {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.score-value {
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-semibold);
  font-variant-numeric: tabular-nums;
}

.score-value.positive { color: var(--color-success); }
.score-value.neutral { color: var(--color-text-secondary); }
.score-value.negative { color: var(--color-danger); }

.score-bar {
  width: 70px;
  height: 4px;
  background: var(--color-surface);
  border-radius: 2px;
  overflow: hidden;
}

.score-bar-fill {
  height: 100%;
  border-radius: 2px;
  transition: width 0.4s ease;
}

.score-bar-fill.positive { background: var(--color-success); }
.score-bar-fill.neutral { background: var(--color-text-secondary); }
.score-bar-fill.negative { background: var(--color-danger); }

/* Heat */
.heat-value {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-size-caption);
  color: var(--color-warning);
}

/* Time */
.time-value {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

/* Actions */
.action-buttons {
  display: flex;
  gap: var(--spacing-2);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  transition: all var(--transition-fast);
}

.action-btn:hover {
  transform: translateY(-1px);
}

.detail-btn:hover {
  color: var(--color-accent) !important;
}

.delete-btn:hover {
  color: var(--color-danger) !important;
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: var(--spacing-4) var(--spacing-5);
  border-top: 1px solid var(--color-border-subtle);
}

/* Danger Row */
:deep(.danger-row) {
  background: var(--color-danger-light) !important;
}

:deep(.danger-row:hover > td) {
  background: rgba(255, 59, 48, 0.06) !important;
}

/* Responsive */
@media (max-width: 1200px) {
  .sentiment-summary {
    grid-template-columns: 1fr;
  }

  .summary-card {
    padding: var(--spacing-4);
  }
}

@media (max-width: 768px) {
  .sentiment-page {
    padding: var(--spacing-3);
  }

  .page-header {
    padding: var(--spacing-4);
  }

  .header-content {
    flex-direction: column;
    gap: var(--spacing-3);
  }

  .header-actions {
    width: 100%;
  }

  .search-box {
    width: 100%;
  }

  .search-input {
    width: 100%;
  }

  .filter-select {
    flex: 1;
    min-width: 100px;
  }
}
</style>
