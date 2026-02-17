# 服务器部署指南

## 📁 服务器目录结构

在服务器上创建以下目录结构：

```
/opt/todo-board-app/          # 或 C:\todo-board-app (Windows)
├── backend/                  # 后端项目 (untitled1)
│   ├── docker-compose.yml
│   ├── Dockerfile
│   ├── deploy.sh
│   ├── deploy.ps1
│   ├── eureka-8001/
│   ├── eureka-8002/
│   ├── eureka-8003/
│   ├── provider-8201/
│   ├── provider-8202/
│   ├── provider-8203/
│   ├── todo-service/
│   ├── ai-service/
│   └── api-gateway/
└── frontend/                 # 前端项目 (todo-board)
    ├── Dockerfile
    ├── nginx.conf
    └── src/
```

## 📤 上传文件到服务器

### 方法 1: 使用 SCP (Linux/Mac)

```bash
# 上传后端项目
scp -r d:\Project\untitled1 user@server-ip:/opt/todo-board-app/backend

# 上传前端项目
scp -r d:\Download\todo-board user@server-ip:/opt/todo-board-app/frontend
```

### 方法 2: 使用 SFTP 客户端

推荐使用以下工具：
- **WinSCP** (Windows)
- **FileZilla** (跨平台)
- **Cyberduck** (跨平台)

步骤：
1. 连接到服务器
2. 创建目录 `/opt/todo-board-app/backend` 和 `/opt/todo-board-app/frontend`
3. 将 `d:\Project\untitled1` 的内容上传到 `backend` 目录
4. 将 `d:\Download\todo-board` 的内容上传到 `frontend` 目录

### 方法 3: 使用 Git (推荐)

如果项目在 Git 仓库中：

```bash
# 在服务器上克隆项目
git clone your-repo-url /opt/todo-board-app/backend

# 如果前端是独立仓库
git clone frontend-repo-url /opt/todo-board-app/frontend
```

### 方法 4: 使用 rsync (Linux/Mac)

```bash
# 上传后端项目
rsync -avz --progress d:\Project\untitled1/ user@server-ip:/opt/todo-board-app/backend/

# 上传前端项目
rsync -avz --progress d:\Download\todo-board/ user@server-ip:/opt/todo-board-app/frontend/
```

## 🚀 部署到服务器

### Linux 服务器

```bash
# 1. 上传文件（使用上述任一方法）

# 2. 进入后端目录
cd /opt/todo-board-app/backend

# 3. 给部署脚本添加执行权限
chmod +x deploy.sh

# 4. 运行部署脚本
./deploy.sh

# 或者手动执行
docker-compose up -d --build
```

### Windows 服务器

```powershell
# 1. 上传文件（使用 WinSCP 或其他工具）

# 2. 进入后端目录
cd C:\todo-board-app\backend

# 3. 运行部署脚本
.\deploy.ps1

# 或者手动执行
docker-compose up -d --build
```

## 🔍 验证部署

```bash
# 检查服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 访问应用
# 前端: http://服务器IP
# API Gateway: http://服务器IP:8080
# Eureka: http://服务器IP:8001
```

## 📝 注意事项

1. **权限问题**：确保有权限在服务器上创建目录和运行 Docker
2. **端口占用**：确保服务器上的端口未被占用
3. **Docker 安装**：确保服务器已安装 Docker 和 Docker Compose
4. **防火墙**：确保防火墙允许访问所需端口
5. **数据库初始化**：首次部署可能需要手动初始化数据库

## 🔄 更新部署

当需要更新应用时：

```bash
# 1. 停止服务
docker-compose stop

# 2. 上传新文件

# 3. 重新构建并启动
docker-compose up -d --build
```

## 🗑️ 卸载

```bash
# 停止并删除所有容器、网络、数据卷
docker-compose down -v

# 删除项目文件
rm -rf /opt/todo-board-app
```
