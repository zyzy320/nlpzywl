# Compserve Docker 覆盖部署

这套部署文件用于把当前仓库版本覆盖到 Linux 服务器上的旧版 `compserve`。

## 目录说明

- `Dockerfile.backend`: 后端多阶段构建，使用 Java 17 运行 `compserve-admin`
- `Dockerfile.frontend`: 前端多阶段构建，Vite 打包后由 Nginx 提供静态资源
- `nginx.conf`: 前端静态资源与 `/prod-api` 反向代理
- `docker-compose.yml`: 覆盖部署入口
- `.env.example`: 服务器上的环境变量模板

## 覆盖升级前核查

先在服务器上确认旧版部署形态，避免把现网入口停错。

```bash
hostname
pwd
docker ps -a --format "table {{.Names}}\t{{.Image}}\t{{.Ports}}\t{{.Status}}"
docker images --format "table {{.Repository}}\t{{.Tag}}\t{{.ID}}\t{{.CreatedSince}}"
docker compose version || docker-compose --version
ss -lntp | grep ':80 '
find /opt -maxdepth 3 \( -name 'docker-compose.yml' -o -name 'compose.yml' \) 2>/dev/null
find /opt -maxdepth 4 -type d \( -name 'uploadPath' -o -name 'logs' \) 2>/dev/null
```

## 数据库备份

上线前至少做一次逻辑备份。

```bash
mkdir -p /opt/compserve/backup
mysqldump -h 117.72.79.75 -P 3306 -u root -p compserve > /opt/compserve/backup/compserve-$(date +%F-%H%M%S).sql
```

## SQL 检查

这次改动依赖 `competition_review_assignment` 表。上线前确认它存在：

```sql
SHOW TABLES LIKE 'competition_review_assignment';
```

如果不存在，先执行：

- `sql/competition_review_assignment.sql`

## 服务器目录建议

```bash
mkdir -p /opt/compserve/app
mkdir -p /opt/compserve/uploadPath
mkdir -p /opt/compserve/logs
```

把仓库代码传到服务器，例如：

```bash
scp -r /your/local/compserve root@117.72.113.94:/opt/compserve/app/
```

## 环境变量文件

进入服务器项目目录后，复制模板：

```bash
cd /opt/compserve/app/compserve/deploy/docker
cp .env.example .env
```

然后填写至少这些值：

- `DB_PASSWORD`
- `ZYWL_MINIO_SECRET_KEY`

必要时确认：

- `MINIO_ENDPOINT`
- `ONLYOFFICE_URL`
- `BACKEND_UPLOAD_DIR`
- `BACKEND_LOG_DIR`

## 覆盖升级命令

先备份旧 compose：

```bash
cp docker-compose.yml docker-compose.yml.bak.$(date +%F-%H%M%S) 2>/dev/null || true
```

再执行构建与启动：

```bash
docker compose --env-file .env -f docker-compose.yml build
docker compose --env-file .env -f docker-compose.yml down
docker compose --env-file .env -f docker-compose.yml up -d
```

如果服务器只有旧版 `docker-compose`：

```bash
docker-compose --env-file .env -f docker-compose.yml build
docker-compose --env-file .env -f docker-compose.yml down
docker-compose --env-file .env -f docker-compose.yml up -d
```

## 启动后检查

```bash
docker compose --env-file .env -f docker-compose.yml ps
docker compose --env-file .env -f docker-compose.yml logs -f --tail=200 compserve-admin
docker compose --env-file .env -f docker-compose.yml logs -f --tail=200 compserve-ui
curl -I http://127.0.0.1/
curl -I http://127.0.0.1/prod-api/v3/api-docs
```

浏览器访问：

```text
http://117.72.113.94
```

## 重点回归

1. 登录
2. 管理员赛事详情
3. 评审老师池
4. 教师赋权
5. 教师评审管理
6. 上传 / 文件访问

## 回滚

如果新版本启动失败：

1. 停掉新容器
2. 用旧 compose / 旧镜像重新拉起
3. 不回滚数据库数据，除非确认本次执行过破坏性 SQL

示例：

```bash
docker compose --env-file .env -f docker-compose.yml down
# 切回旧目录或旧 compose 文件
docker compose -f /path/to/old/docker-compose.yml up -d
```

## 说明

- 当前方案不容器化 MySQL 与 MinIO，继续使用外部依赖
- 当前方案先按 `IP + HTTP` 跑通
- 若后续要接域名和 HTTPS，可在这个 Nginx 方案上继续扩展
