<template>
  <div class="settings-page">
    <!-- Page Header -->
    <div class="page-header apple-card">
      <div class="header-content">
        <div class="header-left">
          <h2>系统设置</h2>
          <p class="header-subtitle">配置系统各项参数和功能</p>
        </div>
        <el-button type="primary" class="refresh-btn" @click="handleRefreshCache">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
            <polyline points="23 4 23 10 17 10"/>
            <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
          </svg>
          刷新缓存
        </el-button>
      </div>
    </div>

    <!-- Tabs -->
    <div class="settings-tabs-container">
      <el-tabs v-model="activeTab" class="settings-tabs">
        <el-tab-pane label="LLM配置" name="llm">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                <path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z"/>
                <path d="M12 8v8M8 12h8"/>
              </svg>
              LLM配置
            </span>
          </template>

          <div class="settings-section">
            <h3 class="section-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20">
                <path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z"/>
                <path d="M12 8v8M8 12h8"/>
              </svg>
              大模型服务配置
            </h3>
            <div class="config-grid">
              <div
                v-for="provider in llmProviders"
                :key="provider.name"
                class="config-card apple-card"
                :class="{ active: provider.enabled }"
              >
                <div class="card-glow"></div>
                <div class="config-header">
                  <div class="provider-info">
                    <div class="provider-icon" :class="provider.key">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20z"/>
                        <path d="M12 8v8M8 12h8"/>
                      </svg>
                    </div>
                    <div>
                      <span class="provider-name">{{ provider.name }}</span>
                      <span class="provider-status" :class="{ enabled: provider.enabled }">
                        {{ provider.enabled ? '已启用' : '未启用' }}
                      </span>
                    </div>
                  </div>
                  <el-switch v-model="provider.enabled" @change="saveProvider(provider)" />
                </div>
                <div class="config-body">
                  <div class="config-field">
                    <label>API Key</label>
                    <el-input
                      v-model="provider.apiKey"
                      type="password"
                      placeholder="输入API Key"
                      show-password
                      class="premium-input"
                    />
                  </div>
                  <div class="config-field" v-if="provider.secretKey">
                    <label>Secret Key</label>
                    <el-input
                      v-model="provider.secretKey"
                      type="password"
                      placeholder="输入Secret Key"
                      show-password
                      class="premium-input"
                    />
                  </div>
                  <div class="config-field">
                    <label>模型</label>
                    <el-select v-model="provider.model" style="width:100%" class="premium-select">
                      <el-option v-for="m in provider.models" :key="m" :label="m" :value="m"/>
                    </el-select>
                  </div>
                </div>
                <div class="config-footer">
                  <el-button size="small" type="primary" class="action-btn" @click="saveProvider(provider)">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
                      <path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z"/>
                      <polyline points="17 21 17 13 7 13 7 21"/>
                      <polyline points="7 3 7 8 15 8"/>
                    </svg>
                    保存
                  </el-button>
                  <el-button size="small" class="action-btn secondary" @click="testProvider(provider)">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
                      <polygon points="5 3 19 12 5 21 5 3"/>
                    </svg>
                    测试
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="数据源配置" name="datasource">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                <ellipse cx="12" cy="5" rx="9" ry="3"/>
                <path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/>
                <path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/>
              </svg>
              数据源配置
            </span>
          </template>

          <div class="settings-section">
            <h3 class="section-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20">
                <ellipse cx="12" cy="5" rx="9" ry="3"/>
                <path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/>
                <path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/>
              </svg>
              数据源管理
            </h3>
            <div class="table-container apple-card">
              <el-table :data="dataSources" stripe class="datasources-table">
                <el-table-column prop="name" label="名称" width="150">
                  <template #default="{ row }">
                    <div class="source-cell">
                      <div class="source-icon" :class="row.key">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                          <circle cx="12" cy="12" r="10"/>
                          <polyline points="12 6 12 12 16 14"/>
                        </svg>
                      </div>
                      <span class="source-name">{{ row.name }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="类型" width="150"/>
                <el-table-column prop="url" label="地址" min-width="200">
                  <template #default="{ row }">
                    <span class="url-cell">{{ row.url }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="120">
                  <template #default="{ row }">
                    <span class="status-badge" :class="row.status">
                      <span class="status-dot"></span>
                      {{ row.status === 'online' ? '在线' : '离线' }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180">
                  <template #default="{ row }">
                    <div class="action-buttons">
                      <el-button link type="primary" size="small" class="action-btn">编辑</el-button>
                      <el-button link type="danger" size="small" class="action-btn">删除</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
              <div class="table-footer">
                <el-button type="primary" plain class="add-btn">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="14" height="14">
                    <line x1="12" y1="5" x2="12" y2="19"/>
                    <line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                  新增数据源
                </el-button>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="通知配置" name="notification">
          <template #label>
            <span class="tab-label">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="16" height="16">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
              </svg>
              通知配置
            </span>
          </template>

          <div class="settings-section">
            <h3 class="section-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
              </svg>
              通知渠道
            </h3>
            <div class="notification-channels">
              <div class="channel-card apple-card">
                <div class="channel-icon email">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                    <polyline points="22,6 12,13 2,6"/>
                  </svg>
                </div>
                <div class="channel-info">
                  <div class="channel-name">邮件通知</div>
                  <div class="channel-desc">SMTP邮件推送服务</div>
                </div>
                <el-switch v-model="emailEnabled" @change="toggleChannel('email', emailEnabled)" />
              </div>
              <div class="channel-card apple-card">
                <div class="channel-icon dingtalk">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                  </svg>
                </div>
                <div class="channel-info">
                  <div class="channel-name">钉钉群机器人</div>
                  <div class="channel-desc">Webhook消息推送</div>
                </div>
                <el-switch v-model="dingtalkEnabled" @change="toggleChannel('dingtalk', dingtalkEnabled)" />
              </div>
              <div class="channel-card apple-card">
                <div class="channel-icon wecom">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                  </svg>
                </div>
                <div class="channel-info">
                  <div class="channel-name">企业微信</div>
                  <div class="channel-desc">企业微信群机器人推送</div>
                </div>
                <el-switch v-model="wecomEnabled" @change="toggleChannel('wecom', wecomEnabled)" />
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAllConfigs, updateConfig, getConfigsByPrefix, refreshCache } from '@/api/system'
import { ElMessage } from 'element-plus'

const activeTab = ref('llm')
const loading = ref(false)
const emailEnabled = ref(false)
const dingtalkEnabled = ref(false)
const wecomEnabled = ref(false)

const llmProviders = ref([])
const dataSources = ref([])

const llmConfigMap = {
  'wenxin': { name: '文心一言', models: ['ernie-4.0-8k', 'ernie-3.5-8k', 'ernie-bot'] },
  'qwen': { name: '通义千问', models: ['qwen-turbo', 'qwen-plus', 'qwen-max'] },
  'gpt': { name: 'GPT', models: ['gpt-4o', 'gpt-4-turbo', 'gpt-3.5-turbo'] }
}

async function fetchConfigs() {
  loading.value = true
  try {
    const llmRes = await getConfigsByPrefix('llm')
    if (llmRes.code === 200 && llmRes.data) {
      parseLlmConfigs(llmRes.data)
    }

    const alertRes = await getConfigsByPrefix('alert')
    if (alertRes.code === 200 && alertRes.data) {
      emailEnabled.value = alertRes.data['alert.channels.email.enabled'] === 'true'
      dingtalkEnabled.value = alertRes.data['alert.channels.dingtalk.enabled'] === 'true'
      wecomEnabled.value = alertRes.data['alert.channels.wechat.enabled'] === 'true'
    }

    const crawlerRes = await getConfigsByPrefix('crawler')
    if (crawlerRes.code === 200 && crawlerRes.data) {
      parseDataSources(crawlerRes.data)
    }
  } catch (e) {
    console.error('获取配置失败', e)
  } finally {
    loading.value = false
  }
}

function parseLlmConfigs(configs) {
  const providers = []
  for (const [key, value] of Object.entries(configs)) {
    if (key.startsWith('llm.providers.')) {
      const parts = key.split('.')
      const providerName = parts[2]
      const configKey = parts[3]

      let provider = providers.find(p => p.key === providerName)
      if (!provider) {
        provider = {
          key: providerName,
          name: llmConfigMap[providerName]?.name || providerName,
          models: llmConfigMap[providerName]?.models || [],
          enabled: false,
          apiKey: '',
          secretKey: '',
          model: ''
        }
        providers.push(provider)
      }

      if (configKey === 'enabled') {
        provider.enabled = value === 'true'
      } else if (configKey === 'api-key') {
        provider.apiKey = value || ''
      } else if (configKey === 'secret-key') {
        provider.secretKey = value || ''
      } else if (configKey === 'model') {
        provider.model = value || ''
      }
    }
  }
  llmProviders.value = providers
}

function parseDataSources(configs) {
  const sources = []
  if (configs['crawler.sources.weibo']) sources.push({ name: '微博', type: '社交媒体', url: 'https://weibo.com', status: 'online', key: 'weibo' })
  if (configs['crawler.sources.zhihu']) sources.push({ name: '知乎', type: '问答社区', url: 'https://zhihu.com', status: 'online', key: 'zhihu' })
  if (configs['crawler.sources.news']) sources.push({ name: '新闻', type: '新闻媒体', url: 'https://news.qq.com', status: 'online', key: 'news' })
  if (configs['crawler.sources.tieba']) sources.push({ name: '贴吧', type: '社区论坛', url: 'https://tieba.baidu.com', status: 'offline', key: 'tieba' })
  if (sources.length === 0) {
    sources.push(
      { name: '微博', type: '社交媒体', url: 'https://weibo.com', status: 'online', key: 'weibo' },
      { name: '知乎', type: '问答社区', url: 'https://zhihu.com', status: 'online', key: 'zhihu' },
      { name: '新闻聚合', type: '新闻媒体', url: 'https://news.qq.com', status: 'online', key: 'news' }
    )
  }
  dataSources.value = sources
}

async function saveProvider(provider) {
  try {
    await updateConfig(`llm.providers.${provider.key}.api-key`, provider.apiKey)
    if (provider.secretKey) {
      await updateConfig(`llm.providers.${provider.key}.secret-key`, provider.secretKey)
    }
    await updateConfig(`llm.providers.${provider.key}.model`, provider.model)
    await updateConfig(`llm.providers.${provider.key}.enabled`, provider.enabled ? 'true' : 'false')
    ElMessage.success('配置保存成功')
  } catch (e) {
    console.error('保存失败', e)
    ElMessage.error('保存失败')
  }
}

async function testProvider(provider) {
  ElMessage.info('API 测试功能开发中')
}

async function toggleChannel(channel, enabled) {
  try {
    const configKey = `alert.channels.${channel}.enabled`
    await updateConfig(configKey, enabled ? 'true' : 'false')
    ElMessage.success('配置更新成功')
  } catch (e) {
    console.error('更新失败', e)
    ElMessage.error('更新失败')
  }
}

async function handleRefreshCache() {
  try {
    await refreshCache()
    ElMessage.success('缓存刷新成功')
  } catch (e) {
    console.error('刷新失败', e)
    ElMessage.error('刷新失败')
  }
}

onMounted(() => {
  fetchConfigs()
})
</script>

<style scoped>
.settings-page {
  padding: var(--spacing-5);
  animation: fadeIn 0.6s ease;
  min-height: calc(100vh - 64px);
}

/* Apple Card */
.apple-card {
  background: var(--color-card-bg);
  border-radius: var(--radius-large);
  border: 1px solid var(--color-border);
  box-shadow: var(--shadow-card);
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

/* Tabs Container */
.settings-tabs-container {
  background: transparent;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

/* Settings Section */
.settings-section {
  padding: 4px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  font-size: var(--font-size-callout);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
  margin: 0 0 var(--spacing-5) 0;
  padding-bottom: var(--spacing-3);
  border-bottom: 1px solid var(--color-border-subtle);
}

.section-title svg {
  color: var(--color-accent);
}

/* Config Grid */
.config-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-5);
}

.config-card {
  padding: var(--spacing-5);
  position: relative;
  overflow: hidden;
}

.config-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--color-accent);
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.config-card.active::before {
  opacity: 1;
}

.card-glow {
  position: absolute;
  top: -30px;
  right: -30px;
  width: 100px;
  height: 100px;
  border-radius: var(--radius-full);
  background: var(--color-accent);
  opacity: 0.05;
  filter: blur(40px);
  transition: opacity var(--transition-normal);
}

.config-card:hover .card-glow {
  opacity: 0.1;
}

.config-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-5);
}

