# 智舆云 - 前端设计规范

> 舆情监测分析系统 · Sentiment Monitoring & Analysis Platform

---

## 一、设计理念

### 1.1 产品定位
智舆云是一款面向企业和政府机构的**智能舆情监测分析平台**，帮助用户实时掌握网络舆情动态，及时发现风险并做出响应。

### 1.2 核心关键词
- **智能洞察** - AI 驱动的情感分析与风险预警
- **实时掌控** - 数据大屏，全局态势感知
- **专业信赖** - 稳重可信赖的视觉语言

### 1.3 设计风格定位：**Neo-Intelligence Dashboard**

融合**数据可视化**与**智能科技感**，打造既有大数据大屏的震撼力，又具备精致细节的专业舆情平台。

---

## 二、设计语言

### 2.1 美学方向

**主题：深邃智能 (Deep Intelligence)**

灵感来源：深海探测器的声纳界面 + 高端数据监控中心 + 新拟态(Neumorphism)的柔和感

- 以深色调为主，营造专业沉稳的数据氛围
- 以青色(Teal)作为主品牌色，传递智能、信任、科技感
- 紫色作为辅助色，用于重点高亮和告警
- 红色和橙色用于危险/警告状态
- 通过光晕、渐变、玻璃拟态营造"深海声纳"的梦幻科技感

### 2.2 色彩系统

#### 主色板 (Primary Palette)

| 色彩名称 | 色值 | 用途 |
|---------|------|------|
| Primary Deep | `#0D9488` | 主按钮、主要强调 |
| Primary Light | `#14B8A6` | 悬停状态、辅助强调 |
| Primary Glow | `#0F766E` | 按下状态、深色主题背景 |
| Accent Violet | `#8B5CF6` | 特殊高亮、图表辅助 |
| Accent Purple | `#A855F7` | 次要强调 |

#### 语义色彩 (Semantic Colors)

| 色彩名称 | 色值 | 用途 |
|---------|------|------|
| Success | `#22C55E` | 正面情感、成功状态 |
| Warning | `#F97316` | 中风险、警告状态 |
| Danger | `#EF4444` | 高风险、危险状态 |
| Info | `#0EA5E9` | 信息提示、数据源 |

#### 中性色板 (Neutral Palette)

| 色彩名称 | 色值 | 用途 |
|---------|------|------|
| Surface Dark | `#030712` | 深色背景基底 |
| Surface Medium | `#0F172A` | 卡片背景 |
| Surface Light | `#1E293B` | 输入框、悬浮层 |
| Border | `rgba(255,255,255,0.06)` | 边框分隔线 |
| Text Primary | `#F1F5F9` | 主要文字 |
| Text Secondary | `#94A3B8` | 次要文字 |
| Text Muted | `#64748B` | 辅助文字 |

#### 语义渐变 (Gradient Presets)

```css
/* 主渐变 - 用于卡片、按钮高亮 */
--gradient-primary: linear-gradient(135deg, #14b8a6 0%, #0d9488 50%, #0f766e 100%);

/* 辅助渐变 - 用于装饰、数据高亮 */
--gradient-secondary: linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #a855f7 100%);

/* 成功渐变 */
--gradient-success: linear-gradient(135deg, #22c55e 0%, #16a34a 50%, #15803d 100%);

/* 危险渐变 */
--gradient-danger: linear-gradient(135deg, #ef4444 0%, #dc2626 50%, #b91c1c 100%);

/* 背景渐变 - 全局背景 */
--gradient-bg: linear-gradient(135deg, #030712 0%, #0f172a 50%, #1e293b 100%);

/* 玻璃拟态背景 */
--gradient-glass: linear-gradient(145deg, rgba(30, 41, 59, 0.9) 0%, rgba(15, 23, 42, 0.7) 100%);
```

### 2.3 字体系统

#### 字体家族

```css
/* 标题字体 - 使用衬线体增加文化感 */
--font-display: 'Noto Serif SC', 'Source Han Serif SC', 'SimSun', serif;

/* 正文字体 - 使用无衬线体保证可读性 */
--font-body: 'Inter', 'PingFang SC', 'Microsoft YaHei', sans-serif;

/* 数字/代码字体 - 用于数据展示 */
--font-mono: 'JetBrains Mono', 'SF Mono', 'Consolas', monospace;
```

#### 字体层级

