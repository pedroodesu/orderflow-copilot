package io.github.pedroodesu.copilot.tools;

import java.util.List;

import io.github.pedroodesu.copilot.erp.ErpClient;
import io.github.pedroodesu.copilot.erp.OrderSummary;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Read-only MCP tools about sales orders. */
@Component
public class OrderTools {

    private final ErpClient erp;

    public OrderTools(ErpClient erp) {
        this.erp = erp;
    }

    @McpTool(name = "list_orders",
            description = "Lists sales orders with customer, status, date and total amount",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public List<OrderSummary> listOrders(
            @McpToolParam(required = false,
                    description = "Filter by status: DRAFT, ON_HOLD, BOOKED, SHIPPED, INVOICED, CLOSED or CANCELLED")
            String status) {
        List<OrderSummary> orders = erp.listOrders();
        if (status == null || status.isBlank()) {
            return orders;
        }
        return orders.stream()
                .filter(order -> order.status().equalsIgnoreCase(status.strip()))
                .toList();
    }
}
