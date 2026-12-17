package com.project.sort;

import com.project.collection.CustomArrayList;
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

        int size = list.size();
        if (size < 2) {
            return;
        }

        CustomList<T> evenElements = new CustomArrayList<>();
        int[] evenIndices = new int[size];
        int evenCount = 0;

        for (int index = 0; index < size; index++) {
            T element = list.get(index);
            if (keyExtractor.applyAsInt(element) % 2 == 0) {
                evenElements.add(element);
                evenIndices[evenCount] = index;
                evenCount++;
            }
        }

        if (evenCount < 2) {
            return;
        }

        delegate.sort(evenElements, comparator);

        for (int i = 0; i < evenCount; i++) {
            list.set(evenIndices[i], evenElements.get(i));
        }
    }
}