.provider-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.provider-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-info-light);
  color: var(--color-info);
}

.provider-icon.wenxin { background: var(--color-success-light); color: var(--color-success); }
.provider-icon.qwen { background: var(--color-info-light); color: var(--color-info); }
.provider-icon.gpt { background: var(--color-success-light); color: var(--color-success); }

.provider-icon svg {
  width: 22px;
  height: 22px;
}

.provider-name {
  display: block;
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
}

.provider-status {
  display: block;
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.provider-status.enabled {
  color: var(--color-success);
}

.config-body {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-4);
  margin-bottom: var(--spacing-5);
}

.config-field label {
  display: block;
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-2);
}

.config-footer {
  display: flex;
  gap: var(--spacing-3);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  transition: all var(--transition-fast);
}

.action-btn:hover {
  transform: translateY(-1px);
}

.action-btn.secondary {
  background: var(--color-surface);
  border-color: var(--color-border);
  color: var(--color-text-secondary);
}

.action-btn.secondary:hover {
  background: var(--color-surface-hover);
}

/* Table Container */
.table-container {
  padding: 0;
  overflow: hidden;
}

.table-footer {
  padding: var(--spacing-4) var(--spacing-5);
  border-top: 1px solid var(--color-border-subtle);
}

.add-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
}

.source-cell {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.source-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-medium);
  display: flex;
  align-items: center;
  justify-content: center;
}

