# Todo Board 应用部署脚本 (Windows)

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  Todo Board 应用部署脚本" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$projectDir = Split-Path -Parent $scriptDir
$backupDir = "$projectDir-backup"

Write-Host "检测到项目目录: $projectDir" -ForegroundColor Yellow

Write-Host "步骤 2: 备份现有部署（如果存在）" -ForegroundColor Yellow
if (Test-Path "$projectDir\backend") {
    $backupName = "backup-$(Get-Date -Format 'yyyyMMdd-HHmmss')"
    Write-Host "备份现有部署到: $backupDir\$backupName"
    Copy-Item -Path $projectDir -Destination "$backupDir\$backupName" -Recurse -Force
}

Write-Host "步骤 3: 停止并删除旧容器" -ForegroundColor Yellow
if (Test-Path "$projectDir\backend\docker-compose.yml") {
    Set-Location "$projectDir\backend"
    docker-compose down -v
}

Write-Host "步骤 4: 检查项目结构" -ForegroundColor Yellow
if (!(Test-Path "$projectDir\frontend")) {
    Write-Host "错误: 未找到 frontend 目录" -ForegroundColor Red
    Write-Host "请确保项目结构为:" -ForegroundColor Cyan
    Write-Host "  $projectDir\" -ForegroundColor Cyan
    Write-Host "  ├── backend\ (当前目录)" -ForegroundColor Cyan
    Write-Host "  └── frontend\" -ForegroundColor Cyan
    exit 1
}

Write-Host "✓ 项目结构检查通过" -ForegroundColor Green

Write-Host "步骤 5: 构建并启动服务" -ForegroundColor Yellow
Set-Location "$projectDir\backend"
docker-compose up -d --build

Write-Host "步骤 6: 等待服务启动" -ForegroundColor Yellow
Write-Host "等待服务启动（约 30 秒）..."
Start-Sleep -Seconds 30

Write-Host "步骤 7: 检查服务状态" -ForegroundColor Yellow
docker-compose ps

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "  部署完成！" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""
Write-Host "访问地址：" -ForegroundColor Cyan
$ip = (Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -notlike "127.*" -and $_.IPAddress -notlike "169.*" }).IPAddress | Select-Object -First 1
Write-Host "  前端应用: http://$ip" -ForegroundColor White
Write-Host "  API Gateway: http://$ip`:8080" -ForegroundColor White
Write-Host "  Eureka Dashboard: http://$ip`:8001" -ForegroundColor White
Write-Host ""
Write-Host "常用命令：" -ForegroundColor Cyan
Write-Host "  查看日志: docker-compose logs -f" -ForegroundColor White
Write-Host "  停止服务: docker-compose stop" -ForegroundColor White
Write-Host "  重启服务: docker-compose restart" -ForegroundColor White
Write-Host ""
