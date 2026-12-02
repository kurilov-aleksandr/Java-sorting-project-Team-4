package com.project.sort;

import com.project.collection.CustomList;
import java.util.Comparator;

public interface SortStrategy<T> {
    void sort(CustomList<T> list, Comparator<T> comparator);
}