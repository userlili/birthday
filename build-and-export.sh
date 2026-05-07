#!/bin/bash
# Docker镜像构建和导出脚本 - Linux/Mac

echo "=========================================="
echo "   生日提醒程序 - Docker镜像导出"
echo "=========================================="

# 1. 编译打包
echo ""
echo "步骤1: 编译打包项目..."
mvn clean package
if [ $? -ne 0 ]; then
    echo "❌ 编译失败，请检查错误信息"
    exit 1
fi
echo "✅ 编译成功"

# 2. 构建Docker镜像
echo ""
echo "步骤2: 构建Docker镜像..."
docker build -t birthday-reminder:latest .
if [ $? -ne 0 ]; then
    echo "❌ 镜像构建失败，请检查错误信息"
    exit 1
fi
echo "✅ 镜像构建成功"

# 3. 导出镜像
echo ""
echo "步骤3: 导出镜像为tar文件..."
docker save -o birthday-reminder.tar birthday-reminder:latest
if [ $? -ne 0 ]; then
    echo "❌ 镜像导出失败"
    exit 1
fi

# 4. 显示文件信息
echo ""
echo "✅ 镜像导出成功！"
echo "=========================================="
ls -lh birthday-reminder.tar
echo "=========================================="
echo ""
echo "📦 下一步操作:"
echo "1. 将 birthday-reminder.tar 文件上传到绿联云NAS"
echo "2. 在NAS的Docker管理界面中:"
echo "   - 点击 '镜像' -> '导入镜像'"
echo "   - 选择 birthday-reminder.tar 文件"
echo "   - 等待导入完成"
echo ""
echo "3. 创建并运行容器（参考部署指南.md）"
echo "=========================================="
