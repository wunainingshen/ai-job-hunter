@echo off
chcp 65001 >nul

echo ========================================
echo   AI智能求职助手 - 启动脚本
echo ========================================
echo.

REM 检查 Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Java，请安装 JDK 11+
    pause
    exit /b 1
)

REM 检查 Maven
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Maven，请安装 Maven 3.6+
    pause
    exit /b 1
)

REM 检查 Node.js
node -v >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到 Node.js，请安装 Node.js 18+
    pause
    exit /b 1
)

echo [信息] 环境检查通过
echo.

REM 检查 .env 文件
if not exist ".env" (
    echo [提示] 未找到 .env 文件，正在从示例创建...
    copy .env.example .env
    echo [提示] 请编辑 .env 文件配置 LLM API Key
    echo.
)

REM 启动后端
echo [信息] 正在启动后端服务...
cd backend
start "AI Job Hunter Backend" cmd /c "mvn spring-boot:run"
cd ..

REM 等待后端启动
echo [信息] 等待后端服务启动...
timeout /t 10 /nobreak >nul

REM 启动前端
echo [信息] 正在启动前端服务...
cd frontend
call npm install
start "AI Job Hunter Frontend" cmd /c "npm run dev"
cd ..

echo.
echo ========================================
echo   启动完成！
echo ========================================
echo.
echo   前端地址: http://localhost:3000
echo   后端地址: http://localhost:8080
echo.
echo   默认账号: demo
echo   默认密码: 123456
echo.
echo ========================================
pause
