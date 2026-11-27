#!/bin/bash
# SmartInvest macOS 初始化内嵌 MySQL（首次运行）
set -e
APP_DIR="$(cd "$(dirname "$0")" && pwd)"
DATA="$HOME/Library/Application Support/SmartInvest"
LOGS="$DATA/logs"
DATADIR="$DATA/mysql"
PORT=3307
ROOTPWD="Xinge@2026"
MYSQL="$APP_DIR/mysql"
mkdir -p "$LOGS"

if [ ! -f "$DATADIR/ibdata1" ]; then
  rm -rf "$DATADIR"
  "$MYSQL/bin/mysqld" --no-defaults --initialize-insecure --basedir="$MYSQL" --datadir="$DATADIR" >> "$LOGS/mysql-init.log" 2>&1
  "$MYSQL/bin/mysqld" --no-defaults --basedir="$MYSQL" --datadir="$DATADIR" --port=$PORT --bind-address=127.0.0.1 >> "$LOGS/mysql-init.log" 2>&1 &
  MPID=$!
  for i in $(seq 1 120); do nc -z 127.0.0.1 $PORT && break; sleep 0.5; done
  "$MYSQL/bin/mysql" --host=127.0.0.1 --port=$PORT --user=root --execute="ALTER USER 'root'@'localhost' IDENTIFIED BY '$ROOTPWD'; CREATE USER IF NOT EXISTS 'root'@'127.0.0.1' IDENTIFIED BY '$ROOTPWD'; GRANT ALL ON *.* TO 'root'@'127.0.0.1' WITH GRANT OPTION; FLUSH PRIVILEGES;"
  "$MYSQL/bin/mysql" --host=127.0.0.1 --port=$PORT --user=root --password="$ROOTPWD" < "$APP_DIR/sql/00-init.sql"
  for f in 01-schema.sql 02-data.sql 03-user.sql; do
    "$MYSQL/bin/mysql" --host=127.0.0.1 --port=$PORT --user=root --password="$ROOTPWD" --database=aimodel_doc < "$APP_DIR/sql/$f"
  done
  "$MYSQL/bin/mysqladmin" --host=127.0.0.1 --port=$PORT --user=root --password="$ROOTPWD" shutdown
  wait $MPID 2>/dev/null || true
  sleep 2
fi

if ! nc -z 127.0.0.1 $PORT; then
  "$MYSQL/bin/mysqld" --no-defaults --basedir="$MYSQL" --datadir="$DATADIR" --port=$PORT --bind-address=127.0.0.1 --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci >> "$LOGS/mysql.log" 2>&1 &
  for i in $(seq 1 120); do nc -z 127.0.0.1 $PORT && break; sleep 0.5; done
fi
