# 架构说明（Dev）

## 逻辑架构图

```mermaid
flowchart LR
  UI[Frontend (todo-board)] -->|/api| GW[API Gateway]
  GW -->|service discovery| EU1[Eureka 8001]
  GW --> EU2[Eureka 8002]
  GW --> EU3[Eureka 8003]
  GW --> P1[Provider 8201]
  GW --> P2[Provider 8202]
  GW --> P3[Provider 8203]
  GW --> TD[Todo Service 8211]
  GW --> AI[AI Service 8221]
  P1 --> DB[(MySQL)]
  P2 --> DB
  P3 --> DB
  TD --> DB
  AI --> TD
```

## 职责划分

- Eureka：服务注册与发现
- API Gateway：统一入口与路由
- Provider 服务：业务服务（多实例）
- Todo 服务：任务核心数据与逻辑
- AI 服务：代理能力，依赖 Todo 服务
- MySQL：持久化存储

## 构建与部署拓扑（Dev）

- 后端为多模块 Maven 工程，每个服务一个模块。
- Dockerfile 通过 SERVICE_DIR 参数构建单服务镜像。
- docker-compose.yml 编排所有服务及前端容器。

## 前端对接

- 本地 Dev：Vite 代理 /api -> http://localhost:8080
- Docker：Nginx 代理 /api -> http://api-gateway:8080/
