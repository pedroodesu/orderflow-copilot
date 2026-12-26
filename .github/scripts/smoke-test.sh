#!/usr/bin/env bash
# Starts the packaged server and asks for its tools over STDIO. No ERP is needed.
set -euo pipefail

{
  echo '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"ci","version":"1"}}}'
  sleep 10
  echo '{"jsonrpc":"2.0","method":"notifications/initialized"}'
  echo '{"jsonrpc":"2.0","id":2,"method":"tools/list"}'
  sleep 5
} | timeout 30 java -jar target/orderflow-copilot.jar > response.jsonl || true

cat response.jsonl
grep -q '"list_orders"' response.jsonl
