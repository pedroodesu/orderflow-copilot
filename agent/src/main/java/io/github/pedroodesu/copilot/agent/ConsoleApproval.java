package io.github.pedroodesu.copilot.agent;

import java.util.Map;

import io.modelcontextprotocol.spec.McpSchema.ElicitRequest;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

/** Shows the server's approval question to the person. The model never sees it. */
@Component
public class ConsoleApproval {

    private final Terminal terminal;

    public ConsoleApproval(Terminal terminal) {
        this.terminal = terminal;
    }

    @McpElicitation(clients = { "sales", "warehouse", "finance", "auditor" })
    public ElicitResult approve(ElicitRequest request) {
        terminal.print("\nApproval needed: " + request.message());
        String answer = terminal.ask("Type yes to approve: ");
        boolean approved = answer != null && answer.strip().equalsIgnoreCase("yes");
        return new ElicitResult(
                approved ? ElicitResult.Action.ACCEPT : ElicitResult.Action.DECLINE,
                approved ? Map.of("approve", true) : null,
                null);
    }
}
