#!/bin/bash
PID=$(lsof -ti tcp:8082)
if [ -n "$PID" ]; then kill "$PID"; fi
echo "SmartInvest backend stopped."
