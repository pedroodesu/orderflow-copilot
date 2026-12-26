package io.github.pedroodesu.copilot.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.modelcontextprotocol.spec.McpSchema.ElicitRequest;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.junit.jupiter.api.Test;

class ConsoleApprovalTest {

    private final Terminal terminal = mock(Terminal.class);

    @Test
    void approvesOnlyOnYes() {
        assertEquals(ElicitResult.Action.ACCEPT, answer(" YES "));
        assertEquals(ElicitResult.Action.DECLINE, answer("y"));
        assertEquals(ElicitResult.Action.DECLINE, answer(""));
        assertEquals(ElicitResult.Action.DECLINE, answer(null));
    }

    private ElicitResult.Action answer(String typed) {
        when(terminal.ask(anyString())).thenReturn(typed);
        return new ConsoleApproval(terminal).approve(mock(ElicitRequest.class)).action();
    }
}
