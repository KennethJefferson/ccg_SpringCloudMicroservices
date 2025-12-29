@echo off
REM Spring Cloud Microservices Startup Script (Windows)
REM Starts all services in the correct order with delays

echo ========================================
echo Spring Cloud Microservices Startup
echo ========================================
echo.

REM Check if Maven is available
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven and try again
    pause
    exit /b 1
)

echo Step 1: Starting Config Server (port 8888)...
echo ----------------------------------------
start "Config Server" cmd /k "cd /d %~dp0config-server && mvn spring-boot:run"

echo Waiting 15 seconds for Config Server to start...
timeout /t 15 /nobreak >nul

echo.
echo Step 2: Starting Eureka Server (port 8761)...
echo ----------------------------------------
start "Eureka Server" cmd /k "cd /d %~dp0eureka-server && mvn spring-boot:run"

echo Waiting 15 seconds for Eureka Server to start...
timeout /t 15 /nobreak >nul

echo.
echo Step 3: Starting Service Instance 1 (random port)...
echo ----------------------------------------
start "Service Instance 1" cmd /k "cd /d %~dp0service && mvn spring-boot:run"

echo Waiting 10 seconds...
timeout /t 10 /nobreak >nul

echo.
echo Step 4: Starting Service Instance 2 (random port)...
echo ----------------------------------------
start "Service Instance 2" cmd /k "cd /d %~dp0service && mvn spring-boot:run"

echo Waiting 10 seconds...
timeout /t 10 /nobreak >nul

echo.
echo Step 5: Starting Client Gateway (port 8081)...
echo ----------------------------------------
start "Client Gateway" cmd /k "cd /d %~dp0client && mvn spring-boot:run"

echo.
echo ========================================
echo All services started!
echo ========================================
echo.
echo Service URLs:
echo   - Config Server:  http://localhost:8888
echo   - Eureka Dashboard: http://localhost:8761
echo   - Gateway API:     http://localhost:8081/api/hello
echo.
echo Test load balancing:
echo   curl http://localhost:8081/api/hello
echo.
echo Press any key to exit...
pause >nul
