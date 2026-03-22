<template>
  <div class="crawler-page">
    <div class="page-header">
      <div>
        <h2>数据采集</h2>
        <p class="page-desc">管理爬虫任务，监控采集状态</p>
      </div>
      <el-button type="primary" @click="showAddDialog = true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width:16px;height:16px;margin-right:6px">
          <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        新建任务
      </el-button>
    </div>

    <div class="crawler-grid">
      <div v-for="spider in spiders" :key="spider.name" class="spider-card" :class="{ running: spider.status === 'running' }">
        <div class="spider-header">
          <div class="spider-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="12" cy="12" r="3"/><path d="M12 1v4M12 19v4M4.22 4.22l2.83 2.83M16.95 16.95l2.83 2.83M1 12h4M19 12h4M4.22 19.78l2.83-2.83M16.95 7.05l2.83-2.83"/>
            </svg>
          </div>
          <div class="spider-info">
            <div class="spider-name">{{ spider.name }}</div>
            <div class="spider-source">{{ spider.source }}</div>
          </div>
          <div class="spider-status" :class="spider.status">
            {{ spider.status === 'running' ? '采集中' : '停止' }}
          </div>
        </div>

        <div class="spider-stats">
          <div class="stat">
            <span class="stat-num">{{ spider.todayCount.toLocaleString() }}</span>
            <span class="stat-name">今日采集</span>
          </div>
          <div class="stat">
            <span class="stat-num">{{ spider.totalCount.toLocaleString() }}</span>
            <span class="stat-name">总采集量</span>
          </div>
          <div class="stat">
            <span class="stat-num">{{ spider.successRate }}%</span>
            <span class="stat-name">成功率</span>
          </div>
        </div>

        <div class="spider-progress" v-if="spider.status === 'running'">
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: spider.progress + '%' }"></div>
          </div>
          <span class="progress-text">{{ spider.progress }}%</span>
        </div>

        <div class="spider-actions">
          <el-button :type="spider.status === 'running' ? 'danger' : 'primary'" size="small" @click="toggleSpider(spider)">
            {{ spider.status === 'running' ? '停止' : '启动' }}
          </el-button>
          <el-button size="small" @click="viewStats(spider)">详情</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="showAddDialog" title="新建采集任务" width="500px">
      <el-form :model="newSpider" label-position="top">
        <el-form-item label="任务名称">
          <el-input v-model="newSpider.name" placeholder="输入任务名称"/>
        </el-form-item>
        <el-form-item label="数据源">
          <el-select v-model="newSpider.source" placeholder="选择数据源" style="width:100%">
            <el-option label="微博" value="weibo"/>
            <el-option label="知乎" value="zhihu"/>
            <el-option label="新闻网站" value="news"/>
            <el-option label="贴吧" value="tieba"/>
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="newSpider.keywords" placeholder="输入关键词，多个用逗号分隔"/>
        </el-form-item>
        <el-form-item label="采集频率">
          <el-select v-model="newSpider.frequency" style="width:100%">
            <el-option label="每5分钟" value="5m"/>
            <el-option label="每30分钟" value="30m"/>
            <el-option label="每小时" value="1h"/>
            <el-option label="每天" value="1d"/>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="createTask">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const showAddDialog = ref(false)
const newSpider = reactive({ name: '', source: '', keywords: '', frequency: '1h' })

const spiders = reactive([
  { name: '微博舆情采集', source: '微博', status: 'running', todayCount: 3847, totalCount: 128947, successRate: 98.2, progress: 67 },
  { name: '知乎热点追踪', source: '知乎', status: 'stopped', todayCount: 1256, totalCount: 45632, successRate: 95.8, progress: 0 },
  { name: '新闻媒体聚合', source: '新闻', status: 'running', todayCount: 2341, totalCount: 89341, successRate: 99.1, progress: 45 },
  { name: '贴吧社区监测', source: '贴吧', status: 'stopped', todayCount: 892, totalCount: 32156, successRate: 92.4, progress: 0 },
  { name: 'Twitter/X 监测', source: 'Twitter', status: 'running', todayCount: 5623, totalCount: 234891, successRate: 97.5, progress: 82 },
  { name: '微信公众号', source: '公众号', status: 'stopped', todayCount: 445, totalCount: 15678, successRate: 94.3, progress: 0 }
])

function toggleSpider(spider) {
  spider.status = spider.status === 'running' ? 'stopped' : 'running'
  if (spider.status === 'running') spider.progress = 0
}

function viewStats(spider) {}
function createTask() {
  spiders.push({ name: newSpider.name, source: newSpider.source, status: 'stopped', todayCount: 0, totalCount: 0, successRate: 0, progress: 0 })
  showAddDialog.value = false
}
</script>

<style scoped>
.crawler-page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-header h2 { font-size: 20px; font-weight: 600; color: #f1f5f9; margin: 0; }
.page-desc { font-size: 13px; color: #64748b; margin: 4px 0 0; }

.crawler-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.spider-card {
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 14px;
  padding: 20px;
  transition: all 0.3s ease;
}
.spider-card:hover { border-color: rgba(20, 184, 166, 0.2); }
.spider-card.running { border-color: rgba(20, 184, 166, 0.3); box-shadow: 0 0 30px rgba(20, 184, 166, 0.08); }

.spider-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.spider-icon { width: 40px; height: 40px; background: rgba(20, 184, 166, 0.1); border-radius: 10px; display: flex; align-items: center; justify-content: center; color: #14b8a6; }
.spider-icon svg { width: 20px; height: 20px; }
.spider-info { flex: 1; }
.spider-name { font-size: 14px; font-weight: 600; color: #e2e8f0; }
.spider-source { font-size: 12px; color: #64748b; margin-top: 2px; }

.spider-status { font-size: 12px; padding: 4px 10px; border-radius: 6px; }
.spider-status.running { color: #22c55e; background: rgba(34, 197, 94, 0.1); }
.spider-status.stopped { color: #64748b; background: rgba(100, 116, 139, 0.1); }

.spider-stats { display: flex; gap: 16px; margin-bottom: 16px; }
.stat { flex: 1; text-align: center; }
.stat-num { display: block; font-size: 18px; font-weight: 700; color: #f1f5f9; }
.stat-name { font-size: 11px; color: #64748b; }

.spider-progress { display: flex; align-items: center; gap: 8px; margin-bottom: 16px; }
.progress-bar { flex: 1; height: 4px; background: rgba(255, 255, 255, 0.05); border-radius: 2px; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #0d9488, #14b8a6); border-radius: 2px; transition: width 0.5s ease; }
.progress-text { font-size: 11px; color: #14b8a6; font-weight: 600; }

.spider-actions { display: flex; gap: 8px; }
</style>
