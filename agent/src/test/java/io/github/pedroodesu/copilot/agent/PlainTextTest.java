package io.github.pedroodesu.copilot.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PlainTextTest {

    @Test
    void removesMarkdownMarks() {
        assertEquals("Orders\n- SO-1001 is BOOKED, see docs (http://x)",
                PlainText.of("## Orders\n* **SO-1001** is `BOOKED`, see [docs](http://x)"));
        assertEquals("Order | Total\nSO-1001 | 10.00",
                PlainText.of("| Order | Total |\n|---|---:|\n| SO-1001 | 10.00 |"));
        assertEquals("very late", PlainText.of("```\n*very* late\n```"));
    }

    @Test
    void keepsOrdinaryText() {
        String text = "Status ON_HOLD: 2 * 3 * 4\n- item\n1. first";
        assertEquals(text, PlainText.of(text));
        assertEquals("", PlainText.of(null));
    }
}
