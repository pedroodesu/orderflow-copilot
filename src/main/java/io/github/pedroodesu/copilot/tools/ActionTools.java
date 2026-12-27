package io.github.pedroodesu.copilot.tools;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import io.github.pedroodesu.copilot.erp.ErpClient;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

/** MCP tools that change data. Every one goes through the approval gate. */
@Component
public class ActionTools {

    private final ErpClient erp;
    private final ApprovalGate gate;

    public ActionTools(ErpClient erp, ApprovalGate gate) {
        this.erp = erp;
        this.gate = gate;
    }

    public record OrderLine(String sku, int quantity) {
    }

    @McpTool(name = "create_order",
            description = "Creates a sales order. Asks the user for approval",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true))
    public String createOrder(McpSyncRequestContext context, String customerCode, List<OrderLine> lines) {
        String items = lines.stream()
                .map(line -> line.quantity() + " x " + line.sku())
                .collect(Collectors.joining(", "));
        return gate.run(context, "Create an order for " + customerCode + " with " + items + " as user " + erp.username() + "?",
                () -> erp.post("/api/orders", Map.of("customerCode", customerCode, "lines", lines)));
    }

    @McpTool(name = "book_order",
            description = "Checks credit and stock, then books the order or puts it on hold. Asks the user for approval",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true))
    public String book(McpSyncRequestContext context, String orderNumber) {
        return gate.run(context, "Book order " + orderNumber + " as user " + erp.username() + "?",
                () -> erp.post("/api/orders/{orderNumber}/book", null, orderNumber));
    }

    @McpTool(name = "cancel_order",
            description = "Cancels an order that has not shipped. Asks the user for approval",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true))
    public String cancel(McpSyncRequestContext context, String orderNumber, String reason) {
        return gate.run(context, "Cancel order " + orderNumber + " (reason: " + reason + ")" + " as user " + erp.username() + "?",
                () -> erp.post("/api/orders/{orderNumber}/cancel", Map.of("reason", reason), orderNumber));
    }

    @McpTool(name = "ship_order",
            description = "Ships a booked order. Asks the user for approval",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true))
    public String ship(McpSyncRequestContext context, String orderNumber) {
        return gate.run(context, "Ship order " + orderNumber + " as user " + erp.username() + "?",
                () -> erp.post("/api/orders/{orderNumber}/ship", null, orderNumber));
    }

    @McpTool(name = "invoice_order",
            description = "Invoices a shipped order. Asks the user for approval",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true))
    public String invoice(McpSyncRequestContext context, String orderNumber) {
        return gate.run(context, "Invoice order " + orderNumber + " as user " + erp.username() + "?",
                () -> erp.post("/api/orders/{orderNumber}/invoice", null, orderNumber));
    }

    @McpTool(name = "pay_invoice",
            description = "Applies a customer payment to an invoice. Asks the user for approval",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true))
    public String payInvoice(McpSyncRequestContext context, String invoiceNumber, BigDecimal amount) {
        return gate.run(context, "Pay " + amount.toPlainString() + " on invoice " + invoiceNumber + " as user " + erp.username() + "?",
                () -> erp.post("/api/invoices/{invoiceNumber}/payments", Map.of("amount", amount), invoiceNumber));
    }
}
