package io.github.pedroodesu.copilot.erp;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One sales order, as returned by GET /api/orders. */
public record OrderSummary(
        String orderNumber,
        String customerName,
        String status,
        LocalDate orderDate,
        BigDecimal totalAmount) {
}
