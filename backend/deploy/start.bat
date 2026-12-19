@echo off
chcp 65001 >nul
REM Windows 生产启动脚本
REM 用法：先设置环境变量 DB_PASSWORD / DEEPSEEK_API_KEY / JWT_SECRET，再双击或命令行执行
setlocal

set "APP_DIR=%~dp0.."
set "JAR=%APP_DIR%\target\ai-springboot-0.0.1-SNAPSHOT.jar"
set "LOG_DIR=%APP_DIR%\logs"
set "LOG_FILE=%LOG_DIR%\ai-springboot.log"
set "CONSOLE_LOG=%LOG_DIR%\console.log"

if not exist "%JAR%" (
  echo 找不到 %JAR%，请先在项目根目录执行 mvnw.cmd package
  exit /b 1
)

if "%DB_PASSWORD%"=="" (
  echo 环境变量 DB_PASSWORD 未设置
  exit /b 1
)
if "%DEEPSEEK_API_KEY%"=="" (
  echo 环境变量 DEEPSEEK_API_KEY 未设置
  exit /b 1
)
if "%JWT_SECRET%"=="" (
  echo 环境变量 JWT_SECRET 未设置
  exit /b 1
)

if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"
if "%SERVER_PORT%"=="" set "SERVER_PORT=1236"

REM 固定工作目录，保证相对路径的 uploads/logs 与项目根目录一致
cd /d "%APP_DIR%"
echo 启动后端服务，端口 %SERVER_PORT%，应用日志 %LOG_FILE%，启动输出 %CONSOLE_LOG%
REM 应用日志由 logback 写入 LOG_FILE；控制台的启动输出单独写 CONSOLE_LOG，避免两个进程同时写一个文件
java -jar "%JAR%" --spring.profiles.active=prod --server.port=%SERVER_PORT% >> "%CONSOLE_LOG%" 2>&1
