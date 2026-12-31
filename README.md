# 知沐 CertMuse｜课程验收指南

张凯迪 · 24211880218 · Web 应用开发结课作业

知沐是软考学习平台。管理端维护考纲、知识点和题库，学员端根据学习目标做首次诊断、看报告和复习错题。

## 目录结构

| 目录 | 内容 |
| --- | --- |
| `front/` | 前端源码：`admin` 管理端、`student` 学员端 |
| `backend/` | 后端源码：Spring Boot 多模块工程、数据库 SQL（`backend/sql`） |
| `test/` | 测试：`test/e2e` 页面用例清单与端到端脚本 |
| `docker/` | 启动用的 Compose、Dockerfile 与数据库初始化脚本 |
| `start.bat` | 一键构建并启动 |

## 启动与登录

1. 在 Windows 上安装并打开 **Docker Desktop**，使用 Linux 容器。打开 `CertMuse最终代码` 文件夹（建议放在较短的路径，例如 `D:\CertMuse最终代码`），确认其中直接可见 `start.bat`。
2. 双击 **`start.bat`**。首次启动需要联网下载镜像和依赖。脚本会构建前后端、初始化 PostgreSQL、执行数据库迁移，待服务就绪后自动打开浏览器。
3. 使用下表进入对应端。若登录页显示验证码，输入页面上的验证码。

| 入口 | 地址 | 用户名 | 密码 |
| --- | --- | --- | --- |
| 管理端 | [http://localhost:3000/login](http://localhost:3000/login) | `admin` | `CertMuse2026!` |
| 学员端 | [http://localhost:3000/learning](http://localhost:3000/learning) | `coursestudent` | `CertMuse2026!` |

账号和 10 道原创演示题在**空数据库首次启动**时初始化。已运行过 CertMuse 的机器沿用原数据库和原密码。如需在同一台机器上做全新验收，可在 PowerShell 中为本次运行指定新项目名并选用独立端口，见下方“启动排查”。

## 三步验收

1. **管理端看数据。** 登录后打开「内容中心 → 考纲管理」或「题目管理」，查看“Web 应用开发课程演示”关联的考纲、科目和题目。初始数据包含综合知识、案例分析和论文三个科目，以及一套已发布的 10 题首次诊断卷。
2. **学员端做诊断。** 退出管理端，或用另一个浏览器登录学员端。选择“Web 应用开发课程演示”，按页面设置学习目标，进入“首次诊断”。答完后交卷，查看报告中的题量、正确率及对、错、未答数。若想复核本地样例，答对 8 道、答错 1 道、留空 1 道，报告应显示 10 题、80% 正确率。
3. **回看完整演示。** 随包的《24211880218张凯迪-Web应用开发全流程演示.mp4》为静音录屏。录屏展示的是项目演示库，含 50 题案例及教材、历年试题。提交包自带的 10 道原创题用于复验核心流程。

## 代码定位

| 老师想查看 | 入口 |
| --- | --- |
| 学员端页面及路由 | `front/student/src/views/student`、`front/student/src/router/student.ts` |
| 管理端页面 | `front/admin/src/views/certmuse` |
| Spring Boot 入口 | `backend/ruoyi-admin/src/main/java/org/dromara/DromaraApplication.java` |
| 首诊与报告逻辑 | `backend/ruoyi-modules/ruoyi-certmuse` 中的 `DiagnosticController`、`DiagnosticServiceImpl`、`DiagnosticResultDispatcher` |
| 数据库初始化 SQL | `backend/sql/certmuse` |
| 课程示例数据 | `docker/postgres/course-demo.sql` |
| Compose 部署配置 | `docker/compose.yml` |
| 页面用例清单 | `test/e2e/page-manifest.json` |

## 测试

| 层级 | 位置 | 运行方式 |
| --- | --- | --- |
| 前端单元测试（Vitest） | `front/admin/src`、`front/student/src` 下的 `*.spec.ts` | 在 `front/admin`、`front/student` 分别执行 `pnpm test:unit` |
| 后端单元测试（JUnit） | `backend` 各模块的 `src/test` | 在 `backend` 执行 `mvn test` |
| 端到端用例清单 | `test/e2e` | 在根目录执行 `node test/e2e/validate-manifest.mjs` 和 `node test/e2e/validate-placeholders.mjs` |

## 启动排查

- Docker Desktop 就绪后重试。首次构建失败时看窗口中最先出现的错误。需要查容器状态时，在 `docker` 目录执行 `docker compose ps -a` 和 `docker compose logs --tail 80`。
- 如端口被占用，在首次启动生成的 `docker/.env` 中修改相应的 `*_PORT` 后重试。若调整了 `FRONTEND_PORT`，两个入口都使用新端口。
- 验收完毕可在 `docker` 目录执行 `docker compose stop`，下次启动可继续使用已有演示进度。若已有 CertMuse 服务或数据库，可在 `docker/.env` 中使用新的 `COMPOSE_PROJECT_NAME` 及一组空闲端口，再启动本课程版。

基础框架为 RuoYi-Vue-Plus 与 plus-ui，许可证在工程目录内。
