# 职芽 JobSprout

基于 Spring Boot / Spring Cloud 的学生在线求职平台，包含后端多模块、数据库脚本和 Vue 3 前端。三端（学生 / 企业 / 管理员）业务闭环完整，并提供 AI 模拟面试、简历诊断、人岗匹配、面经社区、Offer 管理、数据驾驶舱等功能。

## 环境要求

- JDK 17、Maven 3.9+
- MySQL 8.0、Nacos 2.3.x（项目未使用 Redis）
- Node.js 22.18+ 或 24.12+
- 可选：Docker 24+（一键部署，见 [deploy/DEPLOY.md](deploy/DEPLOY.md)）

## 快速部署（Docker Compose，推荐）

无需逐服务启动，一条命令拉起 MySQL + Nacos + 8 个后端服务 + Nginx 前端：

```bash
cp deploy/.env.example .env
docker compose --env-file .env up -d --build
```

访问前端 `http://localhost/`。镜像同时支持 amd64 与 arm64。

按环境选择路线（三套共用同一份编排，迁移只需复制项目）：

- **零成本、毕设本地验收**：[VMware 本地虚拟机部署](deploy/vm/VMWARE.md)，含一键脚本与论文验收清单
- **本机已装好 Docker**：按上面的命令直接跑
- **需要公网链接给老师访问**：[deploy/DEPLOY.md](deploy/DEPLOY.md) 的云主机章节（含 Oracle 免费 ARM 机申请）

## 本地启动步骤（不用 Docker 时）

1. 启动 Nacos 2.3.x：Linux/macOS 执行 `sh startup.sh -m standalone`，Windows 执行 `startup.cmd -m standalone`，控制台默认地址为 http://127.0.0.1:8848/nacos，账号密码通常为 nacos/nacos。
2. 创建 MySQL 数据库并执行 [init.sql](job-sprout-backend/sql/init.sql)（仅新建环境使用，该脚本会删除原数据库）。各服务数据源默认连接 root / 0924（可用 `MYSQL_HOST`、`MYSQL_PASSWORD` 等环境变量覆盖），演示账号密码统一为 123456。
3. 编译后端：在 `job-sprout-backend` 目录执行 `mvn clean package`。
4. 按顺序启动服务：认证 8081、用户 8082、职位 8083、简历 8084、消息 8085、管理 8086、面试 8087，最后启动网关 8500。每个服务启动类位于对应模块的 `src/main/java`。AI 功能需要额外配置大模型密钥，见文末「AI 能力」章节。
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
| Interview | 8087 | http://localhost:8087 |
| Web | 5173 | http://localhost:5173 |

各业务服务提供 `GET /api/{service}/health` 示例接口；认证服务提供 `POST /api/auth/login` 和 `POST /api/auth/register`。网关根据 `/api/auth/**`、`/api/user/**`、`/api/job/**`、`/api/resume/**`、`/api/message/**`、`/api/admin/**` 路径转发到 Nacos 中的服务。

## 目录

`job-sprout-backend` 是 Maven 父工程，包含 common、gateway、auth、user、job、resume、message、admin 八个模块；`job-sprout-web` 是 Vue 3 + Vite 前端。

## 本次升级：公告群发、图片上传和操作日志

### 已有数据库升级

使用具有建表/修改表权限的数据库账号连接 `job_sprout`，执行：

```sql
SOURCE job-sprout-backend/sql/migration_add_uploads_and_operation_logs.sql;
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
$env:JOBSPROUT_IMAGE_DIR = '<项目根目录>/.uploads/images'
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

### AI 能力：DeepSeek 大模型（可选）

「AI 模拟面试」与「简历诊断」默认使用**本地规则引擎**（内置题库 + 启发式评分 / 关键词库加权评分），无需任何外部服务即可演示。配置 API Key 后，两个功能会自动切换为 **DeepSeek 大模型驱动**：动态生成面试题、按回答内容逐题点评、按简历实际内容给六维度分数与修改建议。若密钥未配置、网络超时或模型返回格式异常，会**自动回落**到规则引擎，不影响功能使用。

密钥只从**环境变量**读取，仓库里不保存明文。在 PowerShell 中启动相关服务前设置：

```powershell
$env:DEEPSEEK_API_KEY = '在这里粘贴你的密钥'
```

需要重启的两个服务是 **interview（8087）** 和 **resume（8084）**，其他服务不需要该变量。AK/SK 申请地址：<https://platform.deepseek.com/api_keys>。设置后不要提交任何包含密钥的截图或配置文件。

可选环境变量（都有默认值，通常不用改）：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DEEPSEEK_BASE_URL` | `https://api.deepseek.com` | OpenAI 兼容接口地址 |
| `DEEPSEEK_MODEL` | `deepseek-flash` | 模型 ID |
| `DEEPSEEK_TIMEOUT` | `20` | 超时秒数，超时即降级 |
| `DEEPSEEK_MAX_TOKENS` | `2500` | 单次回复最大 token 数 |

实现要点（可作为论文说明）：统一封装 `LlmClient`，强制 `response_format=json_object` 结构化输出；提示词明确输出字段与约束，返回后做字段校验与分数范围裁剪；异常链路只记 warn 日志、不抛给业务层；简历手机号与邮箱不会发送给模型；总分仍由固定权重计算，避免模型给出自相矛盾的分数。
