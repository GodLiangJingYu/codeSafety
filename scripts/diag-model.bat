@echo off
setlocal enabledelayedexpansion

title Model Connectivity Diagnostic

echo ========================================
echo   Model Connectivity Diagnostic
echo ========================================
echo.

set "BASE_URL=http://127.0.0.1:8000"
set "BACKEND_URL=http://127.0.0.1:8080/api/v1"
set "HEALTH_URL=%BASE_URL%/health"
set "PREDICT_URL=%BASE_URL%/predict"
set "STATUS_URL=%BACKEND_URL%/model/status"

set /a FAIL=0

echo [1/6] Check model files...
if exist "%~dp0..\model\checkpoints\best_model.pth" (
  echo [OK] best_model.pth found
) else (
  echo [FAIL] model\checkpoints\best_model.pth not found
  set /a FAIL+=1
)

if exist "%~dp0..\model\checkpoints\vocab.json" (
  echo [OK] vocab.json found
) else (
  echo [FAIL] model\checkpoints\vocab.json not found
  set /a FAIL+=1
)
echo.

echo [2/6] Check Python environment...
python --version >nul 2>&1
if errorlevel 1 (
  echo [FAIL] Global Python not detected
  set /a FAIL+=1
) else (
  for /f "tokens=*" %%i in ('python --version 2^>^&1') do set "PYVER=%%i"
  echo [OK] !PYVER!
)

if exist "%~dp0..\.venv\Scripts\python.exe" (
  echo [OK] Project venv found: .venv
) else (
  echo [WARN] .venv not found, run scripts\start.bat first
)
echo.

echo [3/6] Check model port 8000...
powershell -NoProfile -Command "if ((Test-NetConnection 127.0.0.1 -Port 8000 -WarningAction SilentlyContinue).TcpTestSucceeded) { exit 0 } else { exit 1 }"
if errorlevel 1 (
  echo [FAIL] 127.0.0.1:8000 is not listening
  set /a FAIL+=1
) else (
  echo [OK] 127.0.0.1:8000 reachable
)
echo.

echo [4/6] Check model health endpoint...
curl -s -m 4 "%HEALTH_URL%" > "%TEMP%\diag_model_health.json" 2>nul
if errorlevel 1 (
  echo [FAIL] Cannot access %HEALTH_URL%
  set /a FAIL+=1
) else (
  type "%TEMP%\diag_model_health.json"
  echo.
)
echo.

echo [5/6] Check model predict endpoint...
curl -s -m 8 -X POST "%PREDICT_URL%" -H "Content-Type: application/json" -d "{\"code\":\"print(1)\"}" > "%TEMP%\diag_model_predict.json" 2>nul
if errorlevel 1 (
  echo [FAIL] Cannot access %PREDICT_URL%
  set /a FAIL+=1
) else (
  type "%TEMP%\diag_model_predict.json"
  echo.
)
echo.

echo [6/6] Check backend model status endpoint...
powershell -NoProfile -Command "if ((Test-NetConnection 127.0.0.1 -Port 8080 -WarningAction SilentlyContinue).TcpTestSucceeded) { exit 0 } else { exit 1 }"
if errorlevel 1 (
  echo [WARN] 127.0.0.1:8080 not listening, skip backend joint check
) else (
  curl -s -m 6 "%STATUS_URL%" > "%TEMP%\diag_backend_status.json" 2>nul
  if errorlevel 1 (
    echo [FAIL] Cannot access %STATUS_URL%
    set /a FAIL+=1
  ) else (
    type "%TEMP%\diag_backend_status.json"
    echo.
  )
)
echo.

echo ========================================
if %FAIL% EQU 0 (
  echo Diagnostic Result: PASS
  echo Model connectivity main path is available.
) else (
  echo Diagnostic Result: FAIL ^(%FAIL% item^)
  echo Suggestions:
  echo 1^) Run scripts\start.bat
  echo 2^) Check if Python model API window crashed
  echo 3^) Re-run this diagnostic script
)
echo ========================================

del "%TEMP%\diag_model_health.json" >nul 2>&1
del "%TEMP%\diag_model_predict.json" >nul 2>&1
del "%TEMP%\diag_backend_status.json" >nul 2>&1

echo.
pause
