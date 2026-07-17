@echo off
setlocal

set "PROJECT_ROOT=%~dp0.."
set "BACKEND_DIR=%PROJECT_ROOT%\backend\mjav-api"
set "FRONTEND_DIR=%PROJECT_ROOT%\frontend\mjav-website"

echo.
echo ============================================
echo  MJAV local development startup
echo ============================================
echo.
echo This script will rebuild the backend JAR, then open:
echo  - Spring Boot backend on http://localhost:8080
echo  - Angular frontend on http://localhost:4200
echo.

cd /d "%BACKEND_DIR%"

echo Rebuilding backend JAR...
call mvn.cmd package -DskipTests

if errorlevel 1 (
    echo.
    echo Backend build failed. Please fix the Maven error above.
    pause
    exit /b 1
)

echo.
echo Starting backend in a new window...
start "MJAV Backend" cmd /k "%PROJECT_ROOT%\scripts\start-backend-local.cmd"

echo Starting frontend in a new window...
start "MJAV Frontend" cmd /k "%PROJECT_ROOT%\scripts\start-frontend-local.cmd"

echo.
echo Local dev startup launched.
echo Backend:  http://localhost:8080/api/health
echo Frontend: http://localhost:4200/products
echo.
echo Keep both new terminal windows open while testing.

endlocal
