# 职芽 JobSprout

基于 Spring Boot / Spring Cloud 的学生在线求职平台毕业设计骨架，包含后端多模块、数据库脚本和 Vue 3 前端。

## 环境要求

- JDK 17、Maven 3.9+
- MySQL 8.0、Redis 7.x
- Nacos 2.3.x
- Node.js 22.18+ 或 24.12+

## 启动步骤

1. 启动 Nacos 2.3.x：Linux/macOS 执行 `sh startup.sh -m standalone`，Windows 执行 `startup.cmd -m standalone`，控制台默认地址为 http://127.0.0.1:8848/nacos，账号密码通常为 nacos/nacos。
2. 创建 MySQL 数据库并执行 [init.sql](job-sprout-backend/sql/init.sql)（仅新建环境使用，该脚本会删除原数据库）。脚本默认连接配置为 root/123456，可在各服务的 `application.yml` 中修改。
3. 编译后端：在 `job-sprout-backend` 目录执行 `mvn clean package`。
4. 按顺序启动服务：认证 8081、用户 8082、职位 8083、简历 8084、消息 8085、管理 8086，最后启动网关 8500。每个服务启动类位于对应模块的 `src/main/java`。
5. 启动前端：在 `job-sprout-web` 执行 `npm install` 和 `npm run dev`，访问 http://localhost:5173。项目已接入 Tailwind CSS 4，使用 Vite 插件。

## 服务地址

| 服务 | 端口 | 地址 |
|---|---:|---|
| Gateway | 8500 | http://localhost:8500 |
| Auth | 8081 | http://localhost:8081 |
| User | 8082 | http://localhost:8082 |
| Job | 8083 | http://localhost:8083 |
| Resume | 8084 | http://localhost:8084 |
| Message | 8085 | http://localhost:8085 |
| Admin | 8086 | http://localhost:8086 |
| Web | 5173 | http://localhost:5173 |

各业务服务提供 `GET /api/{service}/health` 示例接口；认证服务提供 `POST /api/auth/login` 和 `POST /api/auth/register`。网关根据 `/api/auth/**`、`/api/user/**`、`/api/job/**`、`/api/resume/**`、`/api/message/**`、`/api/admin/**` 路径转发到 Nacos 中的服务。

## 目录

`job-sprout-backend` 是 Maven 父工程，包含 common、gateway、auth、user、job、resume、message、admin 八个模块；`job-sprout-web` 是 Vue 3 + Vite 前端。

## 本次升级：公告群发、图片上传和操作日志

### 已有数据库升级

使用具有建表/修改表权限的数据库账号连接 `job_sprout`，执行：

```sql
SOURCE D:/mdliu9/JobProut/job-sprout-backend/sql/migration_add_uploads_and_operation_logs.sql;
```

也可以在数据库客户端打开并执行该 SQL 文件。脚本可重复执行，增加 `operation_log`、缺失的 `notification_broadcast`、`notification.broadcast_id` 和 `company_info.license_url`，不会删除现有数据。
**已有环境不要重新执行 `init.sql`，它会删除数据库。** 历史单用户通知保持原样；新发布的公告按批次记录接收身份，不能从旧通知可靠推断群发身份。

升级数据库后重启 **user、job、admin、gateway** 服务，再启动前端。网关继续使用 Nacos 中的 **8500** 端口配置。若 Nacos 覆盖了相关配置，请同步用户服务的上传大小设置。

### 图片上传

- 上传接口：`POST /api/user/files/images`，表单字段 `file`，需要登录。
- 图片读取：`GET /api/user/files/images/{服务端生成的文件名}`。
- 支持 JPG、PNG、GIF，原文件不超过 5 MB、像素不超过 2000 万；按真实图片内容校验并重新编码，GIF 保存首帧。
- 已接入个人头像、简历照片、企业 Logo、营业执照、系统 Logo、学生和企业聊天图片。头像立即保存；简历/企业/系统图片需要点击所在表单的保存按钮；更换营业执照会重新进入待审核状态。
- 可复用组件：`job-sprout-web/src/components/ImageUpload.vue`；其他图片字段可直接复用。
- 当前是本地图片存储，默认位于 **用户服务启动工作目录** 下的 `.uploads/images`。建议在启动用户服务前配置固定目录：

```powershell
$env:JOBSPROUT_IMAGE_DIR = 'D:/mdliu9/JobProut/.uploads/images'
```

不要在重启时清理该目录。图片通过随机地址公开读取，不支持 PDF/Office 附件或私密文件权限控制；多实例部署需共享存储。生产前端需将 `/api` 反向代理到网关；分域部署可配置 `VITE_API_BASE_URL`。

### 操作日志

在「系统配置 → 操作日志」查看，接口为 `GET /api/admin/operation-logs?pageNum=1&pageSize=10&search=`，仅管理员可用。
记录用户管理、职位审核/上下架、企业审核/状态、面经审核、公告发布/撤回、系统配置修改，包含操作人、目标、时间、IP 和摘要。业务操作与日志在同一事务中提交；失败操作不会记录为成功，日志写入失败会回滚业务操作。不记录密码、令牌、完整请求体。
IP 来自网关覆盖的 `X-Client-IP`；网关前有反向代理时当前记录的是该代理地址。

### 验证

```powershell
mvn -f job-sprout-backend/pom.xml package
cd job-sprout-web
npm run build
```

后端测试使用临时图片目录与隔离的 H2 数据库，不修改现有业务库。浏览器页面检查使用隔离的接口样例，不代表现有 Nacos/MySQL 环境已完成联调。

### 操作日志表结构

操作日志统一使用 `sql/init.sql` 中第 13 张表的原始结构：角色 `role`、模块 `module`、操作 `operation`、摘要 `request_param`。
实体不再映射 `operator_role / action / target_type / target_id / detail / update_time / deleted`；目标 ID 放入摘要。
已有数据库符合该建表定义时，重启 admin 服务并更新前端即可，不需要重建表或执行额外迁移。数据库中额外的可空字段不会影响实体读写。