| 层级 | 字号 | 字重 | 行高 | 用途 |
|-----|------|------|------|------|
| Display | 32px | 700 | 1.2 | 页面大标题 |
| H1 | 24px | 700 | 1.3 | 页面标题 |
| H2 | 20px | 600 | 1.4 | 卡片标题 |
| H3 | 16px | 600 | 1.5 | 区块标题 |
| Body | 14px | 400 | 1.6 | 正文内容 |
| Small | 12px | 400 | 1.5 | 辅助说明 |
| Micro | 10px | 500 | 1.4 | 标签、徽章 |

### 2.4 空间系统

#### 间距单位

```css
--space-1: 4px;   /* 微间距 */
--space-2: 8px;    /* 小间距 */
--space-3: 12px;   /* 组件内间距 */
--space-4: 16px;   /* 标准间距 */
--space-5: 20px;   /* 卡片内间距 */
--space-6: 24px;   /* 区块间距 */
--space-8: 32px;   /* 大区块间距 */
--space-10: 40px;  /* 页面级间距 */
--space-12: 48px;  /* 超大间距 */
```

#### 圆角系统

```css
--radius-sm: 6px;    /* 小按钮、输入框 */
--radius-md: 10px;   /* 卡片、对话框 */
--radius-lg: 16px;   /* 大卡片、容器 */
--radius-xl: 20px;   /* 特殊卡片 */
--radius-full: 9999px; /* 圆形、徽章 */
```

#### 阴影系统

```css
--shadow-sm: 0 2px 8px rgba(0, 0, 0, 0.3), 0 1px 3px rgba(0, 0, 0, 0.2);
--shadow-md: 0 4px 16px rgba(0, 0, 0, 0.4), 0 2px 8px rgba(0, 0, 0, 0.3);
--shadow-lg: 0 8px 32px rgba(0, 0, 0, 0.5), 0 4px 16px rgba(0, 0, 0, 0.4);

/* 辉光效果 - 品牌色光晕 */
--shadow-glow: 0 0 20px rgba(20, 184, 166, 0.3), 0 0 40px rgba(20, 184, 166, 0.1);
--shadow-glow-lg: 0 0 30px rgba(20, 184, 166, 0.4), 0 0 60px rgba(20, 184, 166, 0.2);
```

### 2.5 动效系统

#### 设计原则

1. **流畅自然** - 所有过渡使用 cubic-bezier(0.4, 0, 0.2, 1) 缓动曲线
2. **克制优雅** - 避免过度动画，只在关键交互点添加动效
3. **有目的性** - 每个动画都应传递信息（如加载状态、成功反馈）

#### 核心动画

```css
/* 标准过渡 */
--transition-fast: 150ms cubic-bezier(0.4, 0, 0.2, 1);
--transition-base: 300ms cubic-bezier(0.4, 0, 0.2, 1);
--transition-slow: 500ms cubic-bezier(0.4, 0, 0.2, 1);

/* 入场动画 - 淡入上浮 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 浮动动画 - 背景装饰 */
@keyframes float {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  25% { transform: translate(30px, -30px) rotate(5deg); }
  50% { transform: translate(-20px, 20px) rotate(-5deg); }
  75% { transform: translate(-30px, -20px) rotate(3deg); }
}

/* 脉冲辉光 - 告警指示 */
@keyframes pulseGlow {
  0%, 100% {
    box-shadow: 0 0 5px currentColor, 0 0 10px currentColor;
    opacity: 1;
  }
  50% {
    box-shadow: 0 0 15px currentColor, 0 0 30px currentColor;
    opacity: 0.8;
  }
}

/* 呼吸效果 - 加载状态 */
@keyframes breathe {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.85; transform: scale(0.98); }
}
```

#### 页面过渡

```css
/* 页面进入 - 淡入 + 上浮 */
.page-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
.page-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

/* 页面离开 - 淡出 + 下浮 */
.page-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
```

---

## 三、布局系统

### 3.1 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                    全局背景 (Animated)                    │
│  ┌──────────┐  ┌──────────────────────────────────┐  │
│  │          │  │          Top Bar (Glass)          │  │
│  │          │  │  标题    时间 | 状态 | 主题切换     │  │
│  │ Sidebar  │  ├──────────────────────────────────┤  │
│  │ (Glass)  │  │                                  │  │
│  │          │  │                                  │  │
│  │ Logo     │  │         Content Area              │  │
│  │ Nav      │  │         (路由页面)                │  │
│  │ User     │  │                                  │  │
│  │          │  │                                  │  │
│  └──────────┘  └──────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### 3.2 响应式断点

