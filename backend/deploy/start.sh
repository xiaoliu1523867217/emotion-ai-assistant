#!/usr/bin/env bash
# Linux 生产启动脚本（用 systemd 管理时也可参考此处的环境变量）
# 用法：chmod +x start.sh && DB_PASSWORD=xxx DEEPSEEK_API_KEY=sk-xxx JWT_SECRET=xxx ./start.sh
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")/.." && pwd)"
JAR="$APP_DIR/target/ai-springboot-0.0.1-SNAPSHOT.jar"
PID_FILE="$APP_DIR/deploy/app.pid"
LOG_FILE="${LOG_FILE:-$APP_DIR/logs/ai-springboot.log}"
CONSOLE_LOG="${CONSOLE_LOG:-$APP_DIR/logs/console.log}"
export LOG_FILE

# 固定工作目录：相对路径（uploads、./application-local.yml、logs）都以项目根目录为准
cd "$APP_DIR"

if [ ! -f "$JAR" ]; then
  echo "找不到 $JAR，请先在项目根目录执行 mvnw package" >&2
  exit 1
fi

for key in DB_PASSWORD DEEPSEEK_API_KEY JWT_SECRET; do
  if [ -z "${!key:-}" ]; then
    echo "环境变量 $key 未设置" >&2
    exit 1
  fi
done

mkdir -p "$(dirname "$LOG_FILE")"
mkdir -p "$(dirname "$CONSOLE_LOG")"

if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
  echo "服务已在运行，PID=$(cat "$PID_FILE")"
  exit 0
fi

nohup java -jar "$JAR" \
  --spring.profiles.active=prod \
  --server.port="${SERVER_PORT:-1236}" \
  >> "$CONSOLE_LOG" 2>&1 &

echo $! > "$PID_FILE"
echo "已启动，PID=$(cat "$PID_FILE")，应用日志：$LOG_FILE，启动输出：$CONSOLE_LOG"

# 等待端口就绪
for i in $(seq 1 30); do
  if curl -sf http://127.0.0.1:"${SERVER_PORT:-1236}"/api/test > /dev/null; then
    echo "健康检查通过"
    exit 0
  fi
  sleep 2
done
echo "启动超时，请检查日志：$LOG_FILE" >&2
exit 1
