package io.github.pedroodesu.copilot.agent;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ErrorsTest {

    @Test
    void explainsARateLimit() {
        RuntimeException wrapped = new RuntimeException("failed", new RuntimeException("429: quota"));
        assertTrue(Errors.describe(wrapped).startsWith("The model provider's rate limit"));
    }

    @Test
    void keepsOtherErrorsAndWarnsAboutChanges() {
        String message = Errors.describe(new IllegalStateException("boom"));
        assertTrue(message.startsWith("Error: boom"));
        assertTrue(message.contains("check it in the ERP"));
    }
}
