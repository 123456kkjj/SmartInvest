#!/bin/bash
set -e
cd "$(dirname "$0")"

APP_IMAGE="$1"
REGISTRY="$2"
REGISTRY_USER="$3"
REGISTRY_PASSWORD="$4"

# 兼容 compose V2(docker compose) 与独立二进制(docker-compose)
if docker compose version >/dev/null 2>&1; then
  COMPOSE="docker compose"
else
  COMPOSE="docker-compose"
fi

# 首次部署自动生成 .env（存中间件密码，不提交 git）
if [ ! -f .env ]; then
  cp .env.example .env
  echo "[WARN] 已根据模板生成 .env，请检查中间件密码后再次部署！"
fi

# 登录镜像仓库（无凭据时跳过，不中断）
if [ -n "$REGISTRY" ] && [ -n "$REGISTRY_USER" ]; then
  echo "$REGISTRY_PASSWORD" | docker login -u "$REGISTRY_USER" --password-stdin "$REGISTRY" || true
fi

# 写入本次构建的镜像地址
sed -i "/^APP_IMAGE=/d" .env
echo "APP_IMAGE=${APP_IMAGE}" >> .env

# 准备持久化目录
mkdir -p data/app/log data/app/image data/mysql data/redis data/minio init-sql

# 拉取新镜像并拉起全部服务（不需要向量库时去掉 --profile milvus）
$COMPOSE pull app || true
# Deleted:$COMPOSE --profile milvus up -d
$COMPOSE up -d

echo "===== 容器状态 ====="
$COMPOSE ps