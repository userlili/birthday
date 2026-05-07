# 使用轻量级的 OpenJDK 8 镜像
FROM eclipse-temurin:8-jre-alpine

# 安装 CA 证书和时区数据（解决 SSL 连接和时区问题）
RUN apk add --no-cache ca-certificates tzdata && \
    ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    update-ca-certificates && \
    apk del tzdata

# 设置工作目录
WORKDIR /app

# 复制打包好的 JAR 文件
COPY target/birthday-1.0-SNAPSHOT.jar /app/birthday-reminder.jar

# 复制配置文件（可以通过挂载覆盖）
COPY config.properties /app/config.properties

# 复制默认生日配置文件（可以通过挂载覆盖）
COPY birthdays.txt /app/birthdays.txt

# 设置环境变量：时区
ENV TZ=Asia/Shanghai

# 运行程序
# config.properties 和 birthdays.txt 都可以通过挂载覆盖
CMD ["java", "-jar", "/app/birthday-reminder.jar", "/app/birthdays.txt"]
