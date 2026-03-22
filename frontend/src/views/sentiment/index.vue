<template>
  <div class="sentiment-page">
    <div class="page-header">
      <h2>舆情分析</h2>
      <div class="header-actions">
        <el-select v-model="filter.source" placeholder="数据源" style="width:120px">
          <el-option label="全部" value=""/>
          <el-option label="微博" value="weibo"/>
          <el-option label="知乎" value="zhihu"/>
          <el-option label="新闻" value="news"/>
        </el-select>
        <el-select v-model="filter.sentiment" placeholder="情感" style="width:100px">
          <el-option label="全部" value=""/>
          <el-option label="正面" value="positive"/>
          <el-option label="中性" value="neutral"/>
          <el-option label="负面" value="negative"/>
        </el-select>
        <el-input v-model="filter.keyword" placeholder="搜索关键词" style="width:200px" prefix-icon="Search"/>
      </div>
    </div>

    <el-table :data="tableData" stripe style="width:100%" :row-class-name="tableRowClassName">
      <el-table-column prop="title" label="标题" min-width="300"/>
      <el-table-column prop="source" label="来源" width="100"/>
      <el-table-column prop="sentiment" label="情感" width="90">
        <template #default="{ row }">
          <span class="sentiment-tag" :class="row.sentiment">
            {{ row.sentiment === 'positive' ? '正面' : row.sentiment === 'negative' ? '负面' : '中性' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="情感分" width="90" sortable/>
      <el-table-column prop="heat" label="热度" width="90" sortable/>
      <el-table-column prop="publishTime" label="发布时间" width="160"/>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small">详情</el-button>
          <el-button link type="danger" size="small">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(12847)
const filter = reactive({ source: '', sentiment: '', keyword: '' })

const tableData = reactive([
  { title: '某科技公司新一代AI产品引发行业热议，技术创新获广泛认可', source: '微博', sentiment: 'positive', score: 0.85, heat: 96.5, publishTime: '2026-03-22 14:30' },
  { title: '某地区房价调控政策出台，专家解读对市场影响', source: '知乎', sentiment: 'neutral', score: 0.52, heat: 78.3, publishTime: '2026-03-22 13:45' },
  { title: '某企业食品安全问题曝光，监管部门介入调查', source: '新闻', sentiment: 'negative', score: 0.18, heat: 92.1, publishTime: '2026-03-22 12:20' },
  { title: '某城市公共交通规划发布，利好沿线居民出行', source: '新闻', sentiment: 'positive', score: 0.78, heat: 65.4, publishTime: '2026-03-22 11:00' },
  { title: '某互联网公司财报不及预期，股价出现波动', source: '微博', sentiment: 'negative', score: 0.25, heat: 83.7, publishTime: '2026-03-22 10:15' },
])

function tableRowClassName({ row }) {
  if (row.sentiment === 'negative' && row.score < 0.3) return 'danger-row'
  return ''
}
</script>

<style scoped>
.sentiment-page {
  padding: 20px;
  animation: fadeIn 0.5s ease;
}
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
}
.page-header h2 { font-size: 16px; font-weight: 600; color: #f1f5f9; margin: 0; }
.header-actions { display: flex; gap: 12px; }

/* Table dark theme */
:deep(.el-table) {
  background: rgba(15, 23, 42, 0.4) !important;
  border-radius: 12px;
  overflow: hidden;
}
:deep(.el-table__inner-wrapper) { background: transparent !important; }
:deep(.el-table__header-wrapper) { background: rgba(20, 184, 166, 0.08) !important; }
:deep(.el-table th.el-table__cell) {
  background: rgba(20, 184, 166, 0.08) !important;
  color: #94a3b8 !important;
  font-weight: 600 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.03) !important;
}
:deep(.el-table td.el-table__cell) {
  background: transparent !important;
  color: #e2e8f0 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.03) !important;
}
:deep(.el-table__body tr) { background: transparent !important; }
:deep(.el-table__body tr:hover > td.el-table__cell) { background: rgba(20, 184, 166, 0.05) !important; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) { background: rgba(15, 23, 42, 0.3) !important; }
:deep(.danger-row td) { background: rgba(239, 68, 68, 0.05) !important; }

/* Select dark theme */
:deep(.el-select__wrapper) {
  background: rgba(30, 41, 59, 0.6) !important;
  border: 1px solid rgba(51, 65, 85, 0.5) !important;
  box-shadow: none !important;
  color: #f1f5f9 !important;
}
:deep(.el-select__wrapper:hover) { border-color: rgba(20, 184, 166, 0.3) !important; }
:deep(.el-select-dropdown) {
  background: rgba(15, 23, 42, 0.95) !important;
  border: 1px solid rgba(20, 184, 166, 0.15) !important;
}
:deep(.el-select-dropdown__item) { color: #e2e8f0 !important; }
:deep(.el-select-dropdown__item:hover) { background: rgba(20, 184, 166, 0.1) !important; }

/* Input dark theme */
:deep(.el-input__wrapper) {
  background: rgba(30, 41, 59, 0.6) !important;
  border: 1px solid rgba(51, 65, 85, 0.5) !important;
  box-shadow: none !important;
}
:deep(.el-input__inner) { color: #f1f5f9 !important; }
:deep(.el-input__wrapper:hover) { border-color: rgba(20, 184, 166, 0.3) !important; }
:deep(.el-input__wrapper.is-focus) {
  border-color: #14b8a6 !important;
  box-shadow: 0 0 0 3px rgba(20, 184, 166, 0.1) !important;
}

.sentiment-tag { font-size: 12px; padding: 3px 10px; border-radius: 4px; }
.sentiment-tag.positive { color: #22c55e; background: rgba(34, 197, 94, 0.1); }
.sentiment-tag.neutral { color: #94a3b8; background: rgba(148, 163, 184, 0.1); }
.sentiment-tag.negative { color: #ef4444; background: rgba(239, 68, 68, 0.1); }

.pagination { display: flex; justify-content: flex-end; margin-top: 20px; }
</style>
