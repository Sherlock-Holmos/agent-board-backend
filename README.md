# Agent Board Backend

基于 Spring Cloud 微服务架构的待办系统后端服务集群。

## 功能特性

- ✅ **用户管理**：用户注册、登录、认证与授权
- 📋 **任务管理**：待办任务的增删改查、分类与标签管理
- 🤖 **AI 智能助手**：基于 LangChain4j 的智能对话与任务推理
- 🔍 **向量搜索**：基于 PGVector 的语义搜索能力
- 🔐 **统一网关**：API Gateway 统一入口与路由
- 📊 **服务治理**：Eureka 集群实现服务注册与发现
- 🔄 **负载均衡**：Provider 服务多实例部署
- 🐳 **容器化部署**：Docker Compose 一键部署

## 技术栈

### 核心框架
- **Java 21** - JDK 版本
- **Spring Boot 3.3.4** - 应用框架
- **Spring Cloud 2023.0.3** - 微服务生态
- **Spring Cloud Gateway** - API 网关
- **Netflix Eureka** - 服务注册与发现
- **OpenFeign** - 声明式 HTTP 客户端

### 数据存储
- **MySQL 8.0** - 关系型数据库
- **PostgreSQL + PGVector** - 向量数据库

### AI 能力
- **LangChain4j 1.0.0-beta3** - AI 集成框架
- **OpenAI API** - 大语言模型

### 开发工具
- **Maven** - 项目构建管理
- **MyBatis 3.0.3** - 持久层框架
- **Lombok** - 简化 Java 开发
- **JWT (JJWT 0.11.5)** - 身份认证

## 项目结构

```
agent-board-backend/
├── pom.xml                    # 父项目配置
├── docker-compose.yml         # Docker 编排配置
├── Dockerfile                 # 统一构建镜像
├── DEPLOYMENT.md              # 详细部署文档
├── UPLOAD_GUIDE.md            # 上传指南
├── eureka-8001/               # Eureka 服务注册中心节点1
├── eureka-8002/               # Eureka 服务注册中心节点2
├── eureka-8003/               # Eureka 服务注册中心节点3
├── api-gateway/               # API 网关服务
├── provider-8201/             # 用户服务（可多实例）
├── todo-service/              # 待办事项核心服务
├── ai-service/                # AI 智能助手服务
│   └── pgvector/              # PGVector 初始化脚本
├── commAPI/                   # 公共 API 模块
└── docs/                      # 文档目录
    ├── db/                    # 数据库文档
    └── enterprise/            # 企业级文档
```

## 快速开始

### 环境要求

- **JDK 21+**
- **Maven 3.8+**
- **MySQL 8.0+**
- **Docker & Docker Compose**（可选，用于容器化部署）

### 本地开发

#### 1. 克隆项目

```bash
cd agent-board-backend
```

#### 2. 配置数据库

确保 MySQL 服务已启动，创建数据库：

```sql
CREATE DATABASE mybatis_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 3. 修改配置文件

根据实际情况修改各服务的 `application.yml` 配置文件：
- 数据库连接信息
- OpenAI API Key（ai-service）
- Eureka 服务地址

#### 4. 启动服务

按以下顺序启动各服务：

```bash
# 1. 启动 Eureka 集群（任意顺序）
cd eureka-8001 && mvn spring-boot:run &
cd eureka-8002 && mvn spring-boot:run &
cd eureka-8003 && mvn spring-boot:run &

# 2. 启动基础服务
cd provider-8201 && mvn spring-boot:run &
cd todo-service && mvn spring-boot:run &
cd ai-service && mvn spring-boot:run &

# 3. 启动网关
cd api-gateway && mvn spring-boot:run
```

#### 5. 验证服务

- Eureka 控制台：http://localhost:8001/
- API Gateway：http://localhost:8080/
- 检查所有服务是否已注册到 Eureka

### Docker Compose 部署

推荐使用 Docker Compose 进行一键部署，详细说明请参考 [DEPLOYMENT.md](DEPLOYMENT.md)。

#### 快速部署

```bash
# 构建并启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

#### 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| MySQL | 3306 | 数据库 |
| PGVector | 5432 | 向量数据库 |
| Eureka-8001 | 8001 | 服务注册中心节点1 |
| Eureka-8002 | 8002 | 服务注册中心节点2 |
| Eureka-8003 | 8003 | 服务注册中心节点3 |
| Provider-8201 | 8201 | 用户服务实例1 |
| Provider-8202 | 8202 | 用户服务实例2 |
| Provider-8203 | 8203 | 用户服务实例3 |
| Todo Service | 8211 | 待办事项服务 |
| AI Service | 8221 | AI 智能助手服务 |
| API Gateway | 8080 | 统一网关入口 |