.source-icon svg {
  width: 18px;
  height: 18px;
}

.source-icon.weibo { background: var(--color-danger-light); color: var(--color-danger); }
.source-icon.zhihu { background: var(--color-info-light); color: var(--color-info); }
.source-icon.news { background: var(--color-success-light); color: var(--color-success); }
.source-icon.tieba { background: var(--color-warning-light); color: var(--color-warning); }

.source-name {
  font-weight: var(--font-weight-medium);
  color: var(--color-text);
}

.url-cell {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
  font-family: var(--font-mono);
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-2);
  padding: var(--spacing-1) var(--spacing-3);
  border-radius: var(--radius-small);
  font-size: var(--font-size-micro);
  font-weight: var(--font-weight-medium);
}

.status-badge .status-dot {
  width: 6px;
  height: 6px;
  border-radius: var(--radius-full);
}

.status-badge.online {
  color: var(--color-success);
  background: var(--color-success-light);
}

.status-badge.online .status-dot {
  background: var(--color-success);
}

.status-badge.offline {
  color: var(--color-text-tertiary);
  background: var(--color-surface);
}

.status-badge.offline .status-dot {
  background: var(--color-text-tertiary);
}

/* Notification Channels */
.notification-channels {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-3);
}

.channel-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-4);
  padding: var(--spacing-4) var(--spacing-5);
  transition: all var(--transition-normal);
}

.channel-card:hover {
  transform: translateX(4px);
}

.channel-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-large);
  display: flex;
  align-items: center;
  justify-content: center;
}

.channel-icon svg {
  width: 24px;
  height: 24px;
}

.channel-icon.email { background: var(--color-danger-light); color: var(--color-danger); }
.channel-icon.dingtalk { background: var(--color-info-light); color: var(--color-info); }
.channel-icon.wecom { background: var(--color-success-light); color: var(--color-success); }

.channel-info {
  flex: 1;
}

.channel-name {
  font-size: var(--font-size-subhead);
  font-weight: var(--font-weight-semibold);
  color: var(--color-text);
}

.channel-desc {
  font-size: var(--font-size-micro);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

/* Responsive */
@media (max-width: 1400px) {
  .config-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .config-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .settings-page {
    padding: var(--spacing-3);
  }

  .page-header {
    padding: var(--spacing-4);
  }

  .notification-channels {
    gap: var(--spacing-2);
  }

  .channel-card {
    padding: var(--spacing-3) var(--spacing-4);
  }
}
</style>
