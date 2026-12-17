package com.project.sort;

import com.project.collection.CustomList;

final class SortUtils {
    private SortUtils() { }

    static <T> void swap(CustomList<T> list, int i, int j) {
        if (i == j) {
            return;
        }
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}