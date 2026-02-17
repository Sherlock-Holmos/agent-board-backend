# 企业级项目文档索引

## 范围与读者

- 覆盖范围：开发环境（Dev）
- 主要读者：研发、运维、SRE、测试

## 文档目录

1. 01-system-overview.md（系统概览）
2. 02-architecture.md（架构与拓扑）
3. 03-environment-setup-dev.md（开发环境准备）
4. 04-runbook-dev.md（开发运维手册）
5. 05-configuration.md（配置说明）
6. 06-security-dev.md（安全与合规要点，Dev）
7. 07-observability-dev.md（可观测性，Dev）
8. 08-deployment-docker-compose.md（Docker Compose 部署，Dev）
9. 09-api-gateway-and-apis.md（网关与 API 说明）
10. 10-data-management.md（数据管理）

## 参考来源

- DEPLOYMENT.md
- UPLOAD_GUIDE.md
- docker-compose.yml
- Dockerfile（后端多服务构建）
- todo-board/README.md
- todo-board/vite.config.ts
- todo-board/nginx.conf

## 已知空缺

- API 端点清单尚未整理，见 09-api-gateway-and-apis.md 中的整理方法。
- 生产环境加固、SLA、DR 方案未覆盖；如需要可扩展为 Dev+Prod 版本。
