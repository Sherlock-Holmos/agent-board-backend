# 系统概览（Dev）

## 业务目标

该系统是基于微服务的待办管理平台，前端为 Vue 3 应用，后端为 Spring Cloud 生态服务集群，提供任务管理、代理助手、番茄钟和四象限等功能。

## 系统边界

- 本文档覆盖开发环境（本地与 Docker Compose）。
- 不包含生产环境高可用、灾备、合规与审计方案。

## 组件清单

### 前端（todo-board）

- 技术栈：Vue 3 + TypeScript + Vite + Element Plus
- 运行方式：本地 Vite Dev Server 或 Docker Nginx

### 后端（untitled1）

- Eureka 服务注册中心：3 节点（8001/8002/8003）
- API Gateway：统一入口
- Provider 服务：3 实例（8201/8202/8203）
- Todo 服务：核心业务
- AI 服务：代理助手能力
- MySQL 数据库：数据持久化

## 端口清单（Dev）

- 前端 Dev Server：4173
- 前端容器：80
- API Gateway：8080
- Eureka：8001、8002、8003
- Provider：8201、8202、8203
- Todo：8211
- AI：8221
- MySQL：3306

## 关键调用链

1. 前端通过 /api 调用网关。
2. 网关基于注册中心进行路由。
3. Provider/Todo 服务访问 MySQL。
4. AI 服务依赖 Todo 服务提供能力。

## 入口地址（Dev）

- 前端（本地）：http://localhost:4173/
- 网关：http://localhost:8080/
- Eureka 控制台：http://localhost:8001/
