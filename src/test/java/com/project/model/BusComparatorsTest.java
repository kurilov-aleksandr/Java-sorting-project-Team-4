package com.project.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BusComparatorsTest {

    private final Bus busA = new Bus.Builder().number("А100АА").model("ЛиАЗ").mileage(10_000).build();
    private final Bus busB = new Bus.Builder().number("Б200ББ").model("МАЗ").mileage(50_000).build();

    @Test
    void shouldCompareByNumberCaseInsensitively() {
        Bus sameNumberLower = new Bus.Builder().number("а100аа").model("ПАЗ").mileage(99_000).build();

        assertTrue(BusComparators.BY_NUMBER.compare(busA, busB) < 0);
        assertTrue(BusComparators.BY_NUMBER.compare(busB, busA) > 0);
        assertEquals(0, BusComparators.BY_NUMBER.compare(busA, sameNumberLower));
    }

    @Test
    void shouldCompareByModelCaseInsensitively() {
        Bus sameModelLower = new Bus.Builder().number("В300ВВ").model("лиаз").mileage(0).build();

        assertTrue(BusComparators.BY_MODEL.compare(busA, busB) < 0);
        assertTrue(BusComparators.BY_MODEL.compare(busB, busA) > 0);
        assertEquals(0, BusComparators.BY_MODEL.compare(busA, sameModelLower));
    }

    @Test
    void shouldCompareByMileage() {
        Bus sameMileage = new Bus.Builder().number("В300ВВ").model("ПАЗ").mileage(10_000).build();

        assertTrue(BusComparators.BY_MILEAGE.compare(busA, busB) < 0);
        assertTrue(BusComparators.BY_MILEAGE.compare(busB, busA) > 0);
        assertEquals(0, BusComparators.BY_MILEAGE.compare(busA, sameMileage));
    }

    @Test
    void shouldBreakTiesWithCompositeComparator() {
        Bus sameNumberDifferentModel = new Bus.Builder().number("А100АА").model("МАЗ").mileage(10_000).build();
        Bus sameNumberAndModelHigherMileage = new Bus.Builder().number("А100АА").model("ЛиАЗ").mileage(20_000).build();
        Bus exactCopy = new Bus.Builder().number("А100АА").model("ЛиАЗ").mileage(10_000).build();

        assertTrue(BusComparators.BY_ALL_FIELDS.compare(busA, sameNumberDifferentModel) < 0);
        assertTrue(BusComparators.BY_ALL_FIELDS.compare(busA, sameNumberAndModelHigherMileage) < 0);
        assertEquals(0, BusComparators.BY_ALL_FIELDS.compare(busA, exactCopy));
    }
}