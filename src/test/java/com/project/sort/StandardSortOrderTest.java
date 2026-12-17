package com.project.sort;

import com.project.collection.CustomList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Comparator;
import java.util.List;

import static com.project.sort.SortStrategyCommonTest.listOf;
import static com.project.sort.SortStrategyCommonTest.toList;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StandardSortOrderTest {

    @ParameterizedTest(name = "{0}: обычные данные")
    @MethodSource("com.project.sort.SortStrategies#standardOnly")
    void sortsRandomData(String name, SortStrategy<Integer> strategy) {
        CustomList<Integer> list = listOf(7, 2, 9, 1, 8, 3, 6, 4, 5, 0);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), toList(list));
    }

    @ParameterizedTest(name = "{0}: дубликаты")
    @MethodSource("com.project.sort.SortStrategies#standardOnly")
    void sortsDuplicates(String name, SortStrategy<Integer> strategy) {
        CustomList<Integer> list = listOf(3, 1, 3, 2, 1, 3);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(1, 1, 2, 3, 3, 3), toList(list));
    }

    @ParameterizedTest(name = "{0}: уже отсортированный")
    @MethodSource("com.project.sort.SortStrategies#standardOnly")
    void keepsSortedList(String name, SortStrategy<Integer> strategy) {
        CustomList<Integer> list = listOf(1, 2, 3, 4, 5);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4, 5), toList(list));
    }

    @ParameterizedTest(name = "{0}: обратный порядок")
    @MethodSource("com.project.sort.SortStrategies#standardOnly")
    void sortsReversedList(String name, SortStrategy<Integer> strategy) {
        CustomList<Integer> list = listOf(5, 4, 3, 2, 1);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4, 5), toList(list));
    }
}