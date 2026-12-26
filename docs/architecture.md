# 课程大作业 · 系统结构

## 请求路径

浏览器通过 Thymeleaf 页面和 JavaScript 访问 Spring MVC。Shiro 从会话读取用户身份，控制器接收请求，服务层调用 MyBatis 映射或 JPA 仓库，最终访问 MySQL。数据库映射 XML 位于 Java 包内，Maven 会将它们与接口一起打包。

```mermaid
flowchart LR
    A[浏览器] --> B[Shiro 会话与角色]
    B --> C[Spring MVC]
    C --> D[业务服务]
    D --> E[MyBatis / JPA]
    E --> F[(MySQL)]
    D -. 可选 .-> G[Redis / RabbitMQ]
```

## 16 张表

| 业务 | 数据表 | 主要关系 |
| --- | --- | --- |
| 身份与菜单 | user、role、user_role、page、role_page | 账号通过角色得到菜单 |
| 科室 | department、user_department | 演示医生对应科室 |
| 预约与就诊 | appointment、diagnosis | 预约号连接两类记录，用户和医生均引用 user |
| 宠物 | pet、pet_daily、standard | 一只宠物属于一位主人，有多次健康日志 |
| 医药字典 | medic、symptom | 一条药品示例可关联多个症状 |
| 信息展示 | notice、inform | 首页热点及通知 |

## 预约流程

1. 登录后请求 `/user/apply/getCurrentUserPets`，获取当前账号名下的宠物。
2. 通过 `getAllDepartments`、`getDoctorsByDepartment` 和 `getBookedTimeSlots` 展示候选时段。
3. `POST /user/apply/doAdd` 核对宠物归属、预约时间与占用状态，写入预约号。默认允许未来七天之内的预约。
4. 预约状态 1 为已预约，2 为已确认，3 为已取消，4 为已完成。取消会保留历史记录。

当前重复预约检查采用先查询再写入的方式。顺序操作的重复检查不能证明并发请求下互斥。多用户部署需要为有效时段补充数据库唯一性约束或事务锁，并重新审查全部角色权限。
