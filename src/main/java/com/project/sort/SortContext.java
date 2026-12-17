package com.project.sort;

import com.project.collection.CustomList;
import java.util.Comparator;

public class SortContext<T> {

    private SortStrategy<T> strategy;

    public SortContext(SortStrategy<T> strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(SortStrategy<T> strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("strategy must not be null");
        }
        this.strategy = strategy;
    }

    public SortStrategy<T> getStrategy() {
        return strategy;
    }

    public void sort(CustomList<T> list, Comparator<T> comparator) {
        if (list == null) {
            throw new IllegalArgumentException("list must not be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("comparator must not be null");
        }
        strategy.sort(list, comparator);
    }
}