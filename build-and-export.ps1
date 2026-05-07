# Docker镜像构建和导出脚本 - Windows PowerShelly

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "   生日提醒程序 - Docker镜像导出" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

# 1. 编译打包
Write-Host ""
Write-Host "步骤1: 编译打包项目..." -ForegroundColor Yellow
mvn clean package
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ 编译失败，请检查错误信息" -ForegroundColor Red
    exit 1
}
Write-Host "✅ 编译成功" -ForegroundColor Green

# 2. 构建Docker镜像
Write-Host ""
Write-Host "步骤2: 构建Docker镜像..." -ForegroundColor Yellow
docker build -t birthday-reminder:latest .
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ 镜像构建失败，请检查错误信息" -ForegroundColor Red
    exit 1
}
Write-Host "✅ 镜像构建成功" -ForegroundColor Green

# 3. 导出镜像
Write-Host ""
Write-Host "步骤3: 导出镜像为tar文件..." -ForegroundColor Yellow
docker save -o birthday-reminder.tar birthday-reminder:latest
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ 镜像导出失败" -ForegroundColor Red
    exit 1
}

# 4. 显示文件信息
Write-Host ""
Write-Host "✅ 镜像导出成功！" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Cyan
$file = Get-Item birthday-reminder.tar
Write-Host "文件名称: $($file.Name)" -ForegroundColor White
Write-Host "文件大小: $([math]::Round($file.Length / 1MB, 2)) MB" -ForegroundColor White
Write-Host "文件路径: $($file.FullName)" -ForegroundColor White
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "📦 下一步操作:" -ForegroundColor Yellow
Write-Host "1. 将 birthday-reminder.tar 文件上传到绿联云NAS" -ForegroundColor White
Write-Host "2. 在NAS的Docker管理界面中:" -ForegroundColor White
Write-Host "   - 点击 '镜像' -> '导入镜像'" -ForegroundColor Gray
Write-Host "   - 选择 birthday-reminder.tar 文件" -ForegroundColor Gray
Write-Host "   - 等待导入完成" -ForegroundColor Gray
Write-Host ""
Write-Host "3. 创建并运行容器（参考部署指南.md）" -ForegroundColor White
Write-Host "==========================================" -ForegroundColor Cyan