| 断点 | 宽度 | 布局变化 |
|-----|------|---------|
| Desktop XL | ≥1400px | 完整布局，4列统计卡片 |
| Desktop | 1200-1399px | 完整布局，2列统计卡片 |
| Tablet | 768-1199px | 侧边栏收起为图标模式 |
| Mobile | <768px | 侧边栏隐藏，汉堡菜单 |

---

## 四、页面设计规范

### 4.1 登录页 (Login)

**设计目标：** 简洁大气、专业可信赖的登录体验

**布局：**
- 居中卡片式设计
- 左侧：品牌展示区（Logo + 系统名称 +  tagline）
- 右侧：登录表单区

**视觉元素：**
- 背景：动态渐变网格 + 光晕效果
- 卡片：玻璃拟态，带微妙边框光泽
- 输入框：深色背景 + 聚焦时品牌色边框辉光
- 按钮：品牌渐变 + 悬停上浮 + 点击波纹

**交互细节：**
- 输入框聚焦时边框发出柔和的品牌色光晕
- 登录按钮悬停时轻微上浮 + 阴影加深
- 登录中按钮显示加载动画
- 错误时输入框边框变红 + 抖动动画

### 4.2 控制台 / 数据大屏 (Dashboard)

**设计目标：** 直观展示全局舆情态势，一眼看透数据

**布局结构：**
```
┌─────────────────────────────────────────────────────────┐
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐      │
│  │ 统计数据 │ │ 统计数据 │ │ 统计数据 │ │ 统计数据 │      │
│  │  卡片1   │ │  卡片2   │ │  卡片3   │ │  卡片4   │      │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘      │
│                                                         │
│  ┌─────────────────────┐ ┌───────────────────────────┐ │
│  │                     │ │                           │ │
│  │    情感分布图表      │ │      舆情趋势图表         │ │
│  │    (环形图)          │ │      (面积图)            │ │
│  │                     │ │                           │ │
│  └─────────────────────┘ └───────────────────────────┘ │
│                                                         │
│  ┌─────────────────────┐ ┌───────────────────────────┐ │
│  │                     │ │                           │ │
│  │    热门话题列表       │ │      最新告警列表         │ │
│  │                     │ │                           │ │
│  └─────────────────────┘ └───────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

**统计数据卡片 (Stat Card)：**
- 尺寸：灵活宽度，固定高度 120px
- 内容：图标 + 数值 + 标签 + 趋势指示
- 装饰：卡片顶部渐变线条 + 角落光晕
- 动画：页面加载时依次淡入上浮

**图表规范：**
- 情感分布：环形图，中心显示总计
- 舆情趋势：面积图，正面/负面双线
- 配色遵循语义色彩

### 4.3 舆情分析页 (Sentiment)

**设计目标：** 专业的舆情列表与详情查看

**布局：**
```
┌─────────────────────────────────────────────────────────┐
│  页面标题                              [筛选] [搜索]    │
├─────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────┐│
│  │ 统计概览卡片 (情感分布 | 来源分布 | 风险分布)       ││
│  └─────────────────────────────────────────────────────┘│
│                                                         │
│  ┌─────────────────────────────────────────────────────┐│
│  │ 舆情列表表格                                        ││
│  │ ─────────────────────────────────────────────────── ││
│  │ 标题 | 来源 | 情感 | 风险 | 时间 | 操作             ││
│  │ ─────────────────────────────────────────────────── ││
│  │ ...                                                 ││
│  └─────────────────────────────────────────────────────┘│
│                                                         │
│  ┌─────────────────────────────────────────────────────┐│
│  │ 分页导航                                            ││
│  └─────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────┘
```

**列表项设计：**
- 卡片式列表，非标准表格行
- 左侧：情感指示条（绿/灰/红）
- 标题加粗显示，超长省略
- 右侧：快捷操作按钮（查看详情、标记、分享）

### 4.4 告警管理页 (Alert)

**设计目标：** 突出风险告警，紧急程度一目了然

**视觉层次：**
- 高风险(High)：红色强调，带脉冲动画
- 中风险(Medium)：橙色中调
- 低风险(Low)：黄色低调
- 提示(Info)：灰色弱化

**告警卡片设计：**
- 左侧：状态指示灯（脉冲动画表示活跃）
- 中间：告警内容 + 来源 + 时间
- 右侧：处理状态 + 操作按钮

### 4.5 数据采集页 (Crawler)

**设计目标：** 展示爬虫状态与数据采集进度

**核心元素：**
- 实时状态指示（运行中/已停止/异常）
- 数据采集统计（今日/本周/总计）
- 成功率图表
- 来源分布

### 4.6 系统管理页 (Admin)

**通用规范：**
- 左侧为树形/列表导航
- 右侧为详情/编辑区域
- 使用 Element Plus 表格组件
- 表单统一使用卡片式设计

---

## 五、组件设计规范

### 5.1 按钮 (Button)

**尺寸变体：**

| 尺寸 | 内边距 | 字号 | 圆角 | 用途 |
|-----|--------|------|------|------|
| Large | 14px 28px | 15px | 12px | 主要CTA |
| Medium | 10px 20px | 14px | 10px | 默认 |
| Small | 6px 14px | 12px | 8px | 次要操作 |

**类型变体：**

```css
/* 主要按钮 - 品牌渐变背景 */
.btn-primary {
  background: var(--gradient-primary);
  color: white;
  box-shadow: 0 4px 15px rgba(20, 184, 166, 0.3);
}
.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(20, 184, 166, 0.4);
}

