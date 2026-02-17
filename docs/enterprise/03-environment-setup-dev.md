# 开发环境准备（Dev）

## 前置条件

- 操作系统：Windows/macOS/Linux
- Node.js 20+ 与 npm
- Java 21（后端运行）
- Maven Wrapper（各服务模块自带）
- Docker Desktop（可选，用于 Compose）

## 代码结构

- 后端：untitled1（多服务 Maven 项目）
- 前端：todo-board（Vue + Vite）

## 本地开发（非 Docker）

### 前端

```bash
cd D:/Download/todo-board
npm install
npm run dev
```

默认地址：http://localhost:4173/

### 后端

每个服务从其模块目录启动：

```bash
cd D:/Project/untitled1/eureka-8001
./mvnw spring-boot:run
```

依次启动：

- eureka-8002
- eureka-8003
- api-gateway
- provider-8201
- provider-8202
- provider-8203
- todo-service
- ai-service

## Docker Compose 开发

```bash
cd D:/Project/untitled1
docker-compose up -d --build
```

## 端口冲突与权限

Windows 可能存在端口排除区间，Vite 默认端口 5173 可能无法绑定。当前配置使用 4173。
