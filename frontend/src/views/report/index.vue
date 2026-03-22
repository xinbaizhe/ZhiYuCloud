<template>
  <div class="report-page">
    <div class="page-header">
      <h2>报告管理</h2>
      <el-button type="primary" @click="generateReport">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width:16px;height:16px;margin-right:6px">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="12" y1="18" x2="12" y2="12"/><line x1="9" y1="15" x2="15" y2="15"/>
        </svg>
        生成报告
      </el-button>
    </div>

    <div class="report-grid">
      <div v-for="report in reports" :key="report.id" class="report-card">
        <div class="report-preview" :style="{ background: report.gradient }">
          <div class="report-type">{{ report.type }}</div>
        </div>
        <div class="report-info">
          <div class="report-title">{{ report.title }}</div>
          <div class="report-meta">
            <span>{{ report.date }}</span>
            <span>{{ report.size }}</span>
          </div>
          <div class="report-tags">
            <span v-for="tag in report.tags" :key="tag" class="tag">{{ tag }}</span>
          </div>
        </div>
        <div class="report-actions">
          <el-button size="small" @click="downloadReport(report)">下载</el-button>
          <el-button size="small" @click="previewReport(report)">预览</el-button>
          <el-button size="small" type="danger" plain @click="deleteReport(report)">删除</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const reports = reactive([
  { id: 1, title: '2026年3月第三周舆情周报', type: '周报', date: '2026-03-22', size: '2.4MB', tags: ['微博', '知乎', '新闻'], gradient: 'linear-gradient(135deg, #0d9488, #14b8a6)' },
  { id: 2, title: '某科技公司产品发布舆情分析报告', type: '专题', date: '2026-03-21', size: '5.1MB', tags: ['专题分析', '微博'], gradient: 'linear-gradient(135deg, #0ea5e9, #38bdf8)' },
  { id: 3, title: '房地产市场调控政策舆情日报', type: '日报', date: '2026-03-22', size: '1.8MB', tags: ['新闻', '知乎'], gradient: 'linear-gradient(135deg, #8b5cf6, #a78bfa)' },
  { id: 4, title: '2026年3月食品安全舆情月报', type: '月报', date: '2026-03-01', size: '12.3MB', tags: ['全网', '专题'], gradient: 'linear-gradient(135deg, #f97316, #fb923c)' },
  { id: 5, title: '两会期间舆情监测特别报告', type: '专题', date: '2026-03-10', size: '8.7MB', tags: ['微博', '新闻'], gradient: 'linear-gradient(135deg, #ec4899, #f472b6)' },
  { id: 6, title: '某品牌危机公关舆情分析', type: '专题', date: '2026-03-18', size: '3.5MB', tags: ['微博', '知乎', '贴吧'], gradient: 'linear-gradient(135deg, #ef4444, #f87171)' },
])

function generateReport() {}
function downloadReport(report) {}
function previewReport(report) {}
function deleteReport(report) {}
</script>

<style scoped>
.report-page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 { font-size: 20px; font-weight: 600; color: #f1f5f9; margin: 0; }

.report-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }

.report-card { background: rgba(15, 23, 42, 0.6); border: 1px solid rgba(255,255,255,0.06); border-radius: 14px; overflow: hidden; transition: all 0.3s; }
.report-card:hover { border-color: rgba(20, 184, 166, 0.2); transform: translateY(-2px); }

.report-preview { height: 120px; display: flex; align-items: center; justify-content: center; position: relative; }
.report-type { font-size: 24px; font-weight: 700; color: rgba(255,255,255,0.9); letter-spacing: 4px; }

.report-info { padding: 16px 20px; }
.report-title { font-size: 14px; font-weight: 600; color: #e2e8f0; margin-bottom: 8px; line-height: 1.4; }
.report-meta { display: flex; gap: 12px; font-size: 12px; color: #64748b; margin-bottom: 12px; }
.report-tags { display: flex; gap: 6px; flex-wrap: wrap; }
.tag { font-size: 11px; padding: 2px 8px; border-radius: 4px; background: rgba(20, 184, 166, 0.1); color: #14b8a6; }

.report-actions { padding: 12px 20px; border-top: 1px solid rgba(255,255,255,0.05); display: flex; gap: 8px; }
</style>
