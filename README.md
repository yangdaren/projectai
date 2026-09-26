# RAG 智能问答系统

> 基于检索增强生成（RAG）技术的文档问答平台，Java 开发者转战 AI 的实战项目

## 功能特性

- ✅ PDF 文档上传与智能解析
- ✅ 文本向量化存储（Embedding）
- ✅ 基于余弦相似度的语义检索
- ✅ 大模型智能问答（通义千问 qwen3.8-max）
- ✅ JWT / HTTP Basic / API Key / OAuth2 多认证方式
- ✅ RBAC 角色权限控制（ADMIN / USER / READER）
- ✅ H2 数据库持久化（文档元信息 + 用户管理）
- ✅ 向量数据磁盘持久化（重启自动恢复）
- ✅ Web 可视化管理界面
- ✅ H2 数据库控制台（默认关闭，需显式开启）

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.14 | 后端框架 |
| Spring Security | 5.x | 安全认证 |
| Spring Data JPA | - | 数据持久化 |
| H2 Database | - | 嵌入式数据库（开发环境） |
| PDFBox | 3.0.2 | PDF 解析 |
| DashScope SDK | 2.22.14 | 阿里云百炼（Embedding + LLM） |
| JWT (JJWT) | 0.11.5 | Token 认证 |
| Gson | - | JSON 处理 |
| Java | 1.8 | 运行环境 |

## 项目结构

```
src/main/java/com/ydr/rag/
├── config/              # 配置层
│   ├── RAGConfig            RAG 参数配置
│   ├── SecurityConfig       Spring Security 安全配置
│   ├── DataInitializer      启动时初始化默认用户
│   └── ApiKeyAuthenticationFilter  API Key 认证过滤器
├── controller/          # API 层
│   ├── RAGController        问答、文档管理接口
│   ├── AuthController       登录、登出、Token 验证
│   └── WebController        前端页面路由
├── entity/              # 数据库实体
│   ├── DocumentInfoEntity   文档元信息
│   └── UserEntity           用户信息
├── model/               # 数据传输对象
│   ├── AskRequest / AskResponse  问答请求响应
│   └── DocumentInfo             文档信息
├── repository/          # 数据访问层
│   ├── DocumentInfoRepository   文档仓库
│   └── UserRepository           用户仓库
├── security/            # 安全组件
│   ├── JwtUtils                 JWT 生成/验证
│   └── JwtAuthenticationFilter  JWT 请求过滤器
├── service/             # 业务层
│   ├── RAGService               核心问答流程
│   ├── DocumentService          文档上传/管理
│   ├── EmbeddingService         文本向量化
│   ├── PDFChunker               PDF 解析与分块
│   └── VectorStore              向量存储与检索
└── RAGApplication.java          启动类

src/main/resources/
├── static/webapp/         # 前端页面
│   ├── index.html             登录页
│   └── dashboard.html         管理控制台
└── application.yml            应用配置
```

## 快速开始

### 1. 环境变量

启动前需要设置以下环境变量：

```bash
# 阿里云百炼 API Key（必填）
export DASHSCOPE_API_KEY=sk-xxxxxxxxxxxxxxxx

# JWT 密钥（建议设置；未设置时每次启动生成随机密钥，重启后已签发的 Token 失效）
export JWT_SECRET=your-secure-jwt-secret-at-least-32-chars
```

在 IDEA 中设置：Run → Edit Configurations → Environment variables

### 2. 启动应用

```bash
mvn spring-boot:run
```

或直接运行 `RAGApplication` 的 `main` 方法。

### 3. 访问系统

| 地址 | 说明 |
|------|------|
| http://localhost:8080/ | 自动跳转到登录页 |
| http://localhost:8080/h2-console | H2 数据库控制台（需 `H2_CONSOLE_ENABLED=true` 开启） |
| http://localhost:8080/api/rag/health | 健康检查（无需认证） |

### 4. 默认用户

| 用户名 | 密码 | 角色 | 权限 |
|--------|------|------|------|
| admin | admin123 | ADMIN | 文档上传/删除、问答 |
| user | user123 | USER | 问答 |
| reader | reader123 | READER | 问答（只读） |

首次启动时 `DataInitializer` 会自动创建默认用户。

