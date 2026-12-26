#!/usr/bin/env bash
# Starts the packaged server and asks for its tools over STDIO. No ERP is needed.
set -euo pipefail

# Pass another command to test it, for example a docker run
if [ "$#" -eq 0 ]; then
  set -- java -jar target/orderflow-copilot.jar
fi

{
  echo '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"ci","version":"1"}}}'
  sleep 10
  echo '{"jsonrpc":"2.0","method":"notifications/initialized"}'
  echo '{"jsonrpc":"2.0","id":2,"method":"tools/list"}'
  sleep 5
} | timeout 60 "$@" > response.jsonl || true

cat response.jsonl
for tool in list_orders list_stock list_invoices get_trial_balance get_receivables_aging \
    get_receivables_reconciliation list_ledger_accounts list_ledger_entries list_audit_events \
    create_order book_order cancel_order ship_order invoice_order pay_invoice; do
  grep -q "\"$tool\"" response.jsonl || { echo "Missing tool: $tool"; exit 1; }
done
