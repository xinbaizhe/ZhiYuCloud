<template>
  <div class="alert-page">
    <div class="page-header">
      <h2>告警管理</h2>
      <el-button type="primary" @click="showRuleDialog = true">新建规则</el-button>
    </div>

    <el-tabs v-model="activeTab" class="alert-tabs">
      <el-tab-pane label="告警规则" name="rules">
        <div class="rules-grid">
          <div v-for="rule in rules" :key="rule.id" class="rule-card" :class="{ enabled: rule.enabled }">
            <div class="rule-header">
              <div class="rule-icon" :class="rule.level">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                  <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
                </svg>
              </div>
              <div class="rule-info">
                <div class="rule-name">{{ rule.name }}</div>
                <div class="rule-condition">{{ rule.condition }}</div>
              </div>
              <el-switch v-model="rule.enabled" @change="toggleRule(rule)"/>
            </div>
            <div class="rule-footer">
              <span class="rule-level" :class="rule.level">{{ rule.levelText }}</span>
              <span class="rule-triggered">已触发 {{ rule.triggerCount }} 次</span>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="告警历史" name="history">
        <el-table :data="history" stripe>
          <el-table-column prop="time" label="时间" width="180"/>
          <el-table-column prop="rule" label="触发规则" width="200"/>
          <el-table-column prop="content" label="告警内容"/>
          <el-table-column prop="channel" label="通知渠道" width="120"/>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <span class="status-badge" :class="row.status">{{ row.statusText }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showRuleDialog" title="新建告警规则" width="500px">
      <el-form :model="newRule" label-position="top">
        <el-form-item label="规则名称"><el-input v-model="newRule.name" placeholder="输入规则名称"/></el-form-item>
        <el-form-item label="触发条件">
          <el-select v-model="newRule.type" style="width:100%">
            <el-option label="负面情感超阈值" value="negative_threshold"/>
            <el-option label="风险关键词命中" value="keyword"/>
            <el-option label="数据量异常" value="data_anomaly"/>
            <el-option label="采集失败" value="crawl_error"/>
          </el-select>
        </el-form-item>
        <el-form-item label="告警级别">
          <el-select v-model="newRule.level" style="width:100%">
            <el-option label="高" value="high"/>
            <el-option label="中" value="medium"/>
            <el-option label="低" value="low"/>
          </el-select>
        </el-form-item>
        <el-form-item label="通知渠道">
          <el-checkbox-group v-model="newRule.channels">
            <el-checkbox label="email">邮件</el-checkbox>
            <el-checkbox label="dingtalk">钉钉</el-checkbox>
            <el-checkbox label="wecom">企业微信</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRuleDialog = false">取消</el-button>
        <el-button type="primary" @click="createRule">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const activeTab = ref('rules')
const showRuleDialog = ref(false)
const newRule = reactive({ name: '', type: 'negative_threshold', level: 'medium', channels: ['email'] })

const rules = reactive([
  { id: 1, name: '负面情感激增预警', condition: '负面情感占比 > 30%', level: 'high', levelText: '高', enabled: true, triggerCount: 28 },
  { id: 2, name: '风险关键词监控', condition: '命中敏感关键词', level: 'high', levelText: '高', enabled: true, triggerCount: 56 },
  { id: 3, name: '数据采集异常告警', condition: '连续失败超过10次', level: 'medium', levelText: '中', enabled: true, triggerCount: 12 },
  { id: 4, name: '热点话题预警', condition: '热度值 > 90', level: 'medium', levelText: '中', enabled: false, triggerCount: 89 },
  { id: 5, name: '正面情感分享', condition: '正面情感占比 > 70%', level: 'low', levelText: '低', enabled: true, triggerCount: 34 },
])

const history = reactive([
  { time: '2026-03-22 14:32:15', rule: '负面情感激增预警', content: '检测到微博平台负面情感激增至35.2%', channel: '钉钉', status: 'resolved', statusText: '已处理' },
  { time: '2026-03-22 13:18:42', rule: '风险关键词监控', content: '命中关键词"食品安全"，来源：知乎', channel: '邮件', status: 'pending', statusText: '待处理' },
  { time: '2026-03-22 11:05:33', rule: '数据采集异常告警', content: '微博爬虫连续失败12次', channel: '企业微信', status: 'resolved', statusText: '已处理' },
])

function toggleRule(rule) {}
function createRule() { showRuleDialog.value = false }
</script>

<style scoped>
.alert-page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { font-size: 20px; font-weight: 600; color: #f1f5f9; margin: 0; }

:deep(.alert-tabs .el-tabs__nav-wrap::after) { background: rgba(255,255,255,0.05); }
:deep(.alert-tabs .el-tabs__item) { color: #64748b; }
:deep(.alert-tabs .el-tabs__item.is-active) { color: #14b8a6; }
:deep(.alert-tabs .el-tabs__active-bar) { background: #14b8a6; }

.rules-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }

.rule-card { background: rgba(15, 23, 42, 0.6); border: 1px solid rgba(255,255,255,0.06); border-radius: 12px; padding: 20px; transition: all 0.3s; }
.rule-card.enabled { border-color: rgba(20, 184, 166, 0.2); }

.rule-header { display: flex; align-items: flex-start; gap: 12px; margin-bottom: 16px; }
.rule-icon { width: 40px; height: 40px; border-radius: 10px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.rule-icon svg { width: 20px; height: 20px; }
.rule-icon.high { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
.rule-icon.medium { background: rgba(249, 115, 22, 0.1); color: #f97316; }
.rule-icon.low { background: rgba(234, 179, 8, 0.1); color: #eab308; }

.rule-info { flex: 1; }
.rule-name { font-size: 14px; font-weight: 600; color: #e2e8f0; }
.rule-condition { font-size: 12px; color: #64748b; margin-top: 4px; }

.rule-footer { display: flex; justify-content: space-between; align-items: center; }
.rule-level { font-size: 11px; padding: 3px 8px; border-radius: 4px; }
.rule-level.high { color: #ef4444; background: rgba(239, 68, 68, 0.1); }
.rule-level.medium { color: #f97316; background: rgba(249, 115, 22, 0.1); }
.rule-level.low { color: #eab308; background: rgba(234, 179, 8, 0.1); }
.rule-triggered { font-size: 12px; color: #64748b; }

:deep(.el-table) { background: rgba(15, 23, 42, 0.4) !important; border-radius: 12px; }
:deep(.el-table th) { background: rgba(20, 184, 166, 0.08) !important; color: #94a3b8 !important; border: none !important; }
:deep(.el-table td) { border-color: rgba(255,255,255,0.03) !important; color: #e2e8f0; }

.status-badge { font-size: 12px; padding: 3px 10px; border-radius: 4px; }
.status-badge.resolved { color: #22c55e; background: rgba(34, 197, 94, 0.1); }
.status-badge.pending { color: #f97316; background: rgba(249, 115, 22, 0.1); }
</style>
