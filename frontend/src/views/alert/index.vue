<template>
  <div class="alert-page">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>告警管理</h2>
          <p class="header-subtitle">实时监控系统告警与预警</p>
        </div>
        <el-button type="primary" class="create-btn" @click="showRuleDialog = true">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          新建规则
        </el-button>
      </div>

      <!-- Alert Stats -->
      <div class="alert-stats">
        <div class="stat-item high">
          <div class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
              <line x1="12" y1="9" x2="12" y2="13"/>
              <line x1="12" y1="17" x2="12.01" y2="17"/>
            </svg>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ highCount }}</span>
            <span class="stat-label">高风险告警</span>
          </div>
        </div>
        <div class="stat-item medium">
          <div class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="8" x2="12" y2="12"/>
              <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ mediumCount }}</span>
            <span class="stat-label">中风险告警</span>
          </div>
        </div>
        <div class="stat-item low">
          <div class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="12" cy="12" r="10"/>
              <path d="M8 14s1.5 2 4 2 4-2 4-2"/>
              <line x1="9" y1="9" x2="9.01" y2="9"/>
              <line x1="15" y1="9" x2="15.01" y2="9"/>
            </svg>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ lowCount }}</span>
            <span class="stat-label">低风险告警</span>
          </div>
        </div>
        <div class="stat-item total">
          <div class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
            </svg>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ rules.length }}</span>
            <span class="stat-label">监控规则</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="alert-tabs-container">
      <el-tabs v-model="activeTab" class="alert-tabs">
        <el-tab-pane label="告警规则" name="rules">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
                <line x1="12" y1="18" x2="12" y2="12"/>
                <line x1="9" y1="15" x2="15" y2="15"/>
              </svg>
              告警规则
            </span>
          </template>

          <div class="rules-grid">
            <div
              v-for="(rule, index) in rules"
              :key="rule.id"
              class="rule-card apple-card"
              :class="{ enabled: rule.enabled, [rule.level]: true }"
              :style="{ animationDelay: index * 60 + 'ms' }"
            >
              <div class="rule-glow" :class="rule.level"></div>
              <div class="rule-header">
                <div class="rule-icon" :class="rule.level">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <template v-if="rule.level === 'high'">
                      <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
                      <line x1="12" y1="9" x2="12" y2="13"/>
                      <line x1="12" y1="17" x2="12.01" y2="17"/>
                    </template>
                    <template v-else-if="rule.level === 'medium'">
                      <circle cx="12" cy="12" r="10"/>
                      <line x1="12" y1="8" x2="12" y2="12"/>
                      <line x1="12" y1="16" x2="12.01" y2="16"/>
                    </template>
                    <template v-else>
                      <circle cx="12" cy="12" r="10"/>
                      <path d="M8 14s1.5 2 4 2 4-2 4-2"/>
                      <line x1="9" y1="9" x2="9.01" y2="9"/>
                      <line x1="15" y1="9" x2="15.01" y2="9"/>
                    </template>
                  </svg>
                </div>
                <div class="rule-info">
                  <div class="rule-name">{{ rule.name }}</div>
                  <div class="rule-condition">{{ rule.condition }}</div>
                </div>
                <el-switch v-model="rule.enabled" @change="toggleRule(rule)" class="rule-switch" />
              </div>
              <div class="rule-footer">
                <span class="rule-level-badge" :class="rule.level">
                  <span class="badge-dot"></span>
                  {{ rule.levelText }}
                </span>
                <span class="rule-triggered">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="trigger-icon">
                    <polyline points="13 2 3 2 3 13"/>
                    <path d="M21 12l-4.37 4.37a4 4 0 0 1-5.66 0L3 8"/>
                  </svg>
                  已触发 {{ rule.triggerCount || 0 }} 次
                </span>
                <div class="rule-actions">
                  <el-button link size="small" class="action-btn" @click="editRule(rule)">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                    </svg>
                  </el-button>
                  <el-button link type="danger" size="small" class="action-btn" @click="deleteRule(rule)">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                      <polyline points="3 6 5 6 21 6"/>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                    </svg>
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="告警历史" name="history">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
              告警历史
            </span>
          </template>

          <div class="history-table-container apple-card">
            <el-table :data="history" stripe class="history-table">
              <el-table-column prop="time" label="时间" width="180">
                <template #default="{ row }">
                  <span class="time-cell">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                      <circle cx="12" cy="12" r="10"/>
                      <polyline points="12 6 12 12 16 14"/>
                    </svg>
                    {{ row.time }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="rule" label="触发规则" width="200">
                <template #default="{ row }">
                  <span class="rule-cell">{{ row.rule }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="content" label="告警内容">
                <template #default="{ row }">
                  <span class="content-cell">{{ row.content }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="channel" label="通知渠道" width="130">
                <template #default="{ row }">
                  <span class="channel-badge">{{ row.channel }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <span class="status-badge" :class="row.status">
                    <span class="status-dot"></span>
                    {{ row.statusText }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- Create/Edit Rule Dialog -->
    <el-dialog v-model="showRuleDialog" :title="editingRule ? '编辑告警规则' : '新建告警规则'" width="520px" class="premium-dialog">
      <el-form :model="newRule" label-position="top" class="rule-form">
        <el-form-item label="规则名称">
          <el-input v-model="newRule.name" placeholder="输入规则名称" class="premium-input" />
        </el-form-item>
        <el-form-item label="触发条件">
          <el-select v-model="newRule.type" style="width:100%" class="premium-select">
            <el-option label="负面情感超阈值" value="negative_threshold"/>
            <el-option label="风险关键词命中" value="keyword"/>
            <el-option label="数据量异常" value="data_anomaly"/>
            <el-option label="采集失败" value="crawl_error"/>
          </el-select>
        </el-form-item>
        <el-form-item label="告警级别">
          <el-select v-model="newRule.level" style="width:100%" class="premium-select">
            <el-option label="高风险" value="high"/>
            <el-option label="中风险" value="medium"/>
            <el-option label="低风险" value="low"/>
          </el-select>
        </el-form-item>
        <el-form-item label="通知渠道">
          <el-checkbox-group v-model="newRule.channels" class="channel-group">
            <el-checkbox label="email">
              <span class="channel-option">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                  <polyline points="22,6 12,13 2,6"/>
                </svg>
                邮件
              </span>
            </el-checkbox>
            <el-checkbox label="dingtalk">
              <span class="channel-option">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"/>
                </svg>
                钉钉
              </span>
            </el-checkbox>
            <el-checkbox label="wecom">
              <span class="channel-option">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="14" height="14">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                </svg>
                企业微信
              </span>
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRuleDialog = false" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="createRule" class="submit-btn">
          {{ editingRule ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getAlertRules, createAlertRule, updateAlertRule, deleteAlertRule, getAlertHistory } from '@/api/alert'

const activeTab = ref('rules')
const showRuleDialog = ref(false)
const editingRule = ref(null)
const newRule = reactive({ name: '', type: 'negative_threshold', level: 'medium', channels: ['email'] })
const loading = ref(false)

const rules = ref([])
const history = ref([])

const highCount = computed(() => rules.value.filter(r => r.level === 'high').length)
const mediumCount = computed(() => rules.value.filter(r => r.level === 'medium').length)
const lowCount = computed(() => rules.value.filter(r => r.level === 'low').length)

async function fetchRules() {
  loading.value = true
  try {
    const res = await getAlertRules()
    if (res.code === 200) {
      rules.value = res.data || []
    }
  } catch (e) {
    console.error('获取告警规则失败', e)
  } finally {
    loading.value = false
  }
}

async function fetchHistory() {
  try {
    const res = await getAlertHistory()
    if (res.code === 200) {
      history.value = res.data?.list || []
    }
  } catch (e) {
    console.error('获取告警历史失败', e)
  }
}

async function toggleRule(rule) {
  try {
    await updateAlertRule(rule.id, { enabled: rule.enabled })
  } catch (e) {
    console.error('更新规则失败', e)
  }
}

function editRule(rule) {
  editingRule.value = rule
  Object.assign(newRule, {
    name: rule.name,
    type: rule.type,
    level: rule.level,
    channels: rule.channels || ['email']
  })
  showRuleDialog.value = true
}

async function deleteRule(rule) {
  try {
    await deleteAlertRule(rule.id)
    fetchRules()
  } catch (e) {
    console.error('删除规则失败', e)
  }
}

async function createRule() {
  try {
    if (editingRule.value) {
      await updateAlertRule(editingRule.value.id, newRule)
    } else {
      await createAlertRule(newRule)
    }
    showRuleDialog.value = false
    editingRule.value = null
    Object.assign(newRule, { name: '', type: 'negative_threshold', level: 'medium', channels: ['email'] })
    fetchRules()
  } catch (e) {
    console.error('创建规则失败', e)
  }
}

onMounted(() => {
  fetchRules()
  fetchHistory()
})
</script>

<style scoped>
.alert-page {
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
  color: var(--color-text-secondary);
  margin: 0;
}

.create-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Alert Stats */
.alert-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-4);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding: var(--spacing-4) var(--spacing-5);
  border-radius: var(--radius-large);
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.05);
  transition: all var(--transition-normal);
}

.stat-item:hover {
  background: rgba(255, 255, 255, 0.04);
  transform: translateY(-2px);
}

.stat-item.high {
  border-color: rgba(255, 59, 48, 0.2);
  background: rgba(255, 59, 48, 0.05);
}

.stat-item.medium {
  border-color: rgba(255, 159, 10, 0.2);
  background: rgba(255, 159, 10, 0.05);
}

.stat-item.low {
  border-color: rgba(255, 159, 10, 0.2);
  background: rgba(255, 159, 10, 0.05);
}

.stat-item.total {
  border-color: rgba(0, 113, 227, 0.2);
  background: rgba(0, 113, 227, 0.05);
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-medium);
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-item.high .stat-icon { background: var(--color-danger-light); color: var(--color-danger); }
.stat-item.medium .stat-icon { background: var(--color-warning-light); color: var(--color-warning); }
.stat-item.low .stat-icon { background: var(--color-warning-light); color: var(--color-warning); }
.stat-item.total .stat-icon { background: var(--color-accent-light); color: var(--color-accent); }

.stat-icon svg { width: 22px; height: 22px; }

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-size: var(--font-size-title3);
  font-weight: var(--font-weight-bold);
  color: var(--color-text);
  font-variant-numeric: tabular-nums;
}

.stat-label {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

/* Tabs Container */
.alert-tabs-container {
  background: transparent;
}

.alert-tabs {
  background: transparent;
}

/* Tab Label */
.tab-label {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Rules Grid */
.rules-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-5);
  padding: var(--spacing-1);
}

.rule-card {
  padding: var(--spacing-5);
  position: relative;
  overflow: hidden;
  animation: slideUp 0.5s ease both;
}

.rule-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.rule-card.enabled::before {
  opacity: 1;
}

.rule-card.high::before { background: var(--color-danger); }
.rule-card.medium::before { background: var(--color-warning); }
.rule-card.low::before { background: var(--color-warning); }

.rule-glow {
  position: absolute;
  top: -30px;
  right: -30px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  opacity: 0.08;
  filter: blur(40px);
  transition: opacity var(--transition-normal);
}

.rule-card:hover .rule-glow {
  opacity: 0.15;
}

.rule-glow.high { background: var(--color-danger); }
.rule-glow.medium { background: var(--color-warning); }
.rule-glow.low { background: var(--color-warning); }

@keyframes slideUp {
  from { opacity: 0; transform: translateY(25px); }
  to { opacity: 1; transform: translateY(0); }
}

.rule-header {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-3);
  margin-bottom: var(--spacing-4);
}

.rule-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all var(--transition-normal);
}

