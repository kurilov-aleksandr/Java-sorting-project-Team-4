package com.project.sort;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

final class SortStrategies {
    private SortStrategies() { }

    static Stream<Arguments> all() {
        return Stream.of(
                Arguments.of("QuickSort", new QuickSortStrategy<Integer>()),
                Arguments.of("MergeSort", new MergeSortStrategy<Integer>()),
                Arguments.of("ParitySort(QuickSort)",
                        new ParitySortStrategy<>(new QuickSortStrategy<>(), Integer::intValue)),
                Arguments.of("ParitySort(MergeSort)",
                        new ParitySortStrategy<>(new MergeSortStrategy<>(), Integer::intValue))
        );
    }

    static Stream<Arguments> standardOnly() {
        return Stream.of(
                Arguments.of("QuickSort", new QuickSortStrategy<Integer>()),
                Arguments.of("MergeSort", new MergeSortStrategy<Integer>())
        );
    }
}