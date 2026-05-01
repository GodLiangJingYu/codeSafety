@echo off
chcp 65001 >nul
title 代码漏洞检测平台启动器

echo ========================================
echo   代码漏洞检测平台启动器
echo ========================================
echo.

:: 检查 Java 是否安装
echo [1/5] 检查 Java 环境...
java -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到 Java，请先安装 Java 23 或更高版本
    pause
    exit /b 1
)
echo [√] Java 环境检测成功
echo.

:: 检查 Python 是否安装
echo [2/5] 检查 Python 环境与虚拟环境...
python --version >nul 2>&1
if errorlevel 1 (
    echo [警告] 未检测到全局 Python，模型 API 将无法启动
    echo         请安装 Python。
    echo.
) else (
    echo [√] Python 全局环境检测成功
    
    cd /d "%~dp0.."
    if not exist ".venv\Scripts\python.exe" (
        echo 正在创建虚拟环境 .venv ...
        python -m venv .venv
    )
    
    echo 检查并安装 Python 依赖...
    call .venv\Scripts\activate.bat
    pip install -r model/requirements.txt
    
    echo.
    :: 启动 Python 模型 API
    echo [2/5] 启动 Python 模型 API...
    echo 模型 API 将在 http://127.0.0.1:8000 运行
    start "Python 模型 API (Port 8000)" cmd /k "title Python 模型 API (Port 8000) && cd /d "%~dp0..\model" && ..\.venv\Scripts\python.exe app.py"
    timeout /t 5 /nobreak >nul
)

:: 进入后端目录
cd /d "%~dp0..\backend_ljy"
if not exist "pom.xml" (
    echo [错误] 找不到后端项目文件
    pause
    exit /b 1
)

:: 启动后端服务
echo [3/5] 启动后端服务...
echo 后端将在 http://localhost:8080 运行
echo 请等待后端启动完成（约 10-30 秒）...
echo.
start "后端服务 - 代码漏洞检测" cmd /k "title 后端服务 (Port 8080) && cd /d "%~dp0..\backend_ljy" && mvnw.cmd spring-boot:run"

:: 等待后端启动
echo [4/5] 等待后端服务启动...
timeout /t 15 /nobreak >nul

:: 检查后端是否启动成功
:check_backend
echo 正在检查后端服务状态...
curl -s http://localhost:8080/api/v1/health >nul 2>&1
if errorlevel 1 (
    echo 后端尚未就绪，继续等待...
    timeout /t 3 /nobreak >nul
    goto check_backend
)
echo [√] 后端服务启动成功
echo.

:: 打开前端页面
echo [5/5] 打开前端页面...
cd /d "%~dp0..\front"
start "" "index.html"
echo [√] 前端页面已打开
echo.

echo ========================================
echo   启动完成！
echo ========================================
echo.
echo 模型 API:  http://127.0.0.1:8000
echo 后端服务:  http://localhost:8080/api/v1
echo Swagger 文档: http://localhost:8080/api/v1/swagger-ui.html
echo H2 控制台: http://localhost:8080/api/v1/h2-console
echo.
echo 关闭此窗口不会停止服务
echo 如需停止后端，请关闭对应的窗口
echo.
pause
