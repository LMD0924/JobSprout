# JobSprout 部署指南

本目录提供一套 Docker Compose 编排，可把 **MySQL + Nacos + 8 个后端服务 + Nginx 前端** 一次性拉起。
本地开发机、VMware 虚拟机和云服务器都适用，镜像同时支持 amd64 与 arm64。

## 选择路线

| 路线 | 适用场景 | 成本 | 文档 |
|---|---|---|---|
| VMware 本地虚拟机 | 毕设本地验收、熟悉部署、写论文素材 | 0 | [deploy/vm/VMWARE.md](vm/VMWARE.md) |
| 本机 Docker | 电脑已装好 Docker Desktop | 0 | 见下方「本地一键启动」 |
| 云主机长期在线 | 需要给老师一个公网链接 | 免费 ARM 机或有偿主机 | 见下方「部署到云服务器」 |

三套路线共用同一份 `docker-compose.yml`，迁移只需复制项目、重新 `up -d --build`。
注意：虚拟机与本机 Docker 都要求电脑开机；只有云主机能提供 7×24 在线的链接。

---

## 一、前置准备

### 本地
- Docker 24+ 且已安装 Compose 插件（`docker compose version` 有输出）
- 首次构建需要联网拉取基础镜像并下载 Maven/npm 依赖

### 云服务器（零成本方案）
目前唯一能长期免费跑起这套 11 个进程的是 **Oracle Cloud Always Free ARM 实例**：

- 规格：4 OCPU / 24 GB 内存（免费永久），足够本项目使用
- 申请地址：<https://www.oracle.com/cloud/free/>
- 选择区域时挑有 `Ampere A1` 库存的地区（如 `US East (Ashburn)`、`UK South`）
- 创建时选择 **ARM 形状** `VM.Standard.A1.Flex`，勾选 Always Free 资格
- 系统选 Ubuntu 22.04 ARM64
- 安全组（Ingress 规则）放行端口：`80`、`443`、`8500`（可按需）、`8848`（可按需）
- 注册需绑定信用卡做身份验证，但 Always Free 资源不扣费

> 若申请不到 ARM 库存，可换用按量付费的任意云主机（阿里云/腾讯云轻量约 ¥10–24/月起），本编排无需改动。

在服务器上安装 Docker（Ubuntu ARM）：

```bash
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER
# 重新登录后验证
docker compose version
```

---

## 二、本地一键启动

```bash
# 1. 准备环境变量
cp deploy/.env.example .env
#   按需修改 .env（公网部署务必改 JWT_SECRET）

# 2. 构建并启动全部服务
docker compose --env-file .env up -d --build

# 3. 查看状态（全部 Up / healthy 即可）
docker compose ps

# 4. 查看日志
docker compose logs -f gateway
```

启动后访问：

| 入口 | 地址 |
|---|---|
| 前端页面 | <http://localhost/> |
| 网关 API | <http://localhost:8500/api/...> |
| Nacos 控制台 | <http://localhost:8848/nacos>（鉴权关闭，直接进） |
| MySQL | localhost:3306，root / 密码见 `.env` |

首次启动 `mysql` 容器会自动执行 `init.sql`（内含 `DROP DATABASE`，**仅在数据卷为空时执行一次**），
因此后续 `up/down/restart` 不会丢数据。

---

## 三、部署到云服务器

```bash
# 1. 上传项目（在本地执行，替换为你的服务器 IP）
scp -r JobSprout ubuntu@<服务器IP>:~/

# 2. SSH 登录后启动
ssh ubuntu@<服务器IP>
cd ~/JobSprout
cp deploy/.env.example .env
nano .env          # 修改 JWT_SECRET、可选填 DEEPSEEK_API_KEY
docker compose --env-file .env up -d --build

# 3. 放行防火墙（Oracle 除安全组外，系统内通常无需额外操作）
#    若装了 ufw：
sudo ufw allow 80/tcp
```

然后浏览器打开 `http://<服务器IP>/` 即可看到登录页。演示账号见根目录《功能演示手册.html》。

**健康检查**：

```bash
curl http://<服务器IP>/api/auth/me     # 有 JSON 响应即网关正常
docker compose ps                       # 所有服务状态为 Up
```

---

## 四、配置说明

所有可变项集中在项目根目录 `.env`（模板为 `deploy/.env.example`）：

| 变量 | 默认值 | 说明 |
|---|---|---|
| `MYSQL_PASSWORD` | 0924 | 数据库 root 密码 |
| `JWT_SECRET` | 见模板 | **公网部署必须修改**，否则有伪造 token 风险 |
| `WEB_EXTERNAL_PORT` | 80 | 前端对外端口 |
| `GATEWAY_EXTERNAL_PORT` | 8500 | 网关对外端口 |
| `VITE_API_BASE_URL` | /api | 前端 API 基址，同域部署保持默认 |
| `DEEPSEEK_API_KEY` | 空 | 留空走本地规则引擎，填写后启用大模型 |

服务间通过 Compose 网络用服务名互连（如 `mysql`、`nacos`），无需改代码。
各服务 `application.yml` 中的 `MYSQL_HOST`、`NACOS_SERVER` 等均已支持环境变量覆盖，且保留本地默认值
（`127.0.0.1`），因此**原来的本地 `java -jar` 启动方式不受影响**。

---

## 五、数据与持久化

| 数据 | 存放位置 | 说明 |
|---|---|---|
| 数据库 | Docker 卷 `mysql-data` | `docker compose down` 不丢；`down -v` 会清空 |
| Nacos 配置/日志 | 卷 `nacos-data` / `nacos-logs` | 本方案 Nacos 仅做服务发现 |
| 上传文件 | 卷 `uploads`（挂载到 user 容器 `/uploads`） | 图片 / PDF / 语音，重启不丢 |

**备份数据库**：

```bash
docker compose exec mysql mysqldump -uroot -p${MYSQL_PASSWORD} job_sprout > backup.sql
```

**彻底重置**（危险，清空所有数据）：

```bash
docker compose down -v
docker compose --env-file .env up -d --build
```

---

## 六、常见问题

**Q：某个服务起不来 / 一直 Restarting**
先看日志：`docker compose logs --tail=100 <服务名>`。
常见原因是 MySQL 或 Nacos 未就绪——编排已配置 `depends_on + healthcheck`，一般是首次构建慢，等 1–2 分钟。

**Q：前端能打开但接口全是 404 / 502**
检查 Nginx 日志：`docker compose logs web`。确认 `job-sprout-web/nginx.conf` 中 `proxy_pass http://gateway:8500` 与服务名一致。

**Q：WebSocket 连不上**
Nginx 配置已带 `Upgrade` / `Connection` 头与 3600s 超时。若前面还有云厂商 LB，需确认其支持 WebSocket 透传。

**Q：Nacos 控制台打不开**
本方案 Nacos 仅做服务发现，控制台非必需。端口映射由 `NACOS_EXTERNAL_PORT` 控制，安全组未放行时外网访问不到属正常。

**Q：Oracle ARM 机器构建很慢**
首次构建 8 个服务会逐个走 Maven 编译，ARM 上约需 10–20 分钟。后续改动单个服务只重建该镜像，会快很多。

**Q：想换成国内云主机**
无需改编排。把项目传上去、`cp deploy/.env.example .env`、改 JWT_SECRET、`docker compose up -d --build` 即可。