.rule-card:hover .rule-icon {
  transform: scale(1.05);
}

.rule-icon svg { width: 22px; height: 22px; }

.rule-icon.high { background: var(--color-danger-light); color: var(--color-danger); }
.rule-icon.medium { background: var(--color-warning-light); color: var(--color-warning); }
.rule-icon.low { background: var(--color-warning-light); color: var(--color-warning); }

.rule-info {
  flex: 1;
  min-width: 0;
}

.rule-name {
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin-bottom: var(--spacing-1);
}

.rule-condition {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
}

.rule-switch {
  flex-shrink: 0;
}

.rule-footer {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  padding-top: var(--spacing-3);
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.rule-level-badge {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: var(--font-size-nano);
  font-weight: var(--font-weight-semibold);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-small);
}

.rule-level-badge .badge-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
}

.rule-level-badge.high { color: var(--color-danger); background: var(--color-danger-light); }
.rule-level-badge.high .badge-dot { background: var(--color-danger); }

.rule-level-badge.medium { color: var(--color-warning); background: var(--color-warning-light); }
.rule-level-badge.medium .badge-dot { background: var(--color-warning); }

.rule-level-badge.low { color: var(--color-warning); background: var(--color-warning-light); }
.rule-level-badge.low .badge-dot { background: var(--color-warning); }

