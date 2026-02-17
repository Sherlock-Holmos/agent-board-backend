# 安全与合规要点（Dev）

## 密钥与配置

- 禁止在代码中硬编码密钥与账号。
- 超出本地开发环境时，建议使用 .env 或平台密钥管理服务。
- docker-compose.yml 中的账号密码仅限 Dev 使用。

## 网络暴露

- 仅暴露必要端口到宿主机。
- 如需本机私有访问，移除或收窄端口映射。

## 依赖更新

- 基础镜像需定期更新：
	- maven:3.9-eclipse-temurin-21
	- eclipse-temurin:21-jre-alpine
	- node:20-alpine
	- nginx:alpine

## 日志与敏感信息

- Dev 日志中禁止输出密钥与敏感数据。
- 日志对外共享前需脱敏。
