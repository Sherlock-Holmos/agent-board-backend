# Docker Compose 部署（Dev）

## 构建与启动

```bash
cd D:/Project/untitled1
docker-compose up -d --build
```

## 验证

- 前端：http://localhost/
- 网关：http://localhost:8080/
- Eureka：http://localhost:8001/

## 停止与清理

```bash
docker-compose stop
docker-compose down
```

## 仅重建单服务

```bash
docker-compose build api-gateway
docker-compose up -d api-gateway
```

## 数据持久化

- MySQL 数据存储在 docker volume：mysql-data
