package io.github.pedroodesu.copilot.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class SpecialistTest {

    @Test
    void eachActionBelongsToOneAgent() {
        assertEquals(List.of(Specialist.SALES), owners("create_order"));
        assertEquals(List.of(Specialist.SALES), owners("book_order"));
        assertEquals(List.of(Specialist.SALES), owners("cancel_order"));
        assertEquals(List.of(Specialist.WAREHOUSE), owners("ship_order"));
        assertEquals(List.of(Specialist.FINANCE), owners("invoice_order"));
        assertEquals(List.of(Specialist.FINANCE), owners("pay_invoice"));
    }

    private static List<Specialist> owners(String tool) {
        return Arrays.stream(Specialist.values())
                .filter(specialist -> specialist.tools().contains(tool))
                .toList();
    }
}
