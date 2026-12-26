# OrderFlow Copilot

[![CI](https://github.com/pedroodesu/orderflow-copilot/actions/workflows/ci.yml/badge.svg)](https://github.com/pedroodesu/orderflow-copilot/actions/workflows/ci.yml)

AI agents on top of [OrderFlow ERP](https://github.com/pedroodesu/orderflow-erp),
built with Java and the Model Context Protocol (MCP).

**Status:** first step, a read-only MCP server. It has not yet been tested against
a running ERP.

## Design

- The server uses only the ERP REST API, never the database.
- The ERP enforces the permissions. The default user, `auditor`, can only read.
- It runs as a local process over STDIO and opens no network port.

## Tools

| Tool          | What it does                                |
|---------------|---------------------------------------------|
| `list_orders` | Lists sales orders, optionally by status    |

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

## Roadmap

- [ ] Read-only tools (orders done; stock, invoices, reports, ledger, audit)
- [ ] Actions with human confirmation
- [ ] First agent
- [ ] Orchestrator and specialist agents

## License

[MIT](LICENSE)
