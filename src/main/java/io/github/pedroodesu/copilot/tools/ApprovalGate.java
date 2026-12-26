package io.github.pedroodesu.copilot.tools;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import io.modelcontextprotocol.spec.McpSchema.ElicitFormRequest;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

/**
 * Runs an action only after the person approves it. The question goes to the
 * MCP client (elicitation), so the model cannot answer it with a tool argument.
 */
@Component
public class ApprovalGate {

    private static final Map<String, Object> SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of("approve", Map.of("type", "boolean", "title", "Approve this action")),
            "required", List.of("approve"));

    public String run(McpSyncRequestContext context, String summary, Supplier<String> action) {
        if (!context.elicitEnabled()) {
            throw new IllegalStateException(
                    "Nothing was changed: this MCP client cannot ask for your approval");
        }
        ElicitResult answer = context.elicit(ElicitFormRequest.builder(summary, SCHEMA).build());
        boolean approved = answer.action() == ElicitResult.Action.ACCEPT
                && answer.content() != null
                && Boolean.TRUE.equals(answer.content().get("approve"));
        return approved ? action.get() : "Nothing was changed: the action was not approved";
    }
}
