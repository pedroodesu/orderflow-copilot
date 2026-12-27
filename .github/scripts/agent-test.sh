#!/usr/bin/env bash
# Runs the packaged agent against a fake model. The change is refused, so no ERP is needed.
set -euo pipefail

python3 .github/scripts/fake-model.py > fake-model.log 2>&1 &
trap 'kill $!' EXIT
sleep 2

printf 'Book order SO-1001\nno\nexit\n' \
    | LLM_API_KEY=fake LLM_BASE_URL=http://127.0.0.1:8099/v1 \
      timeout 120 java -jar agent/target/orderflow-agent.jar | tee agent.log

expect() {
    grep -qF "$1" agent.log || { echo "Missing: $1"; cat fake-model.log; exit 1; }
}
expect "sales 5, warehouse 3, finance 9, auditor 1"
expect "[sales agent]"
expect "Approval needed: Book order SO-1001 as user sales?"
expect "Result: "
expect "not approved"
