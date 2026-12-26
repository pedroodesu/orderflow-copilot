package io.github.pedroodesu.copilot.tools;

import java.util.LinkedHashMap;
import java.util.Map;

import io.github.pedroodesu.copilot.erp.ErpClient;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Read-only MCP tools about the audit trail. */
@Component
public class AuditTools {

    private final ErpClient erp;

    public AuditTools(ErpClient erp) {
        this.erp = erp;
    }

    @McpTool(name = "list_audit_events",
            description = "Lists the latest audit events, newest first",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public String listAuditEvents(
            @McpToolParam(required = false, description = "Document type, for example ORDER")
            String entityType,
            @McpToolParam(required = false, description = "Document number, for example SO-1001")
            String entityId,
            @McpToolParam(required = false, description = "Maximum number of events, default 100")
            Integer limit) {
        Map<String, Object> query = new LinkedHashMap<>();
        if (entityType != null && !entityType.isBlank()) {
            query.put("entityType", entityType.strip());
        }
        if (entityId != null && !entityId.isBlank()) {
            query.put("entityId", entityId.strip());
        }
        if (limit != null) {
            query.put("limit", limit);
        }
        return erp.getJson("/api/audit", query);
    }
}
