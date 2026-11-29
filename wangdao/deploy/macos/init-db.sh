#!/bin/bash
# SmartInvest macOS SQLite 初始化（不再使用 MySQL）
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
DATA="$HOME/Library/Application Support/SmartInvest"
DB_DIR="$DATA/data"
DB_PATH="$DB_DIR/app.db"
SEED="$APP_DIR/db/app.db"

mkdir -p "$DB_DIR" "$DATA/files" "$DATA/license" "$DATA/logs"

if [ ! -f "$DB_PATH" ]; then
  if [ ! -f "$SEED" ]; then
    echo "[ERROR] SQLite seed database not found: $SEED" >&2
    exit 1
  fi
  cp "$SEED" "$DB_PATH"
  echo "[init] SQLite database initialized: $DB_PATH"
else
  echo "[init] existing SQLite database kept: $DB_PATH"
fi
