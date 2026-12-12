@echo off
REM ============================================
REM Smart Finance Tracker - Backend Start Script
REM ============================================
REM This script builds and runs the Spring Boot backend.
REM Prerequisites: Java 17+ installed (JAVA_HOME or java in PATH)
REM ============================================

echo.
echo ====================================================
echo   Smart Personal Finance Tracker - Backend
echo ====================================================
echo.

REM ==== Auto-detect Java ====
if not "%JAVA_HOME%"=="" (
    if exist "%JAVA_HOME%\bin\java.exe" (
        goto javaFound
    )
)

where java >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Java not found!
    echo [ERROR] Please install Java 17+ from https://adoptium.net/
    echo.
    pause
    exit /b 1
)

for /f "tokens=*" %%i in ('where java') do (
    set "JAVA_EXE_PATH=%%i"
    goto gotPath
)
:gotPath
for %%a in ("%JAVA_EXE_PATH%") do set "JAVA_BIN_DIR=%%~dpa"
for %%a in ("%JAVA_BIN_DIR%..") do set "JAVA_HOME=%%~fa"

:javaFound
echo [INFO] JAVA_HOME = %JAVA_HOME%
"%JAVA_HOME%\bin\java" -version 2>&1 | findstr /i "version"
echo.

REM ==== Check Firebase config ====
if not exist "src\main\resources\firebase-service-account.json" (
    echo [WARNING] firebase-service-account.json NOT FOUND!
    echo [WARNING] Place your Firebase service account key at:
    echo           src\main\resources\firebase-service-account.json
    echo.
    echo [INFO] See firebase_setup_guide.md for instructions.
    echo.
    pause
    exit /b 1
)
echo [INFO] Firebase config found OK
echo.

REM ==== Auto-fix port 8080 conflict ====
echo [INFO] Checking if port 8080 is in use...
for /f "tokens=5" %%a in ('netstat -ano ^| find "LISTENING" ^| find ":8080"') do (
    echo [WARNING] Port 8080 is in use by PID %%a. Auto-killing to resolve conflict...
    taskkill /F /PID %%a >nul 2>&1
)
echo [INFO] Port 8080 is free.
echo.

REM ==== Build ====
echo [INFO] Building project (first run downloads dependencies)...
echo.
call mvnw.cmd clean package -DskipTests
if ERRORLEVEL 1 (
    echo.
    echo [ERROR] Build failed! See errors above.
    pause
    exit /b 1
)

echo.
echo ====================================================
echo   BUILD SUCCESSFUL
echo ====================================================
echo.
echo [INFO] Starting Spring Boot backend...
echo [INFO] Backend URL:  http://localhost:8080
echo [INFO] Swagger UI:   http://localhost:8080/swagger-ui.html
echo [INFO] Press Ctrl+C to stop the server.
echo.

call mvnw.cmd spring-boot:run

pause
