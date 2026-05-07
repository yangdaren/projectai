# RAG 智能问答系统

> 基于检索增强生成（RAG）技术的文档问答平台，Java开发者转战AI的实战项目

## 功能特性

- ✅ PDF文档上传与智能解析
- ✅ 文本向量化存储（Embedding）
- ✅ 基于余弦相似度的语义检索
- ✅ 大模型智能问答（通义千问）
- ✅ JWT / API Key / OAuth2 多认证方式
- ✅ RBAC 角色权限控制
- ✅ Web 可视化管理界面

## 技术栈

| 技术 | 用途 |
|------|------|
| Spring Boot 2.7 | 后端框架 |
| Spring Security | 安全认证 |
| PDFBox | PDF解析 |
| 阿里云百炼 | Embedding + LLM |
| JWT | Token认证 |
| OAuth2 | 第三方登录 |

## 快速开始

### 环境变量
```bash
export DASHSCOPE_API_KEY=your_api_key
