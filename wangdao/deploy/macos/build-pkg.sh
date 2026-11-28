#!/bin/bash
# 在 macOS 上构建 SmartInvest.pkg
# 前提：payload/ 下已放好 macOS 版 runtime、mysql、redis、minio、app、sql、脚本
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
PKGROOT="$DIR/pkgroot"
SCRIPTS="$DIR/pkgscripts"
rm -rf "$PKGROOT" "$SCRIPTS" "$DIR/SmartInvest.pkg"

# ---------- 应用主体 ----------
mkdir -p "$PKGROOT/Applications/SmartInvest"
cp -R "$DIR/payload/." "$PKGROOT/Applications/SmartInvest/"
chmod +x "$PKGROOT/Applications/SmartInvest/"*.sh "$PKGROOT/Applications/SmartInvest/"*.command 2>/dev/null || true

# ---------- 双击启动器 SmartInvest.app ----------
APP="$PKGROOT/Applications/SmartInvest.app"
mkdir -p "$APP/Contents/MacOS" "$APP/Contents/Resources"

cat > "$APP/Contents/Info.plist" <<'PLIST'
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
  <key>CFBundleExecutable</key><string>SmartInvest</string>
  <key>CFBundleIdentifier</key><string>com.smartinvest.launcher</string>
  <key>CFBundleName</key><string>SmartInvest</string>
  <key>CFBundleDisplayName</key><string>SmartInvest</string>
  <key>CFBundlePackageType</key><string>APPL</string>
  <key>CFBundleShortVersionString</key><string>1.0.0</string>
  <key>CFBundleVersion</key><string>1</string>
  <key>LSMinimumSystemVersion</key><string>11.0</string>
  <key>NSHighResolutionCapable</key><true/>
</dict>
</plist>
PLIST

cat > "$APP/Contents/MacOS/SmartInvest" <<'LAUNCH'
#!/bin/bash
APP="/Applications/SmartInvest"
osascript -e 'display notification "正在启动 SmartInvest，请稍候…" with title "SmartInvest"' 2>/dev/null || true

if ! nc -z 127.0.0.1 8082; then
  "$APP/start-services.sh" > /dev/null 2>&1 &
fi

for i in $(seq 1 180); do
  nc -z 127.0.0.1 8082 && break
  sleep 1
done

if nc -z 127.0.0.1 8082; then
  open "http://127.0.0.1:8082/api/"
else
  osascript -e 'display alert "启动超时" message "请查看 ~/Library/Application Support/SmartInvest/logs/app.log"' 2>/dev/null || true
fi
LAUNCH
chmod +x "$APP/Contents/MacOS/SmartInvest"

# ---------- 安装后脚本：去隔离属性 + ad-hoc 签名 ----------
mkdir -p "$SCRIPTS"
cat > "$SCRIPTS/postinstall" <<'POST'
#!/bin/bash
APP="/Applications/SmartInvest.app"
/usr/bin/xattr -dr com.apple.quarantine "$APP" 2>/dev/null || true
/usr/bin/codesign --force --deep --sign - "$APP" 2>/dev/null || true
chmod 644 /Applications/SmartInvest/config.env 2>/dev/null || true
exit 0
POST
chmod +x "$SCRIPTS/postinstall"

# ---------- 打包 ----------
pkgbuild --root "$PKGROOT" --scripts "$SCRIPTS" \
  --identifier com.smartinvest.single --version 1.0.0 --install-location "/" \
  "$DIR/SmartInvest.pkg"
echo "Built: $DIR/SmartInvest.pkg"
