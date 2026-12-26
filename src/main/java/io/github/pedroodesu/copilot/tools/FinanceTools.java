package io.github.pedroodesu.copilot.tools;

import java.util.Map;

import io.github.pedroodesu.copilot.erp.ErpClient;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Read-only MCP tools about stock, invoices, reports and the ledger. */
@Component
public class FinanceTools {

    private final ErpClient erp;

    public FinanceTools(ErpClient erp) {
        this.erp = erp;
    }

    @McpTool(name = "list_stock",
            description = "Lists products with stock, reserved and available quantity",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String listStock() {
        return erp.getJson("/api/products", Map.of());
    }

    @McpTool(name = "list_invoices",
            description = "Lists invoices with paid amount, balance and status",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String listInvoices() {
        return erp.getJson("/api/invoices", Map.of());
    }

    @McpTool(name = "get_trial_balance",
            description = "Trial balance, with a check that debits equal credits",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String trialBalance() {
        return erp.getJson("/api/reports/trial-balance", Map.of());
    }

    @McpTool(name = "get_receivables_aging",
            description = "Open invoice balance of each customer, grouped by days late",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String receivablesAging(
            @McpToolParam(required = false, description = "Reference date as YYYY-MM-DD, default today")
            String asOf) {
        Map<String, String> query = asOf == null || asOf.isBlank()
                ? Map.of() : Map.of("asOf", asOf.strip());
        return erp.getJson("/api/reports/receivables-aging", query);
    }

    @McpTool(name = "get_receivables_reconciliation",
            description = "Compares the ledger receivables with the open invoices",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String receivablesReconciliation() {
        return erp.getJson("/api/reports/receivables-reconciliation", Map.of());
    }

    @McpTool(name = "list_ledger_accounts",
            description = "Lists the chart of accounts",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String listLedgerAccounts() {
        return erp.getJson("/api/ledger/accounts", Map.of());
    }

    @McpTool(name = "list_ledger_entries",
            description = "Lists the journal lines",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String listLedgerEntries() {
        return erp.getJson("/api/ledger/entries", Map.of());
    }
}
