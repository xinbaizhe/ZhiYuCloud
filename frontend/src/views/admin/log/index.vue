<template>
  <div class="log-management">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>操作日志</h2>
          <p class="header-subtitle">查看系统用户操作记录</p>
        </div>
        <div class="header-actions">
          <el-button @click="handleRefresh" class="refresh-btn">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
              <polyline points="23 4 23 10 17 10"/>
              <polyline points="1 20 1 14 7 14"/>
              <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
            </svg>
            刷新
          </el-button>
        </div>
      </div>
    </div>

    <!-- Filter Card -->
    <div class="filter-card apple-card">
      <div class="filter-row">
        <el-input
          v-model="filterForm.username"
          placeholder="操作用户"
          class="filter-input"
          clearable
        />
        <el-select v-model="filterForm.operation" placeholder="操作类型" class="filter-input" clearable>
          <el-option label="登录" value="登录" />
          <el-option label="登出" value="登出" />
          <el-option label="创建" value="创建" />
          <el-option label="更新" value="更新" />
          <el-option label="删除" value="删除" />
        </el-select>
        <el-select v-model="filterForm.status" placeholder="状态" class="filter-input" clearable>
          <el-option label="成功" :value="1" />
          <el-option label="异常" :value="0" />
        </el-select>
        <el-date-picker
          v-model="filterForm.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="filter-date"
        />
        <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
        <el-button @click="handleReset" class="reset-btn">重置</el-button>
      </div>
    </div>

    <!-- Logs Table -->
    <div class="table-container apple-card">
      <el-table
        :data="logList"
        v-loading="loading"
        stripe
        class="logs-table"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="操作用户" width="120">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="user-avatar">{{ row.username?.charAt(0).toUpperCase() || 'U' }}</div>
              <span class="username">{{ row.username || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="operation" label="操作描述" min-width="180">
          <template #default="{ row }">
            <span class="operation-text">{{ row.operation || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="method" label="请求方法" width="100">
          <template #default="{ row }">
            <span class="method-badge" :class="getMethodClass(row.method)">
              {{ row.method || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="requestUrl" label="请求URL" min-width="200">
          <template #default="{ row }">
            <span class="url-text">{{ row.requestUrl || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP地址" width="140">
          <template #default="{ row }">
            <span class="ip-text">{{ row.ip || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="costTime" label="耗时" width="100">
          <template #default="{ row }">
            <span class="cost-time" :class="{ slow: row.costTime > 1000 }">
              {{ row.costTime ? row.costTime + 'ms' : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <span class="status-badge" :class="row.status === 1 ? 'success' : 'error'">
              <span class="status-dot"></span>
              {{ row.status === 1 ? '成功' : '异常' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180">
          <template #default="{ row }">
            <span class="time-cell">{{ formatDate(row.createTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from '@/api/auth'

const logList = ref([])
const loading = ref(false)

const filterForm = reactive({
  username: '',
  operation: '',
  status: null,
  dateRange: null
})

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

function getMethodClass(method) {
  if (!method) return ''
  const m = method.toUpperCase()
  if (m === 'GET') return 'method-get'
  if (m === 'POST') return 'method-post'
  if (m === 'PUT') return 'method-put'
  if (m === 'DELETE') return 'method-delete'
  return ''
}

async function fetchLogs() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.pageSize
    }
    if (filterForm.username) params.username = filterForm.username
    if (filterForm.operation) params.operation = filterForm.operation
    if (filterForm.status !== null) params.status = filterForm.status
    if (filterForm.dateRange && filterForm.dateRange.length === 2) {
      params.startDate = filterForm.dateRange[0].toISOString().split('T')[0]
      params.endDate = filterForm.dateRange[1].toISOString().split('T')[0]
    }

    const res = await axios.get('/api/admin/logs/operations', { params })
    if (res.code === 200) {
      logList.value = res.data.records || res.data || []
      pagination.total = res.data.total || logList.value.length
    }
  } catch (e) {
    ElMessage.error(e.message || '获取日志列表失败')
    // 演示数据
    logList.value = getDemoLogs()
    pagination.total = getDemoLogs().length
  } finally {
    loading.value = false
  }
}

function getDemoLogs() {
  return [
    { id: 1, username: 'admin', operation: '用户登录', method: 'POST', requestUrl: '/api/auth/login', ip: '192.168.1.100', costTime: 125, status: 1, createTime: new Date().toISOString() },
    { id: 2, username: 'admin', operation: '查询舆情数据', method: 'GET', requestUrl: '/api/sentiment/list', ip: '192.168.1.100', costTime: 342, status: 1, createTime: new Date(Date.now() - 60000).toISOString() },
    { id: 3, username: 'admin', operation: '创建爬虫任务', method: 'POST', requestUrl: '/api/crawler/create', ip: '192.168.1.100', costTime: 89, status: 1, createTime: new Date(Date.now() - 120000).toISOString() },
    { id: 4, username: 'admin', operation: '更新系统配置', method: 'PUT', requestUrl: '/api/config/update', ip: '192.168.1.100', costTime: 156, status: 1, createTime: new Date(Date.now() - 180000).toISOString() },
    { id: 5, username: 'admin', operation: '删除告警规则', method: 'DELETE', requestUrl: '/api/alert/rules/1', ip: '192.168.1.100', costTime: 67, status: 1, createTime: new Date(Date.now() - 240000).toISOString() },
  ]
}

function handleSearch() {
  pagination.page = 1
  fetchLogs()
}

function handleReset() {
  filterForm.username = ''
  filterForm.operation = ''
  filterForm.status = null
  filterForm.dateRange = null
  pagination.page = 1
  fetchLogs()
}

function handleRefresh() {
  fetchLogs()
  ElMessage.success('刷新成功')
}

function handleSizeChange(val) {
  pagination.pageSize = val
  fetchLogs()
}

function handlePageChange(val) {
  pagination.page = val
  fetchLogs()
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.log-management {
  padding: var(--spacing-5);
  animation: fadeIn var(--transition-slow);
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

.refresh-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Filter Card */
.filter-card {
  padding: var(--spacing-5) var(--spacing-6);
  margin-bottom: var(--spacing-5);
}

.filter-row {
  display: flex;
  gap: var(--spacing-3);
  flex-wrap: wrap;
  align-items: center;
}

.filter-input {
  width: 160px;
}

.filter-date {
  width: 280px;
}

.search-btn {
  background: var(--color-accent) !important;
  border: none !important;
}

.reset-btn {
  background: var(--color-surface) !important;
  border: 1px solid var(--color-border) !important;
  color: var(--color-text-secondary) !important;
}

/* Table Container */
.table-container {
  padding: 0;
  overflow: hidden;
}

/* User Cell */
.user-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.user-avatar {
  width: 32px;
  height: 32px;
  background: var(--color-accent);
  border-radius: var(--radius-medium);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-semibold);
  color: white;
}

.username {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.operation-text {
  color: var(--color-text);
  font-size: var(--font-size-footnote);
}

/* Method Badge */
.method-badge {
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-small);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-semibold);
  font-family: var(--font-mono);
}

.method-get {
  background: var(--color-success-light);
  color: var(--color-success);
}

.method-post {
  background: var(--color-info-light);
  color: var(--color-info);
}

.method-put {
  background: var(--color-warning-light);
  color: var(--color-warning);
}

.method-delete {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.url-text {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
  font-family: var(--font-mono);
  word-break: break-all;
}

.ip-text {
  font-family: var(--font-mono);
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

.cost-time {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

.cost-time.slow {
  color: var(--color-warning);
  font-weight: var(--font-weight-semibold);
}

/* Status Badge */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-1);
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-medium);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
}

.status-badge .status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-badge.success {
  color: var(--color-success);
  background: var(--color-success-light);
}

.status-badge.success .status-dot {
  background: var(--color-success);
}

.status-badge.error {
  color: var(--color-danger);
  background: var(--color-danger-light);
}

.status-badge.error .status-dot {
  background: var(--color-danger);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.time-cell {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

/* Pagination */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: var(--spacing-4) var(--spacing-5);
  border-top: 1px solid var(--color-border-subtle);
}

/* Responsive */
@media (max-width: 1024px) {
  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-input,
  .filter-date {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .log-management {
    padding: var(--spacing-3);
  }

  .page-header {
    padding: var(--spacing-4);
  }

  .table-container {
    overflow-x: auto;
  }
}
</style>
