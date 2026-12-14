# VMware 本地虚拟机部署指南（零成本 · 本地验收）

这套方案把你的电脑当成"服务器"用：**在 VMware 里开一台 Ubuntu 虚拟机，用 Docker Compose 跑起整套 JobSprout**。
适合毕设本地验收、熟悉部署流程、给论文攒素材；不需要买服务器，也不需要公网 IP。

> 边界：虚拟机IP只在你的电脑网络上有效，老师在外面访问不到；电脑关机站点即停止。
> 如果最终需要"随时能点开的链接"，请回到 `deploy/DEPLOY.md` 的云主机方案，编排文件完全相同，迁移只需复制项目。

---

## 一、创建虚拟机（约 10 分钟）

### 1. 准备软件与镜像

- VMware Workstation 17 Player（个人免费）：<https://www.vmware.com/products/workstation-player.html>
- Ubuntu 22.04 Server LTS 镜像（选 amd64 / x86_64）：<https://ubuntu.com/download/server>

> 选 Server 版而非 Desktop：无图形界面，省 1~2G 内存，跑服务更稳。

### 2. 新建虚拟机参数（照填即可）

| 配置项 | 建议值 | 说明 |
|---|---|---|
| 处理器 | 4 核 | 最少 2 核，低于此构建会很慢 |
| 内存 | 4096 MB（最好 6144 MB） | 10 个进程，4G 是下限 |
| 磁盘 | 40 GB（选"拆分为多个文件"） | 镜像 + Maven 依赖较占空间 |
| 网络 | **NAT** | 虚拟机能上网、宿主机能访问它；且不会和 Windows 已占用端口冲突 |
| 共享文件夹 | 指向你本机的项目目录 | 用于把项目传进虚拟机 |

安装系统时记得勾选 **Install OpenSSH server**（备用传输方式）；其余保持默认。

### 3. 安装 VMware Tools（让共享文件夹生效）

系统装完重启后，在虚拟机里执行：

```bash
sudo apt-get update
sudo apt-get install -y open-vm-tools
sudo reboot
```

重启后确认能看到项目（把 `<项目目录名>` 换成你 Windows 上共享的文件夹名）：

```bash
ls /mnt/hgfs/<项目目录名>/docker-compose.yml
```

> 如果 `/mnt/hgfs` 为空：VMware 菜单 → 虚拟机设置 → 选项 → 共享文件夹 → 勾选"启用共享文件夹"并添加 Windows 目录，然后 `sudo reboot`。

---

## 二、一键部署（一条命令）

把脚本位置换成你实际的共享目录名后执行：

```bash
cd ~/ && bash /mnt/hgfs/<项目目录名>/deploy/vm/setup-vm.sh
```

脚本会自动完成：

1. 安装 Docker 与 Compose 插件（已装则跳过）
2. 把项目从共享文件夹复制到虚拟机本地磁盘 `~/JobSprout`（**不在共享目录里构建**，性能和权限都更稳）
3. 生成 `.env` 环境变量文件
4. 拉取镜像并构建 8 个后端服务 + 前端
5. 启动全部 11 个容器，做健康自检并输出访问地址

**国内拉取镜像慢时**，可选配加速器（地址请用自己的服务商提供的，不要写网上随便找的失效地址）：

```bash
DOCKER_MIRROR=https://你的加速地址 bash /mnt/hgfs/<项目目录名>/deploy/vm/setup-vm.sh
```

首次构建 10~20 分钟属正常（8 个服务逐个走 Maven 编译，前端走 npm build）。
脚本最后会打印虚拟机 IP 和访问地址，记下来。

---

## 三、从 Windows 访问

在浏览器打开脚本输出的 IP：

| 入口 | 地址 |
|---|---|
| 前端登录页 | `http://<虚拟机IP>/` |
| 网关 API | `http://<虚拟机IP>:8500/api/` |
| Nacos 控制台 | `http://<虚拟机IP>:8848/nacos`（鉴权关闭，直接进） |

**查 IP 的命令**（每次虚拟机重启后 IP 可能变）：

```bash
hostname -I
```

