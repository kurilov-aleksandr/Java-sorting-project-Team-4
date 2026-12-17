package com.project.sort;

import com.project.collection.CustomList;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static com.project.sort.SortStrategyCommonTest.listOf;
import static com.project.sort.SortStrategyCommonTest.toList;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ParitySortStrategyTest {

    private final ParitySortStrategy<Integer> strategy =
            new ParitySortStrategy<>(new QuickSortStrategy<>(), Integer::intValue);

    @Test
    void sortsOnlyEvenElements_keepsOddInPlace() {
        // Пример из ТЗ: [5, 8, 3, 2, 7, 4] → [5, 2, 3, 4, 7, 8]
        CustomList<Integer> list = listOf(5, 8, 3, 2, 7, 4);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(5, 2, 3, 4, 7, 8), toList(list));
    }

    @Test
    void handlesDuplicatesAmongEvens() {
        CustomList<Integer> list = listOf(1, 2, 2, 3, 4, 4, 2);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 2, 3, 2, 4, 4), toList(list));
    }

    @Test
    void alreadySortedInput_staysUnchanged() {
        // чётные 2, 4, 6 — уже в порядке; нечётные 1, 3, 5 — на местах
        CustomList<Integer> list = listOf(1, 2, 3, 4, 5, 6);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4, 5, 6), toList(list));
    }

    @Test
    void reverseOrderOnEvensOnly() {
        CustomList<Integer> list = listOf(1, 2, 3, 4, 5, 6);

        strategy.sort(list, Comparator.reverseOrder());

        assertEquals(List.of(1, 6, 3, 4, 5, 2), toList(list));
    }

    @Test
    void allOddElements_stayUnchanged() {
        CustomList<Integer> list = listOf(7, 3, 9, 1, 5);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(7, 3, 9, 1, 5), toList(list));
    }
}