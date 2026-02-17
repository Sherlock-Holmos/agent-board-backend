#!/bin/bash

set -e

echo "========================================="
echo "  Todo Board 应用部署脚本"
echo "========================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
BACKUP_DIR="${PROJECT_DIR}-backup"

echo ""
echo "检测到项目目录: $PROJECT_DIR"

echo ""
echo "步骤 2: 备份现有部署（如果存在）"
if [ -d "$PROJECT_DIR/backend" ]; then
    BACKUP_NAME="backup-$(date +%Y%m%d-%H%M%S)"
    echo "备份现有部署到: $BACKUP_DIR/$BACKUP_NAME"
    mkdir -p $BACKUP_DIR
    sudo cp -r $PROJECT_DIR $BACKUP_DIR/$BACKUP_NAME
fi

echo ""
echo "步骤 3: 停止并删除旧容器"
cd $PROJECT_DIR/backend 2>/dev/null || true
sudo docker-compose down -v 2>/dev/null || true

echo ""
echo "步骤 4: 检查项目结构"
if [ ! -d "$PROJECT_DIR/frontend" ]; then
    echo "错误: 未找到 frontend 目录"
    echo "请确保项目结构为:"
    echo "  $PROJECT_DIR/"
    echo "  ├── backend/ (当前目录)"
    echo "  └── frontend/"
    exit 1
fi

echo "✓ 项目结构检查通过"

echo ""
echo "步骤 5: 设置权限"
sudo chown -R $USER:$USER $PROJECT_DIR
chmod +x $PROJECT_DIR/backend/mvnw 2>/dev/null || true

echo ""
echo "步骤 6: 构建并启动服务"
cd $PROJECT_DIR/backend
docker-compose up -d --build

echo ""
echo "步骤 7: 等待服务启动"
echo "等待服务启动（约 30 秒）..."
sleep 30

echo ""
echo "步骤 8: 检查服务状态"
docker-compose ps

echo ""
echo "========================================="
echo "  部署完成！"
echo "========================================="
echo ""
echo "访问地址："
echo "  前端应用: http://$(hostname -I | awk '{print $1}')"
echo "  API Gateway: http://$(hostname -I | awk '{print $1}'):8080"
echo "  Eureka Dashboard: http://$(hostname -I | awk '{print $1}'):8001"
echo ""
echo "查看日志: docker-compose logs -f"
echo "停止服务: docker-compose stop"
"
