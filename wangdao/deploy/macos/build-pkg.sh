#!/bin/bash
# 在 macOS 上构建 SmartInvest.pkg
# 前提：payload/ 下已放好 macOS 版 runtime、mysql、redis、minio、app、sql、脚本
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
PKGROOT="$DIR/pkgroot"
rm -rf "$PKGROOT" "$DIR/SmartInvest.pkg"
mkdir -p "$PKGROOT/Applications/SmartInvest"
cp -R "$DIR/payload/." "$PKGROOT/Applications/SmartInvest/"
chmod +x "$PKGROOT/Applications/SmartInvest/"*.sh "$PKGROOT/Applications/SmartInvest/SmartInvest.command" 2>/dev/null || true
pkgbuild --root "$PKGROOT" --identifier com.smartinvest.single --version 1.0.0 --install-location "/" "$DIR/SmartInvest.pkg"
echo "Built: $DIR/SmartInvest.pkg"
