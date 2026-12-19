#!/usr/bin/env bash
# MySQL 逻辑备份：保留 RETENTION_DAYS 天，退出码非 0 表示备份失败。
# 用法：DB_PASSWORD=xxx BACKUP_DIR=/data/backups bash deploy/backup.sh
# 建议 crontab：每天 03:30 执行，并把 BACKUP_DIR 放到另一块磁盘或对象存储
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")/.." && pwd)"
DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_USERNAME="${DB_USERNAME:-root}"
DB_NAME="${DB_NAME:-mental_health_assistant}"
BACKUP_DIR="${BACKUP_DIR:-$APP_DIR/backups}"
RETENTION_DAYS="${RETENTION_DAYS:-14}"

: "${DB_PASSWORD:?请先设置 DB_PASSWORD 环境变量}"
for cmd in mysqldump gzip; do
  command -v "$cmd" >/dev/null 2>&1 || { echo "找不到命令：$cmd" >&2; exit 1; }
done

umask 077
mkdir -p "$BACKUP_DIR"
STAMP="$(date +%Y%m%d_%H%M%S)"
OUT="$BACKUP_DIR/${DB_NAME}_${STAMP}.sql.gz"
TMP="$OUT.tmp"
trap 'rm -f "$TMP"' EXIT

MYSQL_PWD="$DB_PASSWORD" mysqldump \
  --host="$DB_HOST" --port="$DB_PORT" --user="$DB_USERNAME" \
  --default-character-set=utf8mb4 --single-transaction --quick \
  --routines --triggers "$DB_NAME" | gzip -9 > "$TMP"
mv "$TMP" "$OUT"
trap - EXIT

echo "备份成功：$OUT"
find "$BACKUP_DIR" -type f -name "${DB_NAME}_*.sql.gz" -mtime +"$RETENTION_DAYS" -delete
