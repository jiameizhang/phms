# 数据安全与发布说明

**本仓库为课程大作业。** 建议仓库名 `pet-hospital-management-system`，描述可用「Spring Boot 课程大作业｜宠物医院预约、宠物档案与就诊记录管理系统」。

## 发布步骤

1. 解压发布包，进入与 `pom.xml` 同级的目录。GitHub Desktop 可通过新建本地仓库并将这些文件放入仓库的方式发布。请勿将原始作业目录或压缩包一同加入。
2. 也可以在空目录对应的新 GitHub 仓库下，按下方方式使用 Git。把占位地址替换成自己新建的空仓库 HTTPS 地址。先核对 Git 提交身份与邮箱，按需使用 GitHub 提供的 noreply 地址。
3. 先检查待提交列表，确认没有 `.env`、个人报告、数据库备份、头像、日志、构建目录和访问令牌。

```bash
git init -b main
git add .
git status --short
git diff --cached --stat
git commit -m "课程大作业：宠物医院预约管理系统"
git remote add origin https://github.com/OWNER/pet-hospital-management-system.git
git push -u origin main
```

## 数据边界

- SQL 保留表结构、角色、菜单及教学规则，重新构造业务样例。原始账号、密码摘要、身份证信息、病历和上传图片未作为演示数据使用。
- 演示密码使用 PBKDF2-HMAC-SHA256 和独立随机盐。不要将真实凭据放入脚本、截图或提交记录。
- 运行时上传的头像保存在 `runtime/avatars`。生产部署前仍需补充上传限制、完整的对象级鉴权、CSRF 防护、并发测试和依赖升级。
- 默认关闭外部 AI。设置 `OPENROUTER_API_KEY` 后提问内容会发往 OpenRouter，可能发生费用。可用 `OPENROUTER_MODEL` 选定模型。仅在本机测试，勿发送个人或健康信息。
- `messaging` 配置用于课堂扩展，依赖 Redis 和 RabbitMQ。配置项见 `application-messaging.properties`。默认流程不要求安装这些服务。

## 资料来源与使用范围

保留原作业中的部分界面图片、脚本、字体和样式。包含 CKEditor、Layui、jQuery、Bootstrap、ECharts、mmGrid、zTree 等第三方组件。已有版权说明及许可文件随组件保留，例如 [CKEditor 许可](../src/main/resources/static/samples/LICENSE.md)。第三方图片来源和再分发授权未逐项确认。项目未统一授予开源许可证，建议先设为私有仓库，公开前核对素材使用权和课程规定。
