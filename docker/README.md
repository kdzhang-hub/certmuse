# CertMuse 启动配置

本目录是 `start.bat` 使用的 Docker 配置，一般不需要手动修改。

| 文件 | 用途 |
| --- | --- |
| `compose.yml` | PostgreSQL、Redis、MinIO、后端、前端及初始化任务 |
| `backend.Dockerfile` / `frontend.Dockerfile` / `postgres.Dockerfile` | 镜像构建文件 |
| `nginx.conf`、`stale-chunk-reload.js` | 前端 Nginx 配置与资源热更新脚本 |
| `postgres/course-demo.sql` | 空数据库首次启动时写入的课程演示数据 |
| `postgres/init.sh` | 空数据库首次启动时的建表、迁移与演示数据初始化 |
| `.env.example` | 配置模板，首次运行 start.bat 时自动复制为 `.env` |

## 常用命令（先在本目录打开终端）

    docker compose ps -a
    docker compose logs --tail 80 backend
    docker compose stop
    docker compose down -v     # 谨慎：删除本地数据库、Redis 与 MinIO 的数据卷
