package com.project.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BusTest {

    @Test
    void shouldBuildValidBusAndTrimStrings() {
        Bus bus = new Bus.Builder()
                .number("  А123ВС  ")
                .model("  ЛиАЗ-5292 ")
                .mileage(150_000)
                .build();

        assertEquals("А123ВС", bus.getNumber());
        assertEquals("ЛиАЗ-5292", bus.getModel());
        assertEquals(150_000, bus.getMileage());
    }

    @Test
    void shouldAllowBoundaryMileageValues() {
        Bus minMileageBus = Bus.builder()
                .number("01")
                .model("МАЗ-203")
                .mileage(Bus.MIN_MILEAGE)
                .build();
        Bus maxMileageBus = Bus.builder()
                .number("02")
                .model("МАЗ-203")
                .mileage(Bus.MAX_MILEAGE)
                .build();

        assertEquals(0, minMileageBus.getMileage());
        assertEquals(2_000_000, maxMileageBus.getMileage());
    }

    @Test
    void shouldThrowWhenNumberIsInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bus.Builder().number(null).model("ЛиАЗ").mileage(100).build());
        assertThrows(IllegalArgumentException.class,
                () -> new Bus.Builder().number("   ").model("ЛиАЗ").mileage(100).build());
    }

    @Test
    void shouldThrowWhenModelIsInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bus.Builder().number("42А").model(null).mileage(100).build());
        assertThrows(IllegalArgumentException.class,
                () -> new Bus.Builder().number("42А").model("").mileage(100).build());
    }

    @Test
    void shouldThrowWhenMileageIsOutOfRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bus.Builder().number("42А").model("ЛиАЗ").mileage(-1).build());
        assertThrows(IllegalArgumentException.class,
                () -> new Bus.Builder().number("42А").model("ЛиАЗ").mileage(2_000_001).build());
    }

    @Test
    void shouldSatisfyEqualsAndHashCodeContract() {
        Bus bus1 = new Bus.Builder().number("42А").model("ЛиАЗ-5292").mileage(50_000).build();
        Bus bus2 = new Bus.Builder().number("42А").model("ЛиАЗ-5292").mileage(50_000).build();
        Bus differentNumber = new Bus.Builder().number("99Б").model("ЛиАЗ-5292").mileage(50_000).build();
        Bus differentModel = new Bus.Builder().number("42А").model("ПАЗ").mileage(50_000).build();
        Bus differentMileage = new Bus.Builder().number("42А").model("ЛиАЗ-5292").mileage(60_000).build();

        assertEquals(bus1, bus1);
        assertEquals(bus1, bus2);
        assertEquals(bus2, bus1);
        assertEquals(bus1.hashCode(), bus2.hashCode());

        assertNotEquals(bus1, differentNumber);
        assertNotEquals(bus1, differentModel);
        assertNotEquals(bus1, differentMileage);
        assertNotEquals(bus1, null);
        assertNotEquals(bus1, "Bus");
    }

    @Test
    void shouldFormatToStringWithAllFields() {
        Bus bus = new Bus.Builder().number("А123ВС").model("ЛиАЗ-5292").mileage(150_000).build();
        String text = bus.toString();

        assertTrue(text.contains("А123ВС"));
        assertTrue(text.contains("ЛиАЗ-5292"));
        assertTrue(text.contains("150000"));
    }
}