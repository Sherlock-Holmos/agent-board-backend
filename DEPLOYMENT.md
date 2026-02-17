# Docker 部署指南

本项目包含完整的微服务架构，使用 Docker Compose 进行一键部署。

## 项目架构

### 后端服务
- **Eureka Server 集群** (8001, 8002, 8003) - 服务注册与发现
- **Provider Service** (8201, 8202, 8203) - 用户服务（多实例）
- **Todo Service** (8211) - 待办事项服务
- **AI Service** (8221) - AI 代理服务
- **API Gateway** (8080) - 统一网关入口

### 前端服务
- **Frontend** (80) - Vue.js + TypeScript 应用

### 基础设施
- **MySQL** (3306) - 数据库

## 前置要求

1. **Docker** (版本 20.10+)
2. **Docker Compose** (版本 2.0+)

安装 Docker：
```bash
# Linux
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Windows/Mac
# 下载并安装 Docker Desktop: https://www.docker.com/products/docker-desktop
```

## 部署步骤

### 1. 准备项目文件

确保项目结构如下：
```
d:\项目根目录\
├── untitled1\                    # 后端项目
│   ├── docker-compose.yml
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── eureka-8001\
│   ├── eureka-8002\
│   ├── eureka-8003\
│   ├── provider-8201\
│   ├── provider-8202\
│   ├── provider-8203\
│   ├── todo-service\
│   ├── ai-service\
│   └── api-gateway\
└── todo-board\                   # 前端项目
    ├── Dockerfile
    ├── nginx.conf
    └── .dockerignore
```

### 2. 修改配置（可选）

如果需要修改数据库密码或其他配置，编辑 `docker-compose.yml`：

```yaml
mysql:
  environment:
    MYSQL_ROOT_PASSWORD: rootpassword    # 修改 root 密码
    MYSQL_DATABASE: mybatis_demo
    MYSQL_USER: Holmes                   # 修改用户名
    MYSQL_PASSWORD: 000000              # 修改密码
```

### 3. 构建并启动所有服务

在 `d:\Project\untitled1` 目录下执行：

```bash
# 构建并启动所有服务
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 4. 验证部署

访问以下地址验证服务是否正常运行：

- **前端应用**: http://localhost
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8001
- **Todo Service**: http://localhost:8211
- **AI Service**: http://localhost:8221

## 常用命令

### 查看服务状态
```bash
docker-compose ps
```

### 查看日志
```bash
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f api-gateway
docker-compose logs -f mysql
```

### 停止服务
```bash
# 停止所有服务
docker-compose stop

# 停止特定服务
docker-compose stop api-gateway
```

### 启动服务
```bash
# 启动所有服务
docker-compose start

# 启动特定服务
docker-compose start api-gateway
```

### 重启服务
```bash
# 重启所有服务
docker-compose restart

# 重启特定服务
docker-compose restart api-gateway
```

### 删除服务
```bash
# 停止并删除所有容器、网络
docker-compose down

# 停止并删除所有容器、网络、数据卷
docker-compose down -v
```

### 重新构建服务
```bash
# 重新构建并启动
docker-compose up -d --build

# 重新构建特定服务
docker-compose build api-gateway
docker-compose up -d api-gateway
```

### 进入容器
```bash
# 进入 MySQL 容器
docker-compose exec mysql bash

# 进入 API Gateway 容器
docker-compose exec api-gateway sh
```

## 生产环境部署建议

### 1. 使用环境变量文件

创建 `.env` 文件：
```env
MYSQL_ROOT_PASSWORD=your_secure_password
MYSQL_PASSWORD=your_secure_password
JWT_SECRET=your_jwt_secret
SILICONFLOW_API_KEY=your_api_key
```

修改 `docker-compose.yml` 使用环境变量：
```yaml
env_file:
  - .env
```

### 2. 使用外部 MySQL

如果已有 MySQL 数据库，修改 `docker-compose.yml`：
```yaml
services:
  # 移除 mysql 服务定义
  
  provider-8201:
    environment:
      - SPRING_DATASOURCE_URL=jdbc:mysql://your-mysql-host:3306/mybatis_demo
```

### 3. 配置反向代理

使用 Nginx 作为反向代理：
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://localhost:80;
    }

    location /api/ {
        proxy_pass http://localhost:8080/;
    }
}
```

### 4. 配置 SSL/TLS

使用 Let's Encrypt 获取免费 SSL 证书：
```bash
# 安装 certbot
sudo apt-get install certbot

# 获取证书
sudo certbot certonly --standalone -d your-domain.com
```

### 5. 资源限制

在 `docker-compose.yml` 中添加资源限制：
```yaml
services:
  api-gateway:
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
```

## 故障排查

### 服务无法启动

1. 检查端口是否被占用：
```bash
netstat -tuln | grep -E '80|8080|8001|8002|8003|8201|8202|8203|8211|8221|3306'
```

2. 查看服务日志：
```bash
docker-compose logs -f [service-name]
```

### 数据库连接失败

1. 检查 MySQL 是否正常运行：
```bash
docker-compose exec mysql mysql -u Holmes -p000000 -e "SELECT 1"
```

2. 检查网络连接：
```bash
docker-compose exec provider-8201 ping mysql
```

### 服务注册失败

1. 检查 Eureka Server 是否正常运行：
```bash
curl http://localhost:8001/eureka/apps
```

2. 查看服务日志，检查 Eureka 配置

### 前端无法访问后端

1. 检查 API Gateway 是否正常运行：
```bash
curl http://localhost:8080/actuator/health
```

2. 检查 nginx 配置中的代理设置

## 数据备份

### 备份 MySQL 数据
```bash
docker-compose exec mysql mysqldump -u Holmes -p000000 mybatis_demo > backup.sql
```

### 恢复 MySQL 数据
```bash
docker-compose exec -T mysql mysql -u Holmes -p000000 mybatis_demo < backup.sql
```

## 性能优化

### 1. 使用多阶段构建优化镜像大小

已使用多阶段构建，镜像已优化。

### 2. 启用 Docker BuildKit

```bash
export DOCKER_BUILDKIT=1
docker-compose build
```

### 3. 使用镜像缓存

Docker Compose 会自动利用缓存加速构建。

### 4. 调整 JVM 参数

在 `Dockerfile` 中添加：
```dockerfile
ENTRYPOINT ["java", "-Xmx512m", "-Xms256m", "-jar", "app.jar"]
```

## 监控

### 查看容器资源使用情况
```bash
docker stats
```

### 查看容器详细信息
```bash
docker inspect [container-name]
```

## 安全建议

1. **不要在代码中硬编码敏感信息**，使用环境变量或密钥管理工具
2. **定期更新基础镜像**：`docker pull maven:3.9-eclipse-temurin-21`
3. **限制容器权限**，避免使用 `--privileged` 标志
4. **使用非 root 用户运行应用**
5. **定期备份数据**
6. **配置防火墙规则**，只开放必要的端口

## 联系支持

如有问题，请查看项目文档或联系开发团队。
