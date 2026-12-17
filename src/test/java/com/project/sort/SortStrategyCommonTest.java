package com.project.sort;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortStrategyCommonTest {

    @ParameterizedTest(name = "{0}: пустой список")
    @MethodSource("com.project.sort.SortStrategies#all")
    void handlesEmptyList(String name, SortStrategy<Integer> strategy) {
        CustomList<Integer> list = listOf();

        strategy.sort(list, Comparator.naturalOrder());

        assertTrue(list.isEmpty());
    }

    @ParameterizedTest(name = "{0}: один элемент")
    @MethodSource("com.project.sort.SortStrategies#all")
    void handlesSingleElement(String name, SortStrategy<Integer> strategy) {
        CustomList<Integer> list = listOf(42);

        strategy.sort(list, Comparator.naturalOrder());

        assertEquals(List.of(42), toList(list));
    }

    @ParameterizedTest(name = "{0}: null list → IllegalArgumentException")
    @MethodSource("com.project.sort.SortStrategies#all")
    void rejectsNullList(String name, SortStrategy<Integer> strategy) {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.sort(null, Comparator.naturalOrder()));
    }

    @ParameterizedTest(name = "{0}: null comparator → IllegalArgumentException")
    @MethodSource("com.project.sort.SortStrategies#all")
    void rejectsNullComparator(String name, SortStrategy<Integer> strategy) {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.sort(listOf(1, 2, 3), null));
    }

    // --- helpers ---

    static CustomList<Integer> listOf(Integer... values) {
        CustomList<Integer> list = new CustomArrayList<>();
        for (Integer value : values) {
            list.add(value);
        }
        return list;
    }

    static List<Integer> toList(CustomList<Integer> list) {
        return list.stream().toList();
    }
}