/* 次要按钮 - 紫色渐变 */
.btn-secondary {
  background: var(--gradient-secondary);
  color: white;
}

/* 轮廓按钮 - 透明背景 + 边框 */
.btn-outline {
  background: transparent;
  border: 2px solid var(--color-primary);
  color: var(--color-primary);
}

/* 幽灵按钮 - 微弱背景 */
.btn-ghost {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
}
```

### 5.2 输入框 (Input)

```css
.input-premium {
  padding: 14px 18px;
  font-size: 14px;
  color: var(--color-text);
  background: rgba(30, 41, 59, 0.6);
  border: 1px solid rgba(51, 65, 85, 0.5);
  border-radius: 12px;
  transition: all var(--transition-base);
}

.input-premium:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 4px rgba(20, 184, 166, 0.1), var(--shadow-glow);
  background: rgba(30, 41, 59, 0.8);
  outline: none;
}
```

### 5.3 卡片 (Card)

```css
.card-premium {
  background: var(--gradient-glass);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  box-shadow: var(--shadow-md);
  transition: all var(--transition-slow);
  overflow: hidden;
  position: relative;
}

/* 悬停效果 */
.card-premium:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg), var(--shadow-glow);
  border-color: rgba(20, 184, 166, 0.3);
}

/* 顶部装饰线 */
.card-premium::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-primary);
  opacity: 0;
  transition: opacity var(--transition-base);
}

.card-premium:hover::before {
  opacity: 1;
}

/* 扫光效果 */
.card-premium::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.08), transparent);
  transition: left 0.6s ease;
}

.card-premium:hover::after {
  left: 100%;
}
```

### 5.4 徽章 (Badge)

```css
.badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  font-size: 12px;
  font-weight: 600;
  border-radius: 20px;
  gap: 6px;
}

.badge-success {
  background: rgba(34, 197, 94, 0.15);
  color: #22c55e;
  border: 1px solid rgba(34, 197, 94, 0.2);
}

.badge-danger {
  background: rgba(239, 68, 68, 0.15);
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.badge-warning {
  background: rgba(249, 115, 22, 0.15);
  color: #f97316;
  border: 1px solid rgba(249, 115, 22, 0.2);
}
```

### 5.5 表格 (Table)

基于 Element Plus 深度定制：

```css
.el-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(20, 184, 166, 0.08);
  --el-table-row-hover-bg-color: rgba(20, 184, 166, 0.05);
  --el-table-border-color: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
  overflow: hidden;
}

.el-table th.el-table__cell {
  font-weight: 600;
  padding: 16px;
}

.el-table td.el-table__cell {
  border-bottom: 1px solid rgba(255, 255, 255, 0.03);
  padding: 14px;
}
```

### 5.6 对话框 (Dialog)

```css
.el-dialog {
  background: rgba(15, 23, 42, 0.95) !important;
  border: 1px solid rgba(20, 184, 166, 0.15);
  border-radius: 20px;
  backdrop-filter: blur(20px);
  box-shadow: var(--shadow-lg), 0 0 60px rgba(20, 184, 166, 0.1);
}

