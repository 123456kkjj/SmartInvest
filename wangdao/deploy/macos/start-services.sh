#!/bin/bash
# SmartInvest macOS 启动：SQLite + 本地文件存储 + Redis，不启动 MySQL/MinIO
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
DATA="$HOME/Library/Application Support/SmartInvest"
LOGS="$DATA/logs"
mkdir -p "$DATA" "$LOGS" "$DATA/data" "$DATA/files" "$DATA/license" "$DATA/redis"

if [ -f "$APP_DIR/config.env" ]; then
  # shellcheck disable=SC1091
  . "$APP_DIR/config.env"
fi

export APP_MODE=personal
export LICENSE_ENABLED=true
export LICENSE_TRIAL_DAYS=0
export LICENSE_DATA_DIR="$DATA/license"
export FILE_STORAGE_DIR="$DATA/files"
export DB_PATH="$DATA/data/app.db"
export MILVUS_ENABLED=false
export REDIS_HOST=127.0.0.1
export REDIS_PORT=6380
export REDIS_PASSWORD=123456
export MINERU_TOKEN="${MINERU_TOKEN:-}"

"$APP_DIR/init-db.sh"

if ! nc -z 127.0.0.1 6380; then
  "$APP_DIR/redis/redis-server" \
    --port 6380 --bind 127.0.0.1 --requirepass "$REDIS_PASSWORD" \
    --daemonize yes --logfile "$LOGS/redis.log" --dir "$DATA/redis"
fi

exec "$APP_DIR/runtime/bin/java" \
  -XX:TieredStopAtLevel=1 -Dspring.jmx.enabled=false \
  -Xms256m -Xmx1g \
  -jar "$APP_DIR/app/smartinvest.jar" \
  --spring.profiles.active=dev,sqlite \
  --server.port=8082 >> "$LOGS/app.log" 2>&1
