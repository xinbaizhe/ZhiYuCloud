<template>
  <div class="report-page">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>报告管理</h2>
          <p class="header-subtitle">生成和管理舆情分析报告</p>
        </div>
        <el-button type="primary" class="create-btn" @click="showGenerateDialog = true">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
            <polyline points="14 2 14 8 20 8"/>
            <line x1="12" y1="18" x2="12" y2="12"/>
            <line x1="9" y1="15" x2="15" y2="15"/>
          </svg>
          生成报告
        </el-button>
      </div>

      <!-- Report Stats -->
      <div class="report-summary" v-if="Object.keys(stats).length > 0">
        <div class="summary-item">
          <div class="summary-icon total">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
              <polyline points="14 2 14 8 20 8"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ stats.total || 0 }}</span>
            <span class="summary-label">报告总数</span>
          </div>
        </div>
        <div class="summary-item">
          <div class="summary-icon success">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ stats.completed || 0 }}</span>
            <span class="summary-label">已完成</span>
          </div>
        </div>
        <div class="summary-item">
          <div class="summary-icon generating">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ stats.generating || 0 }}</span>
            <span class="summary-label">生成中</span>
          </div>
        </div>
        <div class="summary-item">
          <div class="summary-icon failed">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="12" cy="12" r="10"/>
              <line x1="15" y1="9" x2="9" y2="15"/>
              <line x1="9" y1="9" x2="15" y2="15"/>
            </svg>
          </div>
          <div class="summary-info">
            <span class="summary-value">{{ stats.failed || 0 }}</span>
            <span class="summary-label">失败</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Report Grid -->
    <div class="report-grid" v-if="reports.length > 0">
      <div
        v-for="(report, index) in reports"
        :key="report.id"
        class="report-card apple-card"
        :style="{ animationDelay: index * 80 + 'ms' }"
      >
        <div class="card-preview" :style="{ background: getReportGradient(report.type) }">
          <div class="preview-decoration">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" opacity="0.3">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
              <polyline points="14 2 14 8 20 8"/>
            </svg>
          </div>
          <div class="report-type">{{ report.typeText }}</div>
          <div class="status-badge" :class="report.status">
            <span class="status-dot"></span>
            {{ report.status }}
          </div>
        </div>

        <div class="card-body">
          <div class="report-title">{{ report.title }}</div>
          <div class="report-meta">
            <span class="meta-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="12" height="12">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
              {{ report.createTime }}
            </span>
            <span class="meta-item">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="12" height="12">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
              </svg>
              {{ formatFileSize(report.fileSize) }}
            </span>
          </div>
          <div class="report-tags" v-if="report.keywords">
            <span class="tag" v-for="kw in report.keywords.split(',').slice(0, 3)" :key="kw">{{ kw }}</span>
          </div>
        </div>

        <div class="card-actions">
          <el-button
            size="small"
            class="action-btn"
            :disabled="report.status !== '已完成'"
            @click="handleDownload(report)"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
              <polyline points="7 10 12 15 17 10"/>
              <line x1="12" y1="15" x2="12" y2="3"/>
            </svg>
            下载
          </el-button>
          <el-button
            size="small"
            class="action-btn secondary"
            :disabled="report.status !== '已完成'"
            @click="handlePreview(report)"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
              <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
              <circle cx="12" cy="12" r="3"/>
            </svg>
            预览
          </el-button>
          <el-button size="small" class="action-btn danger" @click="handleDelete(report)">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
              <polyline points="3 6 5 6 21 6"/>
              <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
            </svg>
          </el-button>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else-if="!loading" class="empty-state apple-card">
      <div class="empty-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
          <polyline points="14 2 14 8 20 8"/>
          <line x1="12" y1="18" x2="12" y2="12"/>
          <line x1="9" y1="15" x2="15" y2="15"/>
        </svg>
      </div>
      <h3>暂无报告</h3>
      <p>点击上方按钮生成您的第一份报告</p>
      <el-button type="primary" @click="showGenerateDialog = true" class="empty-btn">
        生成报告
      </el-button>
    </div>

    <!-- Generate Report Dialog -->
    <el-dialog v-model="showGenerateDialog" title="生成报告" width="520px" class="apple-dialog">
      <el-form :model="generateForm" label-position="top" class="report-form">
        <el-form-item label="报告类型">
          <el-select v-model="generateForm.type" style="width:100%" class="apple-select">
            <el-option label="日报" value="DAILY">
              <span class="type-option"><span class="type-dot daily"></span>日报</span>
            </el-option>
            <el-option label="周报" value="WEEKLY">
              <span class="type-option"><span class="type-dot weekly"></span>周报</span>
            </el-option>
            <el-option label="月报" value="MONTHLY">
              <span class="type-option"><span class="type-dot monthly"></span>月报</span>
            </el-option>
            <el-option label="专题报告" value="TOPIC">
              <span class="type-option"><span class="type-dot topic"></span>专题报告</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="报告格式">
          <el-select v-model="generateForm.format" style="width:100%" class="apple-select">
            <el-option label="Excel" value="EXCEL">
              <span class="format-option">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                  <polyline points="14 2 14 8 20 8"/>
                </svg>
                Excel
              </span>
            </el-option>
            <el-option label="PDF" value="PDF">
              <span class="format-option">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                  <polyline points="14 2 14 8 20 8"/>
                </svg>
                PDF
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="generateForm.keywords" placeholder="输入关键词，用逗号分隔" class="apple-input" />
        </el-form-item>
        <el-form-item label="数据源">
          <el-select v-model="generateForm.sources" multiple placeholder="选择数据源" style="width:100%" class="apple-select">
            <el-option label="微博" value="WEIBO">
              <span class="source-option"><span class="source-dot weibo"></span>微博</span>
            </el-option>
            <el-option label="知乎" value="ZHIHU">
              <span class="source-option"><span class="source-dot zhihu"></span>知乎</span>
            </el-option>
            <el-option label="新闻" value="NEWS">
              <span class="source-option"><span class="source-dot news"></span>新闻</span>
            </el-option>
            <el-option label="贴吧" value="TIEBA">
              <span class="source-option"><span class="source-dot tieba"></span>贴吧</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width:100%"
            class="apple-select"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showGenerateDialog = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" :loading="generating" @click="handleGenerate" class="submit-btn">
          <svg v-if="!generating" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
          生成报告
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReportList, generateReport, downloadReport, deleteReport, getReportStats } from '@/api/report'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const generating = ref(false)
const showGenerateDialog = ref(false)
const reports = ref([])
const stats = ref({})
const dateRange = ref([])

