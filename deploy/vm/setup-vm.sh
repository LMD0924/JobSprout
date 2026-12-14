#!/usr/bin/env bash
# JobSprout 职芽 · VMware 本地虚拟机一键部署脚本
# 适用系统：Ubuntu 22.04 / 24.04 Server（amd64）
# 用法：
#   bash setup-vm.sh                       # 自动查找 VMware 共享文件夹中的项目
#   bash setup-vm.sh /path/to/JobSprout    # 显式指定项目根目录
#   DOCKER_MIRROR=https://你的加速地址 bash setup-vm.sh   # 可选：配置镜像加速
set -euo pipefail

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; NC='\033[0m'
log()  { printf "${GREEN}[OK]${NC} %s\n" "$1"; }
warn() { printf "${YELLOW}[WARN]${NC} %s\n" "$1"; }
die()  { printf "${RED}[ERROR]${NC} %s\n" "$1" >&2; exit 1; }

# ---------- 0. 运行环境检查 ----------
[ "$(id -u)" -ne 0 ] || die "请用普通用户运行本脚本（脚本内部会自动使用 sudo），不要直接 su/root。"
command -v curl >/dev/null 2>&1 || { warn "curl 未安装，正在安装..."; sudo apt-get update -qq && sudo apt-get install -y -qq curl; }

# ---------- 1. 定位项目源码 ----------
SRC="${1:-}"
if [ -z "$SRC" ]; then
  for candidate in /mnt/hgfs/JobSprout /mnt/hgfs/jobsprout /media/sf_JobSprout; do
    if [ -d "$candidate" ]; then SRC="$candidate"; break; fi
  done
fi
[ -n "$SRC" ] || die "未找到项目目录。请安装 open-vm-tools 启用共享文件夹，或执行：bash setup-vm.sh /你的/项目/路径"
[ -f "$SRC/docker-compose.yml" ] || die "$SRC 下没有 docker-compose.yml，不是正确的项目根目录。"
log "找到项目源码：$SRC"

# ---------- 2. 安装 Docker 与 Compose 插件 ----------
if command -v docker >/dev/null 2>&1; then
  log "Docker 已安装，跳过安装步骤"
else
  warn "正在安装 Docker（首次需要联网，约 1-3 分钟）..."
  curl -fsSL https://get.docker.com | sudo sh
  log "Docker 安装完成"
fi
sudo usermod -aG docker "$USER" 2>/dev/null || true

# 用当前用户能跑就直接用，否则全程 sudo（避免还要重新登录）
if docker info >/dev/null 2>&1; then
  DOCKER=(docker)
else
  DOCKER=(sudo docker)
fi
"${DOCKER[@]}" compose version >/dev/null 2>&1 || die "Docker Compose 插件缺失，请执行：sudo apt-get install -y docker-compose-plugin"

# 可选镜像加速：只有显式传入 DOCKER_MIRROR 才写入，避免写死失效地址
if [ -n "${DOCKER_MIRROR:-}" ]; then
  sudo mkdir -p /etc/docker
  printf '{"registry-mirrors":["%s"]}\n' "$DOCKER_MIRROR" | sudo tee /etc/docker/daemon.json >/dev/null
  sudo systemctl restart docker
  log "已配置镜像加速：$DOCKER_MIRROR"
fi

# ---------- 3. 导入项目到虚拟机本地磁盘 ----------
# 注意：不要直接在共享文件夹里构建，性能差且权限易出问题
DEST="$HOME/JobSprout"
if [ -f "$DEST/docker-compose.yml" ]; then
  warn "目标目录 $DEST 已存在，将同步源码（数据库卷不受影响）"
  cp -a "$SRC/." "$DEST/"
else
  cp -a "$SRC" "$DEST"
fi
cd "$DEST"
log "项目已就位：$DEST"

# ---------- 4. 准备环境变量 ----------
if [ ! -f .env ]; then
  cp deploy/.env.example .env
  log "已生成 .env（本地验收可保持默认，公网部署请修改 JWT_SECRET）"
else
  log "沿用已有 .env"
fi

# ---------- 5. 构建并启动 ----------
warn "首次构建需要拉取镜像并下载 Maven / npm 依赖，预计 10-20 分钟，请耐心等待..."
"${DOCKER[@]}" compose --env-file .env up -d --build

# ---------- 6. 自检 ----------
log "等待前端就绪（最多 3 分钟）..."
WEB_OK=0
for i in $(seq 1 36); do
  code=$(curl -s -m 3 -o /dev/null -w '%{http_code}' http://127.0.0.1/ 2>/dev/null || true)
  if [ "$code" = "200" ]; then WEB_OK=1; break; fi
  sleep 5
done
[ "$WEB_OK" -eq 1 ] && log "前端已就绪" || warn "前端尚未就绪，请查看日志：docker compose logs web"

GW_CODE=$(curl -s -m 5 -o /dev/null -w '%{http_code}' http://127.0.0.1:8500/api/auth/me 2>/dev/null || true)
[ "$GW_CODE" != "000" ] && log "网关已响应（HTTP $GW_CODE，401 属正常未登录状态）" || warn "网关未响应，请查看日志：docker compose logs gateway"

VM_IP=$(hostname -I 2>/dev/null | awk '{print $1}')
printf "\n${GREEN}========== 部署完成 ==========${NC}\n"
printf "虚拟机 IP：%s\n" "$VM_IP"
printf "前端页面：http://%s/\n" "$VM_IP"
printf "网关 API：http://%s:8500/api/\n" "$VM_IP"
printf "Nacos：   http://%s:8848/nacos\n" "$VM_IP"
printf "演示账号：见项目根目录《功能演示手册.html》\n\n"
printf "常用命令（在 %s 下执行）：\n" "$DEST"
printf "  docker compose ps                 # 查看服务状态\n"
printf "  docker compose logs -f gateway    # 跟踪网关日志\n"
printf "  docker compose restart <服务名>    # 重启单个服务\n"
printf "  docker compose down               # 停止（数据保留）\n"
