<template>
  <div class="settings-page">
    <div class="page-header">
      <h2>系统设置</h2>
    </div>

    <el-tabs v-model="activeTab" class="settings-tabs">
      <el-tab-pane label="LLM配置" name="llm">
        <div class="settings-section">
          <h3>大模型服务配置</h3>
          <div class="config-grid">
            <div class="config-item" v-for="provider in llmProviders" :key="provider.name" :class="{ active: provider.enabled }">
              <div class="config-header">
                <span class="provider-name">{{ provider.name }}</span>
                <el-switch v-model="provider.enabled"/>
              </div>
              <div class="config-body">
                <div class="config-field">
                  <label>API Key</label>
                  <el-input v-model="provider.apiKey" type="password" placeholder="输入API Key" show-password/>
                </div>
                <div class="config-field" v-if="provider.secretKey">
                  <label>Secret Key</label>
                  <el-input v-model="provider.secretKey" type="password" placeholder="输入Secret Key" show-password/>
                </div>
                <div class="config-field">
                  <label>模型</label>
                  <el-select v-model="provider.model" style="width:100%">
                    <el-option v-for="m in provider.models" :key="m" :label="m" :value="m"/>
                  </el-select>
                </div>
              </div>
              <div class="config-footer">
                <el-button size="small" type="primary" @click="saveProvider(provider)">保存</el-button>
                <el-button size="small" @click="testProvider(provider)">测试</el-button>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="数据源配置" name="datasource">
        <div class="settings-section">
          <h3>数据源管理</h3>
          <el-table :data="dataSources" stripe style="width:100%">
            <el-table-column prop="name" label="名称" width="150"/>
            <el-table-column prop="type" label="类型" width="120"/>
            <el-table-column prop="url" label="地址" min-width="200"/>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <span class="status-dot" :class="row.status">{{ row.status === 'online' ? '在线' : '离线' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button link type="primary" size="small">编辑</el-button>
                <el-button link type="danger" size="small">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" plain style="margin-top:16px">新增数据源</el-button>
        </div>
      </el-tab-pane>

      <el-tab-pane label="通知配置" name="notification">
        <div class="settings-section">
          <h3>通知渠道</h3>
          <div class="notification-channels">
            <div class="channel-item">
              <div class="channel-icon email"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/><polyline points="22,6 12,13 2,6"/></svg></div>
              <div class="channel-info">
                <div class="channel-name">邮件通知</div>
                <div class="channel-desc">SMTP邮件推送</div>
              </div>
              <el-switch v-model="emailEnabled"/>
            </div>
            <div class="channel-item">
              <div class="channel-icon dingtalk"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg></div>
              <div class="channel-info">
                <div class="channel-name">钉钉群机器人</div>
                <div class="channel-desc">Webhook推送</div>
              </div>
              <el-switch v-model="dingtalkEnabled"/>
            </div>
            <div class="channel-item">
              <div class="channel-icon wecom"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg></div>
              <div class="channel-info">
                <div class="channel-name">企业微信</div>
                <div class="channel-desc">企业微信群机器人</div>
              </div>
              <el-switch v-model="wecomEnabled"/>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const activeTab = ref('llm')
const emailEnabled = ref(true)
const dingtalkEnabled = ref(true)
const wecomEnabled = ref(false)

const llmProviders = reactive([
  { name: '文心一言', enabled: true, apiKey: '', secretKey: '', model: 'ernie-4.0-8k', models: ['ernie-4.0-8k', 'ernie-3.5-8k', 'ernie-bot'] },
  { name: '通义千问', enabled: false, apiKey: '', secretKey: '', model: 'qwen-turbo', models: ['qwen-turbo', 'qwen-plus', 'qwen-max'] },
  { name: 'GPT', enabled: false, apiKey: '', secretKey: '', model: 'gpt-4o', models: ['gpt-4o', 'gpt-4-turbo', 'gpt-3.5-turbo'] },
])

const dataSources = reactive([
  { name: '微博', type: '社交媒体', url: 'https://weibo.com', status: 'online' },
  { name: '知乎', type: '问答社区', url: 'https://zhihu.com', status: 'online' },
  { name: '新闻聚合', type: '新闻媒体', url: 'https://news.qq.com', status: 'online' },
  { name: '贴吧', type: '社区论坛', url: 'https://tieba.baidu.com', status: 'offline' },
])

function saveProvider(provider) {}
function testProvider(provider) {}
</script>

<style scoped>
.settings-page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
.page-header { margin-bottom: 24px; }
.page-header h2 { font-size: 20px; font-weight: 600; color: #f1f5f9; margin: 0; }

:deep(.settings-tabs .el-tabs__nav-wrap::after) { background: rgba(255,255,255,0.05); }
:deep(.settings-tabs .el-tabs__item) { color: #64748b; }
:deep(.settings-tabs .el-tabs__item.is-active) { color: #14b8a6; }
:deep(.settings-tabs .el-tabs__active-bar) { background: #14b8a6; }
:deep(.el-table) { background: rgba(15, 23, 42, 0.4) !important; border-radius: 12px; }
:deep(.el-table th) { background: rgba(20, 184, 166, 0.08) !important; color: #94a3b8 !important; border: none !important; }
:deep(.el-table td) { border-color: rgba(255,255,255,0.03) !important; color: #e2e8f0; }

.settings-section h3 { font-size: 15px; font-weight: 600; color: #e2e8f0; margin: 0 0 20px; }

.config-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }

.config-item { background: rgba(15, 23, 42, 0.6); border: 1px solid rgba(255,255,255,0.06); border-radius: 12px; padding: 20px; }
.config-item.active { border-color: rgba(20, 184, 166, 0.3); }

.config-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.provider-name { font-size: 15px; font-weight: 600; color: #e2e8f0; }

.config-body { display: flex; flex-direction: column; gap: 12px; margin-bottom: 16px; }
.config-field label { display: block; font-size: 12px; color: #64748b; margin-bottom: 4px; }

.config-footer { display: flex; gap: 8px; }

.notification-channels { display: flex; flex-direction: column; gap: 12px; }
.channel-item { display: flex; align-items: center; gap: 16px; background: rgba(15, 23, 42, 0.6); border: 1px solid rgba(255,255,255,0.06); border-radius: 12px; padding: 16px 20px; }
.channel-icon { width: 44px; height: 44px; border-radius: 10px; display: flex; align-items: center; justify-content: center; }
.channel-icon svg { width: 22px; height: 22px; }
.channel-icon.email { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
.channel-icon.dingtalk { background: rgba(41, 128, 185, 0.1); color: #2980b9; }
.channel-icon.wecom { background: rgba(34, 197, 94, 0.1); color: #22c55e; }

.channel-info { flex: 1; }
.channel-name { font-size: 14px; font-weight: 600; color: #e2e8f0; }
.channel-desc { font-size: 12px; color: #64748b; margin-top: 2px; }

.status-dot { font-size: 12px; padding: 3px 8px; border-radius: 4px; }
.status-dot.online { color: #22c55e; background: rgba(34, 197, 94, 0.1); }
.status-dot.offline { color: #64748b; background: rgba(100, 116, 139, 0.1); }
</style>