/* 顶部装饰线 */
.el-dialog::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-primary);
}
```

---

## 六、图表设计规范

### 6.1 配色方案

| 图表用途 | 色彩 | 说明 |
|---------|------|------|
| 正面/成功 | `#22C55E` | 正面情感、成功状态 |
| 中性 | `#64748B` | 中性情感、无风险 |
| 负面/危险 | `#EF4444` | 负面情感、高风险 |
| 主色 | `#14B8A6` | 品牌强调、主数据 |
| 辅助 | `#8B5CF6` | 辅助数据、对比 |

### 6.2 环形图

- 中心透明，显示总数或百分比
- 扇区间距：4px
- 悬停时扇区外扩 12px
- 标签默认隐藏，悬停显示

### 6.3 折线/面积图

- 线条宽度：3px
- 圆点大小：8px
- 面积渐变：从线条颜色 30% 透明度渐变到 2%
- 网格线：极淡的分隔线

---

## 七、动画规范

### 7.1 页面加载动画

```css
/* 依次淡入上浮 - 卡片错开 100ms */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card {
  animation: fadeInUp 0.6s ease both;
}
.card:nth-child(1) { animation-delay: 0s; }
.card:nth-child(2) { animation-delay: 0.1s; }
.card:nth-child(3) { animation-delay: 0.2s; }
.card:nth-child(4) { animation-delay: 0.3s; }
```

### 7.2 交互反馈动画

```css
/* 按钮悬停 */
.btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(20, 184, 166, 0.4);
}

/* 卡片悬停上浮 */
.card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg), var(--shadow-glow);
}

/* 表格行悬停 */
.table-row:hover {
  background: rgba(20, 184, 166, 0.05);
  transform: translateX(4px);
}
```

### 7.3 状态动画

```css
/* 加载状态 - 脉冲 */
.loading {
  animation: breathe 2s ease-in-out infinite;
}

/* 告警状态 - 闪烁 */
.alert-active {
  animation: pulseGlow 2s ease-in-out infinite;
}

/* 成功反馈 - 弹出 */
.success-pop {
  animation: successPop 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
```

---

## 八、Accessibility 无障碍规范

### 8.1 色彩对比

| 文本类型 | 最小对比度 | 深色主题 |
|---------|-----------|---------|
| 主要文字 | 4.5:1 | #F1F5F9 on #0F172A |
| 次要文字 | 3:1 | #94A3B8 on #0F172A |
| 大文字(≥18px) | 3:1 | #F1F5F9 on #0F172A |

### 8.2 焦点指示

```css
:focus-visible {
  outline: 2px solid var(--color-primary);
  outline-offset: 2px;
}
```

---

## 九、文件结构

```
frontend/src/
├── assets/
│   ├── images/          # 图片资源
│   └── icons/           # SVG 图标
├── components/
│   ├── common/         # 通用组件
│   │   ├── EmptyState.vue
│   │   ├── SparklineChart.vue
│   │   ├── SkeletonLoader.vue
│   │   └── Toast.vue
│   └── charts/         # 图表组件
├── composables/         # 组合式函数
├── directives/         # 自定义指令
├── router/             # 路由配置
├── stores/             # Pinia 状态管理
├── styles/
│   ├── variables.css   # CSS 变量
│   ├── animations.css   # 动画定义
│   ├── light-theme.css  # 浅色主题
│   └── components/      # 组件样式
├── utils/              # 工具函数
└── views/              # 页面组件
    ├── dashboard/
    ├── sentiment/
    ├── crawler/
    ├── alert/
    ├── report/
    ├── settings/
    └── admin/
        ├── user/
        ├── role/
        ├── menu/
        └── log/
```

---

## 十、实施优先级

### Phase 1 - 基础提升
1. ✅ 统一字体配置
2. ✅ 完善 CSS 变量系统
3. ✅ 优化全局动画

### Phase 2 - 组件重构
1. 重新设计 StatCard 组件
2. 优化表格组件样式
3. 统一按钮组件

### Phase 3 - 页面优化
1. Dashboard 数据可视化增强
2. 登录页重新设计
3. 响应式布局优化

### Phase 4 - 体验增强
1. 骨架屏加载状态
2. 微交互优化
3. 主题切换动画
