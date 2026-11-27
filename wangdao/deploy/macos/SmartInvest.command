#!/bin/bash
# SmartInvest macOS 双击启动：后台启动服务，等待就绪后打开浏览器
DIR="$(cd "$(dirname "$0")" && pwd)"
osascript -e 'display notification "正在启动 SmartInvest，请稍候…" with title "SmartInvest"'
"$DIR/start-services.sh" &
for i in $(seq 1 150); do
  if nc -z 127.0.0.1 8082; then break; fi
  sleep 1
done
if nc -z 127.0.0.1 8082; then
  open "http://127.0.0.1:8082/api/"
else
  osascript -e 'display alert "启动超时" message "请查看 ~/Library/Application Support/SmartInvest/logs/app.log"'
fi