const generateForm = reactive({
  type: 'WEEKLY',
  format: 'EXCEL',
  keywords: '',
  sources: []
})

const gradientMap = {
  '日报': 'linear-gradient(135deg, #0071e3 0%, #0077ed 100%)',
  '周报': 'linear-gradient(135deg, #30d158 0%, #28a745 100%)',
  '月报': 'linear-gradient(135deg, #ff9f0a 0%, #e68a00 100%)',
  '专题': 'linear-gradient(135deg, #5e5ce6 0%, #7c7bf0 100%)'
}

function getReportGradient(type) {
  return gradientMap[type] || gradientMap['周报']
}

function formatFileSize(bytes) {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + 'B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + 'KB'
  return (bytes / (1024 * 1024)).toFixed(1) + 'MB'
}

function getStatusClass(status) {
  if (status === '已完成') return 'success'
  if (status === '生成中') return 'generating'
  if (status === '失败') return 'failed'
  return ''
}

async function fetchReports() {
  loading.value = true
  try {
    const res = await getReportList({ page: 1, size: 100 })
    if (res.code === 200) {
      reports.value = res.data?.list || []
    }
  } catch (e) {
    console.error('获取报告列表失败', e)
  } finally {
    loading.value = false
  }
}

async function fetchStats() {
  try {
    const res = await getReportStats()
    if (res.code === 200) {
      stats.value = res.data || {}
    }
  } catch (e) {
    console.error('获取报告统计失败', e)
  }
}

async function handleGenerate() {
  generating.value = true
  try {
    const data = {
      type: generateForm.type,
      format: generateForm.format,
      keywords: generateForm.keywords,
      sources: generateForm.sources.join(','),
      startDate: dateRange.value?.[0] || null,
      endDate: dateRange.value?.[1] || null
    }
    await generateReport(data)
    showGenerateDialog.value = false
    ElMessage.success('报告生成任务已提交')
    fetchReports()
    fetchStats()
  } catch (e) {
    console.error('生成报告失败', e)
    ElMessage.error('生成报告失败')
  } finally {
    generating.value = false
  }
}

async function handleDownload(report) {
  try {
    const res = await downloadReport(report.id)
    if (res.code === 200 && res.data?.filePath) {
      ElMessage.success('报告下载成功')
      window.open(res.data.filePath, '_blank')
    }
  } catch (e) {
    console.error('下载失败', e)
    ElMessage.error('下载失败')
  }
}

function handlePreview(report) {
  console.log('预览报告', report)
  ElMessage.info('预览功能开发中')
}

async function handleDelete(report) {
  try {
    await deleteReport(report.id)
    ElMessage.success('删除成功')
    fetchReports()
    fetchStats()
  } catch (e) {
    console.error('删除失败', e)
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  fetchReports()
  fetchStats()
})
</script>

