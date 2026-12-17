package com.project.sort;

import com.project.collection.CustomList;
import java.util.Comparator;

public class MergeSortStrategy<T> implements SortStrategy<T> {

    @Override
    @SuppressWarnings("unchecked")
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
        T[] auxiliary = (T[]) new Object[size];
        mergeSort(list, auxiliary, 0, size - 1, comparator);
    }

    private void mergeSort(CustomList<T> list, T[] auxiliary,
                           int low, int high, Comparator<T> comparator) {
        if (low >= high) {
            return;
        }
        int mid = (low + high) >>> 1;
        mergeSort(list, auxiliary, low, mid, comparator);
        mergeSort(list, auxiliary, mid + 1, high, comparator);
        merge(list, auxiliary, low, mid, high, comparator);
    }

    private void merge(CustomList<T> list, T[] auxiliary,
                       int low, int mid, int high, Comparator<T> comparator) {
        for (int index = low; index <= high; index++) {
            auxiliary[index] = list.get(index);
        }
        int left = low;
        int right = mid + 1;
        for (int index = low; index <= high; index++) {
            if (left > mid) {
                list.set(index, auxiliary[right++]);
            } else if (right > high) {
                list.set(index, auxiliary[left++]);
            } else if (comparator.compare(auxiliary[left], auxiliary[right]) <= 0) {
                list.set(index, auxiliary[left++]);
            } else {
                list.set(index, auxiliary[right++]);
            }
        }
    }
}