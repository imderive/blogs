# 🌸 Anime Blog — 二次元风格个人博客系统

一个基于 **Spring Boot 3** + **Vue 3** 的全栈个人博客系统，采用二次元 / 动漫风格设计，支持文章发布、分类标签管理、评论互动、数据统计等功能。

## ✨ 功能特性

### 前台展示
- 🏠 **文章列表** — 支持分页浏览，置顶文章优先展示
- 📄 **文章详情** — Markdown 渲染 + 代码高亮，支持封面图展示
- 🗂️ **分类 & 标签** — 按分类/标签筛选文章
- 💬 **评论系统** — 支持嵌套回复，游客可填写昵称、邮箱、网址
- 📊 **归档页面** — 按时间线查看文章
- 🌙 **暗黑模式** — 一键切换深色/浅色主题

### 后台管理
- 📈 **仪表盘** — 文章数、分类数、评论数、总阅读量统计 + 近7天访问趋势图（ECharts）
- ✍️ **文章管理** — 新建 / 编辑 / 删除文章，支持 Markdown 编辑器
- 🏷️ **分类 & 标签管理** — 增删改查，标签支持自定义颜色
- 🖼️ **图片上传** — 接入阿里云 OSS，支持封面图上传

### 安全 & 认证
- 🔐 **JWT 鉴权** — 后台接口 Token 认证，过期自动失效
- 🔑 **BCrypt 加密** — 管理员密码加密存储
- 🛡️ **接口拦截** — 全局异常处理 + 统一响应格式

## 🛠️ 技术栈

| 层级 | 技术 |
|------|------|
| **后端框架** | Spring Boot 3.5 / Java 21 |
| **ORM** | MyBatis + PageHelper 分页 |
| **数据库** | MySQL 8.0 |
| **缓存** | Redis（Lettuce 连接池） |
| **认证** | JJWT 0.12 + Spring Security Crypto |
| **API 文档** | Knife4j 4.5（OpenAPI 3.0） |
| **存储** | 阿里云 OSS |
| **前端框架** | Vue 3.5（Composition API） |
| **构建工具** | Vite 6 |
| **UI 组件库** | Element Plus 2.9 |
| **状态管理** | Pinia 3 + 持久化插件 |
| **图表** | ECharts 5 / vue-echarts |
| **Markdown** | marked + highlight.js |
| **样式** | SCSS |
| **HTTP 客户端** | Axios |

## 📁 项目结构

```
Blogs/
├── backend/                          # 后端（Spring Boot）
│   └── src/main/java/com/blog/
│       ├── common/                   # 公共类（Result、JwtUtil、异常处理）
│       ├── config/                   # 配置（Redis、Knife4j、OSS、WebMvc）
│       ├── controller/               # 控制器层
│       ├── dto/                      # 数据传输对象
│       ├── entity/                   # 实体类
│       ├── interceptor/              # JWT 拦截器
│       ├── mapper/                   # MyBatis Mapper 接口
│       └── service/                  # 业务逻辑层
│       └── resources/
│           ├── application.yml       # 应用配置
│           └── mapper/               # MyBatis XML 映射
│
└── frontend/                         # 前端（Vue 3）
    └── src/
        ├── api/                      # API 接口封装
        ├── components/               # 公共组件
        ├── router/                   # 路由配置
        ├── stores/                   # Pinia 状态管理
        └── views/                    # 页面视图
            └── admin/                # 后台管理页面
```

## 🚀 快速开始

### 环境要求

- **JDK** 21+
- **Maven** 3.8+
- **Node.js** 18+
- **MySQL** 8.0+
- **Redis** 7.0+

### 1. 数据库初始化

创建数据库并导入建表语句：

```sql
CREATE DATABASE blog DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> 请根据项目实体类自行创建对应的数据表，或联系项目作者获取 SQL 脚本。

### 2. 配置后端

编辑 `backend/src/main/resources/application.yml`，修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog?... # 数据库连接
    username: your-username
    password: your-password
  data:
    redis:
      host: localhost
      port: 6379
      password: your-redis-password     # 若无密码则留空

jwt:
  secret: your-256-bit-secret-key...    # 修改为你的密钥（至少256位）

aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your-access-key
    access-key-secret: your-secret
    bucket-name: your-bucket
    domain: https://your-bucket.oss-cn-hangzhou.aliyuncs.com
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动后访问：
- 接口服务：http://localhost:8080
- API 文档：http://localhost:8080/doc.html

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端启动后访问：http://localhost:3000

### 5. 构建部署

**后端打包：**

```bash
cd backend
mvn clean package -DskipTests
java -jar target/anime-blog-1.0.0.jar
```

**前端打包：**

```bash
cd frontend
npm run build
# 将 dist/ 目录部署到 Nginx 或其他静态服务器
```

## 📡 API 接口概览

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 文章 | `GET` | `/api/articles` | 获取文章列表（分页） |
| 文章 | `GET` | `/api/articles/{id}` | 获取文章详情 |
| 文章 | `POST` | `/api/admin/articles` | 发布/编辑文章 |
| 文章 | `DELETE` | `/api/admin/articles/{id}` | 删除文章 |
| 分类 | `GET` | `/api/categories` | 获取分类列表 |
| 分类 | `POST` | `/api/admin/categories` | 新增/编辑分类 |
| 分类 | `DELETE` | `/api/admin/categories/{id}` | 删除分类 |
| 标签 | `GET` | `/api/tags` | 获取标签列表 |
| 评论 | `GET` | `/api/articles/{id}/comments` | 获取文章评论 |
| 评论 | `POST` | `/api/comments` | 发表评论 |
| 评论 | `DELETE` | `/api/admin/comments/{id}` | 删除评论 |
| 管理 | `POST` | `/api/admin/login` | 管理员登录 |
| 管理 | `GET` | `/api/admin/dashboard` | 仪表盘数据 |
| 上传 | `POST` | `/api/admin/upload` | 图片上传至 OSS |

> 完整 API 文档请启动项目后访问 Knife4j：`http://localhost:8080/doc.html`

## 🎨 界面预览

- **前台** — 首页文章列表、文章详情（Markdown 渲染）、归档页面
- **后台** — 仪表盘数据看板、文章编辑器、分类标签管理
- **主题** — 支持浅色 / 深色模式切换，二次元风格配色

## 📄 License

MIT License — 个人学习 & 二次开发随意使用。

---

> 💡 提示：请勿将含真实密钥的 `application.yml` 提交至公开仓库，建议使用环境变量或配置中心管理敏感信息。
