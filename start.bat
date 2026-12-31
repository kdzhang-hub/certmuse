@echo off
chcp 65001 >nul
setlocal EnableExtensions

rem CertMuse one-click startup for Windows + Docker Desktop.
rem Double-click to build and start all services, then open the browser.
rem Set CERTMUSE_NO_PAUSE=1 to skip the final pause; CERTMUSE_NO_BROWSER=1 to skip opening the browser.

cd /d "%~dp0"

echo ============================================================
echo   知沐 CertMuse 一键启动
echo ============================================================
echo.

where docker >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到 docker 命令，请先安装并启动 Docker Desktop。
    goto :failed
)
docker info >nul 2>&1
if errorlevel 1 (
    echo [错误] Docker 引擎尚未就绪，请先打开 Docker Desktop 并等待其启动完成。
    goto :failed
)

set "COMPOSE_DIR=%~dp0docker"
if not exist "%COMPOSE_DIR%\compose.yml" (
    echo [错误] 未找到 docker\compose.yml，请确认 CertMuse 文件夹完整。
    goto :failed
)
if not exist "%COMPOSE_DIR%\.env" (
    copy /Y "%COMPOSE_DIR%\.env.example" "%COMPOSE_DIR%\.env" >nul
    if errorlevel 1 (
        echo [错误] 无法生成 docker\.env 配置文件。
        goto :failed
    )
)

set "FRONTEND_PORT=3000"
for /f "usebackq tokens=1,* delims==" %%A in ("%COMPOSE_DIR%\.env") do if /i "%%A"=="FRONTEND_PORT" set "FRONTEND_PORT=%%B"

docker image inspect certmuse-postgres:latest certmuse-backend:latest certmuse-frontend:latest >nul 2>&1
if errorlevel 1 (
    echo [1/2] 首次运行：正在构建镜像并启动服务，需要几分钟，请耐心等待...
    echo.
    docker compose --project-directory "%COMPOSE_DIR%" -f "%COMPOSE_DIR%\compose.yml" up -d --build --wait --wait-timeout 900
) else (
    echo [1/2] 正在启动服务...
    echo.
    docker compose --project-directory "%COMPOSE_DIR%" -f "%COMPOSE_DIR%\compose.yml" up -d --wait --wait-timeout 900
)
if errorlevel 1 (
    echo.
    echo [错误] 服务启动失败。可在 docker 目录执行以下命令查看原因：
    echo     docker compose ps -a
    echo     docker compose logs --tail 80 backend
    goto :failed
)

set "APP_URL=http://localhost:%FRONTEND_PORT%/"
echo.
echo [2/2] 服务已就绪，访问地址：%APP_URL%
if not defined CERTMUSE_NO_BROWSER start "" "%APP_URL%"
echo.
echo 管理端：%APP_URL%login       用户名 admin          密码 CertMuse2026!
echo 学员端：%APP_URL%learning    用户名 coursestudent  密码 CertMuse2026!
echo.
echo 停止服务：进入 docker 目录执行 docker compose stop
if not defined CERTMUSE_NO_PAUSE pause
exit /b 0

:failed
echo.
if not defined CERTMUSE_NO_PAUSE pause
exit /b 1
