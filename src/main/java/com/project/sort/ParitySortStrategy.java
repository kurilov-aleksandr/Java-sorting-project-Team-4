package com.project.sort;

import com.project.collection.CustomList;
import java.util.Comparator;
import java.util.function.ToIntFunction;

public class ParitySortStrategy<T> implements SortStrategy<T> {

    private final SortStrategy<T> delegate;
    private final ToIntFunction<T> keyExtractor;

    public ParitySortStrategy(SortStrategy<T> delegate, ToIntFunction<T> keyExtractor) {
        if (delegate == null) {
            throw new IllegalArgumentException("delegate must not be null");
        }
        if (keyExtractor == null) {
            throw new IllegalArgumentException("keyExtractor must not be null");
        }
        this.delegate = delegate;
        this.keyExtractor = keyExtractor;
    }

    @Override
    public void sort(CustomList<T> list, Comparator<T> comparator) {
        if (list == null) {
            throw new IllegalArgumentException("list must not be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("comparator must not be null");
        }
        Comparator<T> byParityThenValue = Comparator
                .comparingInt((T item) -> Math.abs(keyExtractor.applyAsInt(item)) % 2)
                .thenComparing(comparator);
        delegate.sort(list, byParityThenValue);
    }
}