# 智舆云前端 (ZhiyuCloud Frontend)

> 基于 Vue 3 + Vite + Element Plus 构建的舆情监测平台前端

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue 3 | 3.x | 渐进式 JavaScript 框架 |
| Vite | 5.x | 下一代前端构建工具 |
| Element Plus | 2.x | Vue 3 UI 组件库 |
| Pinia | 2.x | Vue 状态管理 |
| Vue Router | 4.x | Vue.js 官方路由 |
| ECharts | 5.x | 可视化图表库 |
| Axios | 1.x | HTTP 请求库 |

## 项目结构

```
frontend/
├── public/                 # 静态资源
├── src/
│   ├── api/              # API 接口封装
│   │   ├── auth.js       # 认证相关 API
│   │   └── system.js     # 系统管理 API (用户/角色/菜单)
│   ├── assets/           # 资源文件
│   ├── router/           # 路由配置
│   │   └── index.js      # 路由定义
│   ├── stores/           # Pinia 状态管理
│   │   └── auth.js       # 认证状态
│   ├── styles/           # 全局样式
│   │   └── global.css    # 全局 CSS 变量和 Element Plus 主题覆盖
│   ├── views/            # 页面组件
│   │   ├── Login.vue     # 登录页
│   │   ├── Layout.vue    # 主布局 (侧边栏+顶部栏)
│   │   ├── dashboard/     # 控制台页面
│   │   │   └── index.vue  # 监控大屏 (支持全屏)
│   │   ├── admin/        # 系统管理页面
│   │   │   ├── user/     # 用户管理
│   │   │   ├── role/     # 角色管理
│   │   │   └── menu/     # 菜单管理
│   │   └── sentiment/    # 舆情分析页面
│   ├── App.vue           # 根组件
│   └── main.js           # 应用入口
├── index.html             # HTML 入口
├── vite.config.js         # Vite 配置
└── package.json          # 依赖配置
```

## 核心功能

### 1. 认证系统
- JWT Token 认证
- 登录失败锁定 (5次/15分钟)
- 错误消息提示 (账户锁定、密码错误等)
- 个人信息查看与密码修改

### 2. RBAC 权限管理
- **用户管理**：增删改查、重置密码、分配角色
- **角色管理**：角色 CRUD、分配权限
- **菜单管理**：菜单树形结构、权限配置

### 3. 界面特性
- **深色/浅色主题切换**：一键切换，localStorage 持久化
- **侧边栏折叠**：可收缩的导航菜单
- **控制台全屏**：ECharts 图表自适应 resize
- **深色主题样式**：统一适配 Element Plus 所有组件

## 页面说明

### 登录页 (Login.vue)
- 渐变背景 + 动态光晕效果
- 用户名/密码输入，表单校验
- 登录错误消息显示
- 响应式设计

### 主布局 (Layout.vue)
- 左侧导航栏：Logo、菜单、用户卡片
- 顶部栏：页面标题、时钟、在线状态、主题切换
- 内容区：路由视图，过渡动画
- 全屏模式：隐藏侧边栏和顶部栏

### 控制台 (dashboard/index.vue)
- 统计卡片：采集量、正面占比、风险事件、活跃数据源
- 情感分布图表 (饼图)
- 舆情趋势图表 (折线图)
- 热点话题列表
- 最新告警列表
- 全屏按钮：页面右上角

### 系统管理

#### 用户管理 (admin/user/index.vue)
- 用户列表表格
- 新增/编辑用户对话框
- 重置密码对话框
- 分配角色对话框
- 删除用户 (保护 admin 用户)

#### 角色管理 (admin/role/index.vue)
- 角色列表表格
- 新增/编辑角色对话框
- 分配权限对话框 (树形控件)
- 删除角色保护

#### 菜单管理 (admin/menu/index.vue)
- 菜单树形表格
- 新增/编辑菜单对话框
- 上级菜单选择 (支持下拉和树形)
- 排序、图标、路由配置

## 开发命令

```bash
# 安装依赖
npm install

# 开发模式启动
npm run dev

# 生产构建
npm run build

# 预览构建结果
npm run preview
```

## 环境变量

```bash
# .env.development
VITE_API_BASE_URL=http://localhost:8080
```

## API 接口

### 认证接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 用户登录 |
| POST | `/api/auth/register` | 用户注册 |
| POST | `/api/auth/logout` | 登出 |
| GET | `/api/auth/userinfo` | 获取用户信息 |

### 系统管理接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admin/users` | 用户列表 |
| POST | `/api/admin/users` | 创建用户 |
| PUT | `/api/admin/users/{id}` | 更新用户 |
| DELETE | `/api/admin/users/{id}` | 删除用户 |
| PUT | `/api/admin/users/{id}/roles` | 分配角色 |
| GET | `/api/admin/roles` | 角色列表 |
| POST | `/api/admin/roles` | 创建角色 |
| PUT | `/api/admin/roles/{id}/permissions` | 分配权限 |
| GET | `/api/admin/menus/tree` | 菜单树 |
| POST | `/api/admin/menus` | 创建菜单 |
| PUT | `/api/admin/menus/{id}` | 更新菜单 |
| DELETE | `/api/admin/menus/{id}` | 删除菜单 |

## 主题配置

### CSS 变量

```css
/* 深色主题 (默认) */
--color-bg: #030712;
--color-surface: rgba(15, 23, 42, 0.6);
--color-primary: #14b8a6;
--color-text: #f1f5f9;
--color-sidebar-bg: rgba(10, 15, 30, 0.95);

/* 浅色主题 */
--color-bg: #f8fafc;
--color-surface: rgba(255, 255, 255, 0.9);
--color-primary: #0d9488;
--color-text: #1e293b;
```

### 主题切换
```javascript
function toggleTheme() {
  isDark.value = !isDark.value
  document.documentElement.setAttribute('data-theme', isDark.value ? 'dark' : 'light')
  localStorage.setItem('theme', isDark.value ? 'dark' : 'light')
}
```

## License

Apache 2.0
