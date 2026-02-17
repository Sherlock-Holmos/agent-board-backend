# 可观测性（Dev）

## 日志

- 本地运行：控制台输出（mvnw spring-boot:run）
- Docker Compose：docker-compose logs -f [service]

## 指标与链路

- 默认未启用指标与链路追踪。
- 如启用 Spring Boot Actuator 或 OpenTelemetry，请在此补充端点、采样率与保留策略。

## 诊断建议

- 检查端口绑定冲突
- 在 Eureka 控制台确认服务注册情况
- 验证网关可达性：http://localhost:8080/
