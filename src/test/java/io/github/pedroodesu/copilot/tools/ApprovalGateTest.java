package io.github.pedroodesu.copilot.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import io.modelcontextprotocol.spec.McpSchema.ElicitRequest;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;

class ApprovalGateTest {

    private final McpSyncRequestContext context = mock(McpSyncRequestContext.class);
    private final AtomicInteger executions = new AtomicInteger();

    @Test
    void runsOnlyWhenApproved() {
        answer(ElicitResult.Action.ACCEPT, true);
        assertEquals("done", run());
        assertEquals(1, executions.get());
    }

    @Test
    void doesNothingWhenNotApproved() {
        answer(ElicitResult.Action.ACCEPT, false);
        run();
        answer(ElicitResult.Action.DECLINE, true);
        run();
        answer(ElicitResult.Action.CANCEL, true);
        run();
        assertEquals(0, executions.get());
    }

    @Test
    void doesNothingWhenTheClientCannotAsk() {
        when(context.elicitEnabled()).thenReturn(false);
        assertThrows(IllegalStateException.class, this::run);
        assertEquals(0, executions.get());
    }

    private void answer(ElicitResult.Action action, boolean approve) {
        when(context.elicitEnabled()).thenReturn(true);
        when(context.elicit(any(ElicitRequest.class)))
                .thenReturn(new ElicitResult(action, Map.of("approve", approve), null));
    }

    private String run() {
        return new ApprovalGate().run(context, "Ship order SO-1?", () -> {
            executions.incrementAndGet();
            return "done";
        });
    }
}
