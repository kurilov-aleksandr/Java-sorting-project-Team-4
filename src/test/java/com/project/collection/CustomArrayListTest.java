package com.project.collection;

import com.project.model.Bus;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class CustomArrayListTest {

    @Test
    void shouldBeEmptyOnCreation() {
        CustomList<String> list = new CustomArrayList<>();

        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertEquals("[]", list.toString());
    }

    @Test
    void shouldThrowOnNegativeInitialCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new CustomArrayList<>(-1));
    }

    @Test
    void shouldGrowDynamicallyBeyondDefaultCapacity() {
        CustomList<Integer> list = new CustomArrayList<>(0);

        for (int i = 0; i < 100; i++) {
            list.add(i);
        }

        assertFalse(list.isEmpty());
        assertEquals(100, list.size());
        assertEquals(0, list.get(0));
        assertEquals(50, list.get(50));
        assertEquals(99, list.get(99));
    }

    @Test
    void shouldUpdateElementWithSet() {
        CustomList<String> list = new CustomArrayList<>(1);
        list.add("A");
        list.add("B");

        list.set(1, "C");

        assertEquals(2, list.size());
        assertEquals("A", list.get(0));
        assertEquals("C", list.get(1));
    }

    @Test
    void shouldThrowOnInvalidIndex() {
        CustomList<String> list = new CustomArrayList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(0, "X"));

        list.add("A");
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, "X"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(1, "X"));
    }

    @Test
    void shouldSupportForEachAndThrowAtIteratorEnd() {
        CustomList<String> list = new CustomArrayList<>();
        list.add("one");
        list.add("two");

        StringBuilder joined = new StringBuilder();
        for (String item : list) {
            joined.append(item).append(',');
        }
        assertEquals("one,two,", joined.toString());

        Iterator<String> iterator = list.iterator();
        assertTrue(iterator.hasNext());
        assertEquals("one", iterator.next());
        assertEquals("two", iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    void shouldSupportStreamApiAndCustomCollector() {
        CustomList<Bus> buses = IntStream.range(1, 25)
                .mapToObj(i -> new Bus.Builder()
                        .number("N" + i)
                        .model("ЛиАЗ-" + i)
                        .mileage(i * 1_000)
                        .build())
                .collect(CustomArrayList.toCustomList());

        assertEquals(24, buses.size());

        long highMileageCount = buses.stream()
                .filter(bus -> bus.getMileage() > 20_000)
                .count();
        assertEquals(4, highMileageCount);
    }

    @Test
    void shouldWorkWithParallelStreamCollector() {
        CustomList<Integer> numbers = IntStream.range(0, 1_000)
                .parallel()
                .boxed()
                .collect(CustomArrayList.toCustomList());

        assertEquals(1_000, numbers.size());
        assertEquals(0, numbers.get(0));
        assertEquals(999, numbers.get(999));
    }

    @Test
    void shouldSupportAddAllClearAndEquals() {
        CustomArrayList<String> first = new CustomArrayList<>();
        first.add("A");
        first.add("B");

        CustomArrayList<String> second = new CustomArrayList<>();
        second.addAll(first);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("[A, B]", second.toString());

        second.clear();
        assertTrue(second.isEmpty());
        assertEquals(0, second.size());
    }
}