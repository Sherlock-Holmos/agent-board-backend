# 配置说明（Dev）

## 后端环境变量（docker-compose.yml）

MySQL：

- MYSQL_ROOT_PASSWORD: rootpassword
- MYSQL_DATABASE: mybatis_demo
- MYSQL_USER: Holmes
- MYSQL_PASSWORD: 000000

Provider 服务：

- SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/mybatis_demo?useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai
- SPRING_DATASOURCE_USERNAME=Holmes
- SPRING_DATASOURCE_PASSWORD=000000

Todo 服务：

- SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/mybatis_demo?useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai
- SPRING_DATASOURCE_USERNAME=Holmes
- SPRING_DATASOURCE_PASSWORD=000000

AI 服务：

- TODO_SERVICE_BASE_URL=http://todo-service:8211

## 前端 API 路由

- Dev：Vite 代理 /api -> http://localhost:8080（见 todo-board/vite.config.ts）
- Docker：Nginx 代理 /api -> http://api-gateway:8080/（见 todo-board/nginx.conf）

## 端口

详见 01-system-overview.md 端口清单。
