package io.github.pedroodesu.copilot.agent;

import java.util.ArrayList;
import java.util.List;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.McpToolNamePrefixGenerator;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

/** Offers each specialist agent to the orchestrator as a tool. */
@Component
public class Specialists {

    /** What the orchestrator sends to a specialist. */
    public record Task(String task) {
    }

    private final List<ToolCallback> agents = new ArrayList<>();
    private final List<String> summary = new ArrayList<>();

    public Specialists(ChatClient.Builder builder, List<McpSyncClient> clients, Terminal terminal) {
        for (Specialist specialist : Specialist.values()) {
            ToolCallback[] tools = SyncMcpToolCallbackProvider.builder()
                    .mcpClients(client(clients, specialist))
                    .toolFilter((connection, tool) -> specialist.tools().contains(tool.name()))
                    .toolNamePrefixGenerator(McpToolNamePrefixGenerator.noPrefix())
                    .build()
                    .getToolCallbacks();
            ChatClient agent = builder.clone()
                    .defaultSystem(specialist.instructions())
                    .defaultTools((Object[]) tools)
                    .build();
            agents.add(FunctionToolCallback
                    .builder("ask_" + specialist.connection(), (Task task) -> {
                        terminal.print("[" + specialist.connection() + " agent]");
                        return agent.prompt().user(task.task()).call().content();
                    })
                    .description(specialist.job()
                            + ". The agent does not see the conversation, so write a complete task")
                    .inputType(Task.class)
                    .build());
            summary.add(specialist.connection() + " " + tools.length);
        }
    }

    ToolCallback[] agents() {
        return agents.toArray(ToolCallback[]::new);
    }

    /** Tools of each agent, for the start message. */
    String summary() {
        return String.join(", ", summary);
    }

    private static McpSyncClient client(List<McpSyncClient> clients, Specialist specialist) {
        // The title of the client is the name of its connection
        return clients.stream()
                .filter(client -> specialist.connection().equals(client.getClientInfo().title()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No MCP connection named " + specialist.connection()));
    }
}
