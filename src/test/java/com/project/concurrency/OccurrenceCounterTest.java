package com.project.concurrency;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.model.Bus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(10)
class OccurrenceCounterTest {

    @Test
    void shouldCountEqualObjectsAcrossUnevenPartitionsRepeatedly() {
        int size = 10003;

        CustomList<Bus> list = IntStream.range(0, size)
                .mapToObj(i -> bus(i % 3 == 0 ? 100 : 200))
                .collect(CustomArrayList.toCustomList());

        ParallelOccurrenceCounter<Bus> counter =
                new ParallelOccurrenceCounter<>(4);

        int expected = (size + 2) / 3;

        for (int attempt = 0; attempt < 5; attempt++) {
            assertEquals(expected,
                    counter.countOccurrences(list, bus(100)));
        }
    }

    @Test
    void shouldHandleMoreThreadsThanElements() {
        CustomList<Bus> list = Stream.of(bus(100), bus(100))
                .collect(CustomArrayList.toCustomList());

        ParallelOccurrenceCounter<Bus> counter =
                new ParallelOccurrenceCounter<>(8);

        assertEquals(2, counter.countOccurrences(list, bus(100)));
    }

    @Test
    void shouldHandleEmptyCollectionAndMissingTarget() {
        ParallelOccurrenceCounter<Bus> counter =
                new ParallelOccurrenceCounter<>(2);

        CustomList<Bus> empty = new CustomArrayList<>();

        assertEquals(0, counter.countOccurrences(empty, bus(100)));

        CustomList<Bus> list = Stream.of(bus(200))
                .collect(CustomArrayList.toCustomList());

        assertEquals(0, counter.countOccurrences(list, bus(100)));
        assertEquals(1, counter.countOccurrences(list, bus(200)));
    }

    @Test
    void shouldCountNullValues() {
        CustomList<String> list = Stream.<String>of(null, "x", null)
                .collect(CustomArrayList.toCustomList());

        ParallelOccurrenceCounter<String> counter =
                new ParallelOccurrenceCounter<>(3);

        assertEquals(2, counter.countOccurrences(list, null));
    }

    @Test
    void shouldRejectInvalidThreadCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new ParallelOccurrenceCounter<Bus>(0));

        assertThrows(IllegalArgumentException.class,
                () -> new ParallelOccurrenceCounter<Bus>(-1));
    }

    @Test
    void shouldRejectNullCollection() {
        ParallelOccurrenceCounter<Bus> counter =
                new ParallelOccurrenceCounter<>(2);

        assertThrows(NullPointerException.class,
                () -> counter.countOccurrences(null, bus(100)));
    }

    @Test
    void shouldPreserveCallerInterruption() {
        ParallelOccurrenceCounter<Bus> counter =
                new ParallelOccurrenceCounter<>(2);

        CustomList<Bus> list = Stream.of(bus(100))
                .collect(CustomArrayList.toCustomList());

        Thread.currentThread().interrupt();

        try {
            assertThrows(IllegalStateException.class,
                    () -> counter.countOccurrences(list, bus(100)));

            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void shouldPrintResultToConsole() {
        CustomList<Bus> list = Stream.of(bus(100), bus(100))
                .collect(CustomArrayList.toCustomList());

        ParallelOccurrenceCounter<Bus> counter =
                new ParallelOccurrenceCounter<>(2);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try (PrintStream temporary =
                     new PrintStream(
                             output, true, StandardCharsets.UTF_8)) {

            System.setOut(temporary);

            assertEquals(2, counter.countAndPrint(list, bus(100)));

        } finally {
            System.setOut(original);
        }

        assertTrue(output.toString(StandardCharsets.UTF_8)
                .contains("Количество вхождений: 2"));
    }

    private Bus bus(int mileage) {
        return Bus.builder()
                .number("A123BC")
                .model("ЛиАЗ")
                .mileage(mileage)
                .build();
    }
}