.rule-triggered {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
  flex: 1;
}

.trigger-icon {
  width: 12px;
  height: 12px;
}

.rule-actions {
  display: flex;
  gap: var(--spacing-1);
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.rule-card:hover .rule-actions {
  opacity: 1;
}

.action-btn {
  padding: var(--spacing-1) !important;
}

/* History Table */
.history-table-container {
  padding: 0;
  overflow: hidden;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  font-size: var(--font-size-footnote);
  color: var(--color-text-secondary);
}

.rule-cell {
  font-size: var(--font-size-footnote);
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.content-cell {
  font-size: var(--font-size-footnote);
  color: var(--color-text-secondary);
}

.channel-badge {
  font-size: var(--font-size-nano);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-small);
  background: var(--color-accent-light);
  color: var(--color-accent);
}

.status-badge {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-small);
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-badge.resolved { color: var(--color-success); background: var(--color-success-light); }
.status-badge.resolved .status-dot { background: var(--color-success); }

.status-badge.pending { color: var(--color-warning); background: var(--color-warning-light); }
.status-badge.pending .status-dot { background: var(--color-warning); animation: pulse 2s ease-in-out infinite; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* Form */
.rule-form :deep(.el-form-item__label) {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.channel-group {
  display: flex;
  gap: var(--spacing-4);
}

.channel-option {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
}

/* Responsive */
@media (max-width: 1400px) {
  .rules-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .alert-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .alert-page {
    padding: var(--spacing-3);
  }

  .page-header {
    padding: var(--spacing-4);
  }

  .rules-grid {
    grid-template-columns: 1fr;
  }

  .alert-stats {
    grid-template-columns: 1fr;
  }
}
</style>
