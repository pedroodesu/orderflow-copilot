# OrderFlow Copilot

[![CI](https://github.com/pedroodesu/orderflow-copilot/actions/workflows/ci.yml/badge.svg)](https://github.com/pedroodesu/orderflow-copilot/actions/workflows/ci.yml)

AI agents on top of [OrderFlow ERP](https://github.com/pedroodesu/orderflow-erp),
built with Java and the Model Context Protocol (MCP).

**Status:** an MCP server with read tools and actions. The read tools were tested
by hand with MCP Inspector against a local ERP. The actions and the Docker image
have not been tested against a running ERP yet.

## Design

- The server uses only the ERP REST API, never the database.
- The ERP enforces the permissions. The default user, `auditor`, can only read.
- It runs as a local process over STDIO and opens no network port.

## Tools

| Tool          | What it does                                |
|---------------|---------------------------------------------|
| `list_orders` | Lists sales orders, optionally by status    |
| `list_stock` | Stock, reserved and available quantity |
| `list_invoices` | Invoices with balance and status |
| `get_trial_balance` | Trial balance |
| `get_receivables_aging` | Open balance by days late |
| `get_receivables_reconciliation` | Ledger compared with the invoices |
| `list_ledger_accounts` | Chart of accounts |
| `list_ledger_entries` | Journal lines |
| `list_audit_events` | Audit trail, with optional filters |

## Actions

`create_order`, `book_order`, `cancel_order`, `ship_order`, `invoice_order` and
`pay_invoice` change data.

- Each one asks **you** to approve, through MCP elicitation. The model cannot
  approve for you. A client without elicitation changes nothing.
- The ERP role still applies. The default user, `auditor`, cannot change
  anything: set `ORDERFLOW_USERNAME` to `sales`, `warehouse`, `finance` or
  `admin`.

## Requirements

- JDK 21
- OrderFlow ERP running (by default at `http://localhost:8080`)

## Build

```powershell
.\mvnw.cmd package
```

## Configuration

| Variable             | Default                 |
|----------------------|-------------------------|
| `ORDERFLOW_BASE_URL` | `http://localhost:8080` |
| `ORDERFLOW_USERNAME` | `auditor`               |
| `ORDERFLOW_PASSWORD` | none, required          |

Use HTTPS if the ERP is not on your own computer.

## Try it with MCP Inspector

Requires Node.js. Set the password of the ERP demo user (see the ERP README):

```powershell
$env:ORDERFLOW_PASSWORD = Read-Host "ERP password"
```

```powershell
npx @modelcontextprotocol/inspector java -jar target/orderflow-copilot.jar
```

In the page that opens, connect, open **Tools** and run `list_orders`. If the
login fails, check that the Inspector passes `ORDERFLOW_PASSWORD` to the server
(add it under its environment variables).

## Docker

Not yet tested against a running ERP. CI only builds the image and checks that
the server starts and lists its tools.

```powershell
docker build -t orderflow-copilot .
```

```powershell
npx @modelcontextprotocol/inspector docker run -i --rm -e ORDERFLOW_PASSWORD orderflow-copilot
```

Inside the container the ERP address is `http://host.docker.internal:8080`.
Set `ORDERFLOW_PASSWORD` first, as shown above. The `-i` keeps the input open,
which STDIO needs.

## Roadmap

- [x] Read-only tools
- [x] Actions with human confirmation
- [ ] First agent
- [ ] Orchestrator and specialist agents

## License

[MIT](LICENSE)
