# 开发运维手册（Dev）
## 启动（本地，非 Docker）
前端：
```bash
cd D:/Download/todo-board
npm run dev
```
后端（逐个服务）：
```bash
cd D:/Project/untitled1/<service>
./mvnw spring-boot:run
```
## 启动（Docker Compose）
```bash
cd D:/Project/untitled1
docker-compose up -d --build
```
## 停止（Docker Compose）
```bash
docker-compose stop
```
## 查看日志（Docker Compose）
```bash
docker-compose logs -f
```
## 健康检查（Dev）
- 前端：http://localhost:4173/
- 网关：http://localhost:8080/
- Eureka：http://localhost:8001/
## 常见问题处理
- 端口权限拒绝：更换为非排除端口（例如 4173）。
- 服务发现失败：确保 Eureka 三节点已启动。
- 数据库连接失败：确认 MySQL 健康状态并检查连接参数。