<style scoped>
.report-page {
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
  padding: var(--spacing-6);
  margin-bottom: var(--spacing-5);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-6);
}

.header-left h2 {
  font-size: var(--font-size-title3);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-1) 0;
}

.header-subtitle {
  font-size: var(--font-size-footnote);
  color: var(--color-text-muted);
  margin: 0;
}

.create-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Report Summary */
.report-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-4);
}

.summary-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  padding: var(--spacing-4) var(--spacing-5);
  border-radius: var(--radius-large);
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.05);
  transition: all var(--transition-normal);
}

.summary-item:hover {
  background: rgba(255, 255, 255, 0.04);
  transform: translateY(-2px);
}

.summary-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-medium);
  display: flex;
  align-items: center;
  justify-content: center;
}

.summary-icon.total { background: var(--color-info-light); color: var(--color-info); }
.summary-icon.success { background: var(--color-success-light); color: var(--color-success); }
.summary-icon.generating { background: var(--color-warning-light); color: var(--color-warning); }
.summary-icon.failed { background: var(--color-danger-light); color: var(--color-danger); }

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
}

.summary-label {
  font-size: var(--font-size-caption);
  color: var(--color-text-muted);
}

/* Report Grid */
.report-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-5);
}

.report-card {
  padding: 0;
  overflow: hidden;
  animation: slideUp 0.5s ease both;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(25px); }
  to { opacity: 1; transform: translateY(0); }
}

.card-preview {
  height: 130px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.preview-decoration {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 150px;
  height: 150px;
  opacity: 0.2;
}

.preview-decoration svg {
  width: 100%;
  height: 100%;
}

.report-type {
  font-size: 26px;
  font-weight: var(--font-weight-bold);
  color: rgba(255, 255, 255, 0.95);
  letter-spacing: 6px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  z-index: 1;
}

.status-badge {
  position: absolute;
  top: var(--spacing-3);
  right: var(--spacing-3);
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-semibold);
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-small);
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(4px);
  color: white;
}

.status-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: white;
}

.status-badge.generating .status-dot {
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.card-body {
  padding: var(--spacing-5);
}

.report-title {
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin-bottom: var(--spacing-3);
  line-height: 1.4;
}

.report-meta {
  display: flex;
  gap: var(--spacing-4);
  margin-bottom: var(--spacing-3);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: var(--font-size-caption);
  color: var(--color-text-muted);
}

.report-tags {
  display: flex;
  gap: var(--spacing-2);
  flex-wrap: wrap;
}

.tag {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: var(--radius-small);
  background: var(--color-accent-light);
  color: var(--color-accent);
}

.card-actions {
  padding: var(--spacing-4) var(--spacing-5);
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  display: flex;
  gap: var(--spacing-2);
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  transition: all var(--transition-fast);
}

.action-btn:hover:not(:disabled) {
  transform: translateY(-2px);
}

.action-btn:disabled {
  opacity: 0.5;
}

.action-btn.secondary {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.1);
  color: var(--color-text-secondary);
}

.action-btn.secondary:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.08);
}

.action-btn.danger {
  flex: 0;
  padding: 0 12px;
  background: var(--color-danger-light);
  border-color: var(--color-danger);
  color: var(--color-danger);
}

.action-btn.danger:hover {
  background: rgba(239, 68, 68, 0.2) !important;
}

/* Empty State */
.empty-state {
  padding: var(--spacing-12) var(--spacing-10);
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--spacing-5);
  background: var(--color-accent-light);
  border-radius: var(--radius-large);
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
  font-size: var(--font-size-headline);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-2) 0;
}

.empty-state p {
  font-size: var(--font-size-base, 14px);
  color: var(--color-text-muted);
  margin: 0 0 var(--spacing-6) 0;
}

.empty-btn {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Select Options */
.type-option,
.format-option,
.source-option {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

.type-dot,
.source-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.type-dot.daily { background: var(--color-accent); }
.type-dot.weekly { background: var(--color-success); }
.type-dot.monthly { background: var(--color-warning); }
.type-dot.topic { background: var(--color-info); }

.source-dot.weibo { background: #ff6b6b; }
.source-dot.zhihu { background: #0084ff; }
.source-dot.news { background: #22c55e; }
.source-dot.tieba { background: #ffc107; }

.format-option {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Responsive */
@media (max-width: 1400px) {
  .report-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .report-summary {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .report-page {
    padding: var(--spacing-3);
  }

  .page-header {
    padding: var(--spacing-4);
  }

  .report-grid {
    grid-template-columns: 1fr;
  }

  .report-summary {
    grid-template-columns: 1fr;
  }
}
</style>