此外还支持 API Key 认证，Key 在 `application.yml` 的 `rag.api-keys` 中配置，默认提供三个开发用 Key：

| API Key | 调用方 | 角色 |
|---------|--------|------|
| `rag-api-key-2024-secure` | user1 | USER |
| `rag-admin-key-2024-secure` | admin | ADMIN |
| `rag-reader-key-2024-secure` | reader | READER |

请求时通过 `X-API-Key: <key>` 或 `Authorization: Bearer <key>` 传递；生产环境请替换为强随机 Key，或设置 `rag.api-keys.enabled: false` 关闭该认证方式。

### 5. H2 数据库连接

| 配置项 | 值 |
|--------|-----|
| JDBC URL | `jdbc:h2:file:./rag_data/ragdb` |
| 用户名 | `sa` |
| 密码 | （空） |

## API 接口

### 认证接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/api/auth/login` | 用户登录 | 否 |
| POST | `/api/auth/logout` | 用户登出 | 是 |
| GET | `/api/auth/verify` | 验证 Token | 是 |

### RAG 接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/api/rag/ask` | 智能问答 | USER+ |
| POST | `/api/rag/documents` | 上传 PDF 文档 | ADMIN |
| GET | `/api/rag/documents` | 获取文档列表 | USER+ |
| DELETE | `/api/rag/documents/{id}` | 删除文档 | ADMIN |
| GET | `/api/rag/health` | 健康检查 | 否 |
| GET | `/api/rag/me` | 获取当前用户信息 | 是 |
| GET | `/api/rag/admin/stats` | 系统统计 | ADMIN |

### 问答请求示例

```bash
# 登录获取 Token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 使用 Token 提问
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"question":"你的问题","documentId":"文档ID","topK":3}'
```

## 核心流程

### 文档上传
```
PDF 上传 → PDFChunker 提取文本 → 按配置字符数分块（句子边界）
         → EmbeddingService 批量向量化（每批 10 条）
         → VectorStore 内存存储 + JSON 持久化
         → DocumentInfoRepository 数据库持久化元信息
```

### 智能问答
```
用户提问 → EmbeddingService 问题向量化
         → VectorStore 余弦相似度检索 TopK 段落
         → 构建 Prompt（参考资料 + 问题）
         → MultiModalConversation 调用 qwen3.8-max 生成回答
         → 返回答案 + 检索段落（含相似度分数）
```

## 配置说明

`application.yml` 主要配置项：

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `rag.api-key` | `${DASHSCOPE_API_KEY}` | 百炼 API Key |
| `rag.embedding-model` | `qwen3.7-text-embedding` | Embedding 模型 |
| `rag.llm-model` | `qwen3.8-max` | 大语言模型 |
| `rag.chunk-size` | `500` | 文本分块大小（字符） |
| `rag.top-k` | `3` | 检索段落数 |
| `rag.temperature` | `0.1` | LLM 温度参数 |
| `rag.storage-path` | `./rag_data` | 向量数据存储路径 |
| `rag.security.jwt-secret` | 空 | JWT 密钥（≥32 字符），建议通过环境变量 `JWT_SECRET` 配置 |
| `rag.api-keys.enabled` | `true` | 是否启用 API Key 认证 |
| `rag.api-keys.keys` | 3 个开发 Key | API Key 列表（key / name / roles） |
| `spring.h2.console.enabled` | `false` | 是否开启 H2 控制台（可用环境变量 `H2_CONSOLE_ENABLED` 打开）

## 注意事项

1. **模型接口差异**：`qwen3.8-max` 等多模态模型需使用 `MultiModalConversation` 接口，纯文本模型（`qwen-turbo`、`qwen-plus`）使用 `Generation` 接口
2. **JWT 密钥**：生产环境务必通过环境变量 `JWT_SECRET` 设置（≥32 字符）；未配置时启动会生成随机密钥，服务重启后已签发的 Token 全部失效
3. **H2 数据库**：仅适用于开发环境，生产环境建议切换为 MySQL/PostgreSQL
4. **文件上传限制**：默认 50MB，可在 `application.yml` 中调整
5. **H2 控制台与默认口令**：H2 控制台默认关闭，本地调试可用 `H2_CONSOLE_ENABLED=true` 打开，生产环境不要开启；首次启动会写入 admin/user/reader 三个弱口令账号，上线前请修改