> NAT 模式下虚拟机 IP 形如 `192.168.xx.xx`。宿主机（你的 Windows）可以直接访问它，但局域网其他设备不行——这是 NAT 的预期行为。
> 想固定 IP：VMware 菜单 → 编辑 → 虚拟网络编辑器 → 选 VMnet8 (NAT) → 关闭 DHCP 并在"NAT 设置"里指定网关，然后在 Ubuntu 里配静态地址。毕设演示不固定也没关系，每次查一下即可。

演示账号与口令请查阅项目根目录《功能演示手册.html》的「准备」章节，本文档不重复列出。

---

## 四、毕设验收清单（照着勾）

部署完成后按这个顺序走一遍，既能验证系统，也能顺手录屏/截图当论文素材：

| # | 操作 | 预期结果 | 对应论文点 |
|---|---|---|---|
| 1 | `docker compose ps` | 11 个服务全部 Up，MySQL/Nacos 为 healthy | 容器编排与健康检查 |
| 2 | 打开 `http://<IP>/` | 出现登录页，样式完整 | 前后端分离部署 |
| 3 | 用演示学生账号登录 | 跳转到学生首页，菜单完整 | JWT 鉴权与角色分流 |
| 4 | 数据驾驶舱 | 漏斗图、趋势图有真实数据 | ECharts 数据可视化 |
| 5 | AI 模拟面试 → 开始 → 答题 → 提交 | 生成 6 道题与评分报告 | 智能面试与结构化输出 |
| 6 | 简历诊断 | 六维度雷达与文字建议 | 多维度评估模型 |
| 7 | 聊天页发 emoji、传 PDF、发语音 | 消息正常，刷新后仍在 | WebSocket 实时通信 + 文件存储 |
| 8 | 换演示企业账号发 Offer，学生端接受 | 状态由待接受变为已接受 | 业务状态机与跨服务调用 |
| 9 | 管理端审核列表 | 可看到待审数据并操作 | 权限隔离与审计 |
| 10 | `sudo reboot` 虚拟机后重新访问 | 数据仍在，容器自动恢复 | 数据卷持久化与 restart 策略 |

第 5、6 项若日志出现"已降级为规则引擎"，说明未配置 `DEEPSEEK_API_KEY`，功能仍可用；配置方法见 `README.md` 的 AI 能力章节。

---

## 五、论文里可以写的部署设计点

这套方案不只"能用"，技术描述也撑得住：

- **微服务容器化**：8 个 Spring Boot 服务各自独立镜像，多阶段构建减小体积，支持 amd64 / arm64
- **声明式编排**：`docker-compose.yml` 统一声明服务、网络、卷与环境变量，一条命令完成全栈启停
- **依赖顺序保障**：`depends_on + healthcheck`，MySQL/Nacos 就绪后才启动业务服务，避免启动竞态
- **配置外部化**：数据库、Nacos、JWT、大模型 key 全部通过环境变量注入，同一镜像可用于本地与云环境
- **数据持久化**：数据库、Nacos、上传文件分别使用独立卷，`down` 不丢数据，`down -v` 可彻底重置
- **虚拟化验证环境**：在 VMware Ubuntu 虚拟机中完成部署验证，环境隔离、可快照回退

---

## 六、常见问题

**Q：脚本报 `未找到项目目录`**
共享文件夹没生效。按第一节第 3 步检查 `/mnt/hgfs`，或直接显式传路径：`bash setup-vm.sh /你的路径/JobSprout`。

**Q：构建时 Maven 依赖下载失败 / 超时**
网络问题。配置 `DOCKER_MIRROR` 后重跑；或先在做好的宿主机上 `mvn package`，把各模块 `target/*.jar` 一起带进虚拟机（Dockerfile 仍会编译，但可先确认网络）。

**Q：内存不足，某些服务反复 Restarting**
给虚拟机加到 6G。`docker compose logs --tail=100 <服务名>` 看具体报错，OOM 会打印 `Killed`。

**Q：前端能开但接口 502**
`docker compose logs web` 看 Nginx 日志，确认 `job-sprout-web/nginx.conf` 里 `proxy_pass http://gateway:8500` 与服务名一致。

**Q：改了代码后怎么更新**
把改动同步到 `~/JobSprout`，然后只重建对应服务：
```bash
cd ~/JobSprout
docker compose up -d --build interview    # 示例：只重建面试服务
```

**Q：想彻底重来**
```bash
docker compose down -v
docker compose --env-file .env up -d --build
```
注意 `-v` 会清空数据库和上传文件。
