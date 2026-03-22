# 贡献指南

感谢您对智舆云项目的关注！我们欢迎各种形式的贡献，包括但不限于：

- 提交 Bug 报告
- 提交功能建议
- 完善文档
- 提交代码修复
- 增加新功能

## 开发环境设置

### 前置要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- Python 3.10+
- Docker 20.10+

### 本地开发

```bash
# 克隆项目
git clone https://github.com/your-org/ZhiyuCloud.git
cd ZhiyuCloud

# 后端开发
cd zhiyu-admin
mvn clean install
mvn spring-boot:run

# 前端开发
cd frontend
npm install
npm run dev
```

## Git工作流

### 分支命名

- `master` - 主分支，稳定版本
- `develop` - 开发分支
- `feature/<feature-name>` - 功能分支
- `fix/<bug-name>` - 修复分支
- `docs/<doc-name>` - 文档分支

### 提交规范

使用以下提交信息格式:

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type类型:**

- `feat`: 新功能
- `fix`: Bug修复
- `docs`: 文档变更
- `style`: 代码格式（不影响功能）
- `refactor`: 重构
- `perf`: 性能优化
- `test`: 测试相关
- `chore`: 构建/工具变更

**示例:**

```
feat(llm): 添加文心一言Provider支持

- 实现WenxinProvider类
- 添加情感分析接口
- 支持自定义温度参数

Closes #123
```

## 代码规范

### Java规范

遵循 [Alibaba Java开发手册](https://github.com/alibaba/p3c):

- 缩进使用4个空格
- 命名驼峰式
- 类名使用UpperCamelCase
- 方法名、变量名使用lowerCamelCase
- 常量使用UPPER_SNAKE_CASE
- 禁用简写（除常见缩写）

### Python规范

遵循 [PEP 8](https://www.python.org/dev/peps/pep-0008/):

- 缩进使用4个空格
- 行最大长度79字符
- 导入按标准库、第三方库、本地库的顺序分组
- 使用docstring文档字符串

### Vue规范

- 使用 Vue 3 Composition API
- 组件名使用 PascalCase
- Props 驼峰式定义，模板中使用 kebab-case
- 使用 ESLint + Prettier

## 测试要求

### 后端测试

```bash
# 运行单元测试
mvn test

# 生成测试覆盖率报告
mvn test jacoco:report
```

### 前端测试

```bash
# 运行单元测试
npm run test

# E2E测试
npm run test:e2e
```

## Pull Request流程

1. Fork 本仓库并从 `develop` 分支创建新分支
2. 进行开发并确保测试通过
3. 提交代码并遵循提交规范
4. 推送分支到您的Fork仓库
5. 创建 Pull Request 到 `develop` 分支
6. 等待代码审查
7. 根据审查意见进行修改
8. 合并后删除分支

## 报告Bug

提交Bug报告时请包含：

- 问题简述
- 复现步骤
- 预期行为
- 实际行为
- 环境信息（OS、Java版本、Python版本等）
- 日志或截图

## 问题与反馈

- 使用 [GitHub Issues](https://github.com/your-org/ZhiyuCloud/issues) 提交问题
- 功能请求请使用 `enhancement` 标签
- Bug报告请使用 `bug` 标签

## 许可证

通过贡献代码，您同意将您的代码按照 [Apache 2.0](LICENSE) 许可证开源。
