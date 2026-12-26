# 宠物医院预约管理系统 · 课程大作业

**Spring Boot 课程大作业** · 个人学习与课堂展示 · [English](README_EN.md)

项目围绕一次宠物就诊组织业务流程。宠物主人选择宠物、科室、医生和预约时段，医生查看预约和健康记录，管理员维护人员与菜单权限。仓库中的医院、用户和诊疗内容均为演示数据。请勿输入真实个人信息或把本项目作为实际诊疗服务。

| 角色 | 演示账号 | 可以体验的功能 |
| --- | --- | --- |
| 宠物主人 | `demo-user1` | 查看宠物档案、预约与取消、查看日志 |
| 医生 | `demo-doctor1` | 查看预约列表、健康史与统计 |
| 管理员 | `demo-admin` | 用户、角色、菜单和通知管理 |

## 快速运行

推荐使用 **JDK 21、Maven 3.9、MySQL 8.0**。项目使用 Spring Boot 2.2.2、Thymeleaf、MyBatis、Spring Data JPA、Apache Shiro 和 MySQL。Java 编译目标为 8。主页部分样式和脚本引用外部 CDN，首次浏览需联网。

### 1. 准备空数据库

在项目根目录进入 MySQL 客户端。请使用专用的本地数据库和账号，在客户端内依次执行下列命令。已有同名库时请先选择其他空库并修改连接地址。不要在已有业务库中执行。

```sql
CREATE DATABASE phms_demo CHARACTER SET utf8mb4;
USE phms_demo;
SOURCE database/schema.sql
SOURCE database/demo-data.sql
```

给本机应用账号 `phms` 授予该库的 SELECT、INSERT、UPDATE、DELETE 权限。账号由运行者在 MySQL 中创建，密码不写入源码。两份 SQL 只在初始化时执行一次。

### 2. 编译并启动

在项目根目录打开 PowerShell 7，将 JDK 21 的 bin 放在 PATH 前面，用 `java -version` 和 `mvn -v` 确认版本。可以直接运行 `./scripts/start.ps1` 并按提示输入密码，也可以在同一个终端中手动执行以下命令。

```powershell
$env:DB_USERNAME = 'phms'
$env:DB_PASSWORD = Read-Host 'MySQL 应用账号密码' -MaskInput
$env:DEMO_PASSWORD = Read-Host '本地演示登录密码，至少 12 位' -MaskInput
mvn clean package
java -jar target/phms-1.0.jar
```

默认数据库为 `127.0.0.1:3306/phms_demo`。非默认端口可通过环境变量 `DB_URL` 覆盖完整 JDBC URL。启动期间会为尚无密码的预置演示账户分别加盐。请等初始化结束，再打开 [首页](http://127.0.0.1:8086/) 或 [登录页](http://127.0.0.1:8086/index)。演示账户共用你设置的初始密码。再次启动不会覆盖已经保存的密码。不要使用真实账号密码。

### 3. 推荐演示路线

1. 使用 `demo-user1` 登录，查看“小爪1”的档案。
2. 打开预约管理，选择全科诊疗科和 `demo-doctor1`，在未来七天内选择可用时段。
3. 在预约列表核对状态。另开独立浏览器会话，以医生身份查看该预约。
4. 切回主人账号，取消预约。管理员可从用户管理查看角色配置。

## 可选的容器启动方式

安装 Docker Compose v2 后，复制 `.env.example` 为 `.env`，填入三组不同的随机密码。建议均使用 24 位以上的随机字母和数字。然后执行 `docker compose up --build`。端口仅映射至本机。停止使用 `docker compose down`，数据库与头像保留在卷内。初始化 SQL 仅在新数据库卷上自动执行。普通 Maven 启动不读取 `.env`。

## 测试与项目说明

- `mvn test` 运行密码处理单元测试。应用上下文测试需配置好隔离数据库并设置 `PHMS_INTEGRATION=true`。
- 启动后，在第二个终端设置相同的 `DEMO_PASSWORD`，可使用 Node.js 22 执行 `node scripts/smoke.mjs`。这会新增一条模拟预约并取消，**仅在演示库上运行**。
- [系统结构与数据模型](docs/architecture.md) · [GitHub 上传步骤与数据安全](docs/publication.md) · [验证记录](docs/verification.md)

此项目保留课程时期的框架版本，未做生产环境安全审计。请将它限定在本地教学环境中使用。Redis 和 RabbitMQ 扩展默认关闭。AI 问答默认仅给出本地提示。
