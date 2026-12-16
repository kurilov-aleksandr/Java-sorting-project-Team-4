package com.project.file;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.model.Bus;
import com.project.model.BusComparators;
import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BinarySearchTest {

    @Test
    void shouldFindFirstMiddleAndLastElements() {
        CustomList<Bus> list = buses(
                bus("A123BC", "ЛиАЗ", 10),
                bus("B456DE", "ПАЗ", 20),
                bus("C789FG", "МАЗ", 30));

        assertEquals(0, BinarySearch.findIndex(
                list, bus("X", "X", 10), BusComparators.BY_MILEAGE));
        assertEquals(1, BinarySearch.findIndex(
                list, bus("X", "X", 20), BusComparators.BY_MILEAGE));
        assertEquals(2, BinarySearch.findIndex(
                list, bus("X", "X", 30), BusComparators.BY_MILEAGE));
    }

    @Test
    void shouldReturnMinusOneForMissingValues() {
        CustomList<Bus> list = buses(
                bus("A123BC", "ЛиАЗ", 10),
                bus("B456DE", "ПАЗ", 20),
                bus("C789FG", "МАЗ", 30));

        assertEquals(-1, BinarySearch.findIndex(
                list, bus("X", "X", 0), BusComparators.BY_MILEAGE));
        assertEquals(-1, BinarySearch.findIndex(
                list, bus("X", "X", 15), BusComparators.BY_MILEAGE));
        assertEquals(-1, BinarySearch.findIndex(
                list, bus("X", "X", 40), BusComparators.BY_MILEAGE));
    }

    @Test
    void shouldHandleEmptyAndSingleElementCollections() {
        CustomList<Bus> empty = buses();
        Bus target = bus("A123BC", "ЛиАЗ", 10);

        assertEquals(-1, BinarySearch.findIndex(
                empty, target, BusComparators.BY_ALL_FIELDS));

        CustomList<Bus> single = buses(target);

        assertEquals(0, BinarySearch.findIndex(
                single, target, BusComparators.BY_ALL_FIELDS));
        assertEquals(-1, BinarySearch.findIndex(
                single, bus("B456DE", "ПАЗ", 20),
                BusComparators.BY_ALL_FIELDS));
    }

    @Test
    void shouldReturnFirstIndexAmongDuplicates() {
        CustomList<Bus> list = buses(
                bus("A123BC", "ЛиАЗ", 10),
                bus("B456DE", "ПАЗ", 20),
                bus("C789FG", "МАЗ", 20),
                bus("D111AA", "ЛиАЗ", 20),
                bus("E222BB", "ПАЗ", 30));

        assertEquals(1, BinarySearch.findIndex(
                list, bus("X", "X", 20), BusComparators.BY_MILEAGE));
    }

    @Test
    void shouldUseComparatorInsteadOfEquals() {
        CustomList<Bus> list = buses(
                bus("A123BC", "ЛиАЗ", 100),
                bus("B456DE", "ПАЗ", 200));

        Bus target = bus("Другой номер", "лиаз", 999);

        assertEquals(0, BinarySearch.findIndex(
                list, target, BusComparators.BY_MODEL));
    }

    @Test
    void shouldSearchUsingAllThreeFields() {
        CustomList<Bus> list = buses(
                bus("A123BC", "ЛиАЗ", 10),
                bus("A123BC", "ЛиАЗ", 20),
                bus("A123BC", "МАЗ", 0),
                bus("B456DE", "ПАЗ", 0));

        assertEquals(1, BinarySearch.findIndex(
                list,
                bus("A123BC", "ЛиАЗ", 20),
                BusComparators.BY_ALL_FIELDS));
    }

    @Test
    void shouldRejectNullArguments() {
        Bus target = bus("A123BC", "ЛиАЗ", 10);

        assertThrows(NullPointerException.class,
                () -> BinarySearch.findIndex(
                        null, target, BusComparators.BY_ALL_FIELDS));

        assertThrows(NullPointerException.class,
                () -> BinarySearch.findIndex(
                        buses(target), target, null));
    }

    private CustomList<Bus> buses(Bus... values) {
        return Stream.of(values)
                .collect(CustomArrayList.toCustomList());
    }

    private Bus bus(String number, String model, int mileage) {
        return Bus.builder()
                .number(number)
                .model(model)
                .mileage(mileage)
                .build();
    }
}