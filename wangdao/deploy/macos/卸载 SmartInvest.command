#!/bin/bash
# 卸载 SmartInvest（停止服务、删除程序与本地数据）
osascript -e 'display dialog "确定要卸载 SmartInvest 吗？本地数据也会一并删除。" buttons {"取消", "卸载"} default button "卸载" with icon caution' 2>/dev/null
if [ $? -ne 0 ]; then
  exit 0
fi

APP="/Applications/SmartInvest"
"$APP/stop.sh" 2>/dev/null || true
for p in 3307 6380 9100 9101 8082; do
  lsof -ti tcp:$p | xargs kill -9 2>/dev/null || true
done

rm -rf "/Applications/SmartInvest.app" "/Applications/SmartInvest"
rm -rf "$HOME/Library/Application Support/SmartInvest"
osascript -e 'display alert "SmartInvest 已卸载"' 2>/dev/null || true
