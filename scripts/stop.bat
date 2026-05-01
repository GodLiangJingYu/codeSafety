@echo off
chcp 65001 >nul
title 停止后端服务

echo ========================================
echo   停止后端服务
echo ========================================
echo.

echo 正在查找并停止 Java 进程（Spring Boot）...
echo.

:: 查找 Spring Boot 进程
for /f "tokens=2" %%i in ('tasklist ^| findstr /i "java.exe"') do (
    echo 发现 Java 进程: %%i
    taskkill /F /PID %%i >nul 2>&1
    if not errorlevel 1 (
        echo [√] 成功停止进程 %%i
    )
)

echo.
echo ========================================
echo   已停止所有 Java 进程
echo ========================================
echo.
pause
