#!/bin/bash
# SmartInvest macOS 启动服务（隐藏启动 MySQL/Redis/MinIO/后端）
set -e
APP_DIR="$(cd "$(dirname "$0")" && pwd)"
DATA="$HOME/Library/Application Support/SmartInvest"
LOGS="$DATA/logs"
mkdir -p "$DATA" "$LOGS" "$DATA/redis" "$DATA/minio"

# 可选：安装包内注入的运行配置（如 MINERU_TOKEN），不写入源码仓库
if [ -f "$APP_DIR/config.env" ]; then
  # shellcheck disable=SC1091
  . "$APP_DIR/config.env"
fi

export APP_MODE=personal
export LICENSE_ENABLED=true
export LICENSE_TRIAL_DAYS=0
export LICENSE_DATA_DIR="$DATA/license"
export MINERU_TOKEN="${MINERU_TOKEN:-}"
export MINIO_ROOT_USER=minio
export MINIO_ROOT_PASSWORD=minio666

"$APP_DIR/init-db.sh"

if ! nc -z 127.0.0.1 6380; then
  "$APP_DIR/redis/redis-server" \
    --port 6380 --bind 127.0.0.1 --requirepass 123456 \
    --daemonize yes --logfile "$LOGS/redis.log" --dir "$DATA/redis"
fi

if ! nc -z 127.0.0.1 9100; then
  "$APP_DIR/minio/minio" server "$DATA/minio" --address ":9100" --console-address ":9101" > "$LOGS/minio.log" 2>&1 &
fi

export MYSQL_URL="jdbc:mysql://127.0.0.1:3307/aimodel_doc?useUnicode=true&characterEncoding=UTF-8&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
export MYSQL_USERNAME=root
export MYSQL_PASSWORD=Xinge@2026
export REDIS_PORT=6380
export REDIS_PASSWORD=123456
export AWS_S3_ENDPOINT=http://127.0.0.1:9100

exec "$APP_DIR/runtime/bin/java" -jar "$APP_DIR/app/smartinvest.jar" --spring.profiles.active=dev --server.port=8082 >> "$LOGS/app.log" 2>&1
