#!/usr/bin/env bash
# Linux 停止脚本，与 start.sh 配套
set -euo pipefail
APP_DIR="$(cd "$(dirname "$0")/.." && pwd)"
PID_FILE="$APP_DIR/deploy/app.pid"

if [ ! -f "$PID_FILE" ]; then
  echo "没有找到 PID 文件，服务可能未通过 start.sh 启动"
  exit 0
fi

PID="$(cat "$PID_FILE")"
if kill -0 "$PID" 2>/dev/null; then
  kill "$PID"
  echo "已发送停止信号，PID=$PID"
else
  echo "进程 $PID 已不存在"
fi
rm -f "$PID_FILE"
