# 🎂 生日提醒程序

一个轻量级的 Java 生日提醒程序，支持公历和农历生日，通过 QQ 邮箱发送提醒邮件。

## ✨ 功能特性

- ✅ 支持公历和农历两种生日格式
- ✅ 三次提醒：生日前 3 天、前 1 天、当天（每天早上 8 点）
- ✅ 通过 QQ 邮箱发送精美的 HTML 格式提醒邮件
- ✅ 支持 Docker 部署，配置文件外部挂载
- ✅ 配置文件分离，敏感信息不泄露

## 📁 项目结构

```
birthday/
├── pom.xml                      # Maven 配置文件
├── Dockerfile                   # Docker 镜像构建文件
├── docker-compose.yml           # Docker Compose 配置
├── config.properties.example    # 配置文件模板
├── birthdays.txt                # 生日数据文件
├── build-and-export.sh          # Linux/Mac 构建导出脚本
├── build-and-export.ps1         # Windows 构建导出脚本
└── src/main/java/prv/lili/
    ├── Main.java               # 主程序入口
    ├── config/
    │   └── Config.java         # 配置管理（从外部文件读取）
    ├── model/
    │   └── Birthday.java       # 生日实体类
    ├── service/
    │   ├── BirthdayReader.java # 生日数据读取器
    │   ├── LunarConverter.java # 农历转换工具
    │   ├── ReminderChecker.java # 提醒检查器
    │   ├── EmailSender.java    # 邮件发送器
    │   └── EmailTemplate.java  # 邮件模板生成器
    └── test/
        ├── BirthdayTest.java   # 生日测试类
        └── EmailTest.java     # 邮件测试类
```

## 🚀 快速开始

### 1. 配置邮件信息

复制配置文件模板并填写真实信息：

```bash
# 复制配置文件
cp config.properties.example config.properties

# 编辑配置文件，填入你的 QQ 邮箱信息
# - smtp.host: SMTP 服务器地址
# - smtp.port: SMTP 端口（QQ 邮箱使用 465）
# - from.email: 发送邮箱地址
# - to.email: 接收邮箱地址
# - auth.code: SMTP 授权码（在 QQ 邮箱设置中开启 SMTP 服务后获取）
```

> 💡 **提示**：授权码获取方式：QQ 邮箱 → 设置 → 账户 → POP3/IMAP/SMTP/Exchange/CardDAV 服务 → 开启 SMTP 服务

### 2. 配置生日数据

编辑 `birthdays.txt` 文件，每行一条记录：

```
# 格式：姓名 公历/农历 月.日
# 示例：
lili 公历 1.10
liyu 农历 3.2
张三 公历 5.20
```

**说明：**
- **公历**：使用公历日期（如 `1.10` 表示 1 月 10 日）
- **农历**：使用农历日期，程序会自动转换为公历进行提醒（如 `3.2` 表示农历 3 月 2 日）
- 日期格式：`月.日`（注意是点号，不是斜杠）

### 3. 本地编译

```bash
mvn clean package
```

### 4. 本地运行测试

```bash
# 测试模式：立即执行一次提醒检查
java -jar target/birthday-1.0-SNAPSHOT.jar birthdays.txt --test
```

## 🐳 Docker 部署

### 方式一：使用 Docker Compose（推荐）

```bash
# 构建并启动
docker-compose up -d

# 查看日志
docker logs -f birthday-reminder

# 停止服务
docker-compose down
```

### 方式二：直接使用 Docker

```bash
# 1. 构建镜像
mvn clean package
docker build -t birthday-reminder .

# 2. 运行容器
docker run -d \
  --name birthday-reminder \
  --restart unless-stopped \
  -v /path/to/config.properties:/app/config.properties \
  -v /path/to/birthdays.txt:/app/birthdays.txt \
  birthday-reminder
```

**参数说明：**
- `--restart unless-stopped`：容器退出时自动重启
- `-v /path/to/config.properties:/app/config.properties`：挂载配置文件
- `-v /path/to/birthdays.txt:/app/birthdays.txt`：挂载生日数据文件

### 方式三：NAS 部署（导出镜像）

如果需要部署到 NAS 等无法直接从 Dockerfile 构建的环境，可以使用导出脚本：

#### Windows

```powershell
.\build-and-export.ps1
```

#### Linux/Mac

```bash
chmod +x build-and-export.sh
./build-and-export.sh
```

脚本会自动：
1. 编译项目 `mvn clean package`
2. 构建 Docker 镜像
3. 导出镜像为 `birthday-reminder.tar` 文件

**NAS 导入步骤：**
1. 将 `birthday-reminder.tar` 上传到 NAS
2. 在 NAS 的 Docker 管理界面中导入镜像
3. 创建容器，挂载配置文件和生日数据文件

## 🔧 依赖说明

- **javax.mail** (1.6.2)：邮件发送功能
- **lunar** (1.3.0)：农历转换功能

## ⚠️ 注意事项

1. **敏感信息保护**：`config.properties` 包含邮箱和授权码，已加入 `.gitignore`，请勿提交到版本库
2. **确保 QQ 邮箱已开启 SMTP 服务**并获取授权码
3. **农历转换可能存在误差**，建议重要日期使用公历
4. **Docker 部署时**：建议将配置文件和生日数据通过挂载方式使用，方便后续修改

## 📄 许可证

MIT License