## API 文档

### 网关路由

API Gateway 统一入口：`http://localhost:8080`

主要路由规则：
- `/user/**` → Provider Service（用户相关）
- `/todo/**` → Todo Service（待办任务）
- `/ai/**` → AI Service（智能助手）

### 接口示例

详细的 API 文档请参考 [docs/enterprise/09-api-gateway-and-apis.md](docs/enterprise/09-api-gateway-and-apis.md)

## 微服务架构

### 调用链路

```
Frontend (Vue3)
    ↓
API Gateway (8080)
    ↓
Eureka Service Registry
    ↓
├── Provider Service (8201/8202/8203) → MySQL
├── Todo Service (8211) → MySQL
└── AI Service (8221) → PGVector + Todo Service
```

### 服务说明

- **Eureka Server**：3节点集群，实现服务注册与发现的高可用
- **API Gateway**：基于 Spring Cloud Gateway，提供统一入口、路由、限流、鉴权
- **Provider Service**：用户服务，支持多实例负载均衡
- **Todo Service**：待办系统核心业务服务
- **AI Service**：集成 LangChain4j，提供智能对话与任务推理能力

## 开发指南

### 构建项目

```bash
# 在根目录执行
mvn clean install

# 跳过测试
mvn clean install -DskipTests
```

### 添加新微服务

1. 在 `pom.xml` 中添加 module
2. 创建服务目录和配置文件
3. 配置 Eureka Client
4. 在 API Gateway 中添加路由规则
5. 更新 `docker-compose.yml`

### 日志查看

```bash
# Docker 环境
docker-compose logs -f [service-name]

# 本地开发
# 日志文件位置：各服务的 logs/ 目录
```

## 文档资源

- [DEPLOYMENT.md](DEPLOYMENT.md) - Docker 部署详细指南
- [UPLOAD_GUIDE.md](UPLOAD_GUIDE.md) - 上传与发布指南
- [docs/enterprise/](docs/enterprise/) - 企业级完整文档
  - [系统概览](docs/enterprise/01-system-overview.md)
  - [架构设计](docs/enterprise/02-architecture.md)
  - [环境搭建](docs/enterprise/03-environment-setup-dev.md)
  - [运维手册](docs/enterprise/04-runbook-dev.md)
  - [配置说明](docs/enterprise/05-configuration.md)
  - [安全设计](docs/enterprise/06-security-dev.md)
  - [可观测性](docs/enterprise/07-observability-dev.md)
  - [API 网关](docs/enterprise/09-api-gateway-and-apis.md)
- [docs/db/ERD.md](docs/db/ERD.md) - 数据库设计文档

## 配置说明

### 环境变量

主要环境变量（Docker 环境）：

```bash
# MySQL
MYSQL_ROOT_PASSWORD=rootpassword
MYSQL_DATABASE=mybatis_demo
MYSQL_USER=Holmes
MYSQL_PASSWORD=000000

# PostgreSQL (PGVector)
POSTGRES_USER=ai
POSTGRES_PASSWORD=ai
POSTGRES_DB=ai_vector

# Spring Profile
SPRING_PROFILES_ACTIVE=cluster
```

### 配置文件

各服务的配置文件位于 `src/main/resources/application.yml`，支持多环境配置：
- `application.yml` - 默认配置
- `application-dev.yml` - 开发环境
- `application-prod.yml` - 生产环境

## 监控与运维

### 健康检查

```bash
# 检查服务健康状态
curl http://localhost:8080/actuator/health
```

### Eureka 控制台

访问 http://localhost:8001/ 查看服务注册情况

### 数据库管理

```bash
# 进入 MySQL 容器
docker exec -it mysql mysql -uHolmes -p000000 mybatis_demo

# 进入 PGVector 容器
docker exec -it pgvector psql -U ai -d ai_vector
```

## 故障排查

### 常见问题

1. **服务无法注册到 Eureka**
   - 检查 Eureka 服务是否正常启动
   - 确认网络配置和服务地址是否正确

2. **数据库连接失败**
   - 确认数据库服务已启动
   - 检查连接字符串、用户名密码
   - 查看防火墙设置

3. **AI 服务调用失败**
   - 确认 OpenAI API Key 配置正确
   - 检查网络是否可以访问 OpenAI 服务
   - 查看 PGVector 服务状态

4. **Gateway 路由失败**
   - 检查目标服务是否已注册到 Eureka
   - 确认路由配置是否正确
   - 查看 Gateway 日志

### 日志级别调整

在 `application.yml` 中修改日志级别：

```yaml
logging:
  level:
    root: INFO
    com.holmes: DEBUG
```

## 许可证

本项目仅供学习和研究使用。

## 联系方式

如有问题或建议，请通过 Issue 提交。
