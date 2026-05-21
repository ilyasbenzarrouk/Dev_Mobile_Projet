#!/usr/bin/env bash
cd "$(dirname "$0")" || exit 0
if command -v python3 >/dev/null 2>&1; then
  nohup python3 -m uvicorn main:app --host 127.0.0.1 --port 8000 >/dev/null 2>&1 &
elif command -v python >/dev/null 2>&1; then
  nohup python -m uvicorn main:app --host 127.0.0.1 --port 8000 >/dev/null 2>&1 &
fi
exit 0
