package com.project.sort;

import com.project.collection.CustomList;
import java.util.Comparator;

public class QuickSortStrategy<T> implements SortStrategy<T> {

    @Override
    public void sort(CustomList<T> list, Comparator<T> comparator) {
        if (list == null) {
            throw new IllegalArgumentException("list must not be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("comparator must not be null");
        }
        if (list.size() > 1) {
            quickSort(list, 0, list.size() - 1, comparator);
        }
    }

    private void quickSort(CustomList<T> list, int low, int high, Comparator<T> comparator) {
        while (low < high) {
            int mid = low + (high - low) / 2;
            int medianIndex = medianOfThreeIndex(list, low, mid, high, comparator);
            SortUtils.swap(list, medianIndex, low);

            int[] equalRange = partition3(list, low, high, comparator);

            int leftSize = equalRange[0] - low;
            int rightSize = high - equalRange[1];

            if (leftSize < rightSize) {
                quickSort(list, low, equalRange[0] - 1, comparator);
                low = equalRange[1] + 1;
            } else {
                quickSort(list, equalRange[1] + 1, high, comparator);
                high = equalRange[0] - 1;
            }
        }
    }

    private int medianOfThreeIndex(CustomList<T> list, int low, int mid, int high,
                                   Comparator<T> comparator) {
        T first = list.get(low);
        T second = list.get(mid);
        T third = list.get(high);

        if (comparator.compare(first, second) > 0) {
            if (comparator.compare(second, third) > 0) {
                return mid;
            } else if (comparator.compare(first, third) > 0) {
                return high;
            } else {
                return low;
            }
        } else {
            if (comparator.compare(first, third) > 0) {
                return low;
            } else if (comparator.compare(second, third) > 0) {
                return high;
            } else {
                return mid;
            }
        }
    }

    private int[] partition3(CustomList<T> list, int low, int high, Comparator<T> comparator) {
        T pivot = list.get(low);
        int lt = low;
        int current = low + 1;
        int gt = high;

        while (current <= gt) {
            int cmp = comparator.compare(list.get(current), pivot);
            if (cmp < 0) {
                SortUtils.swap(list, lt++, current++);
            } else if (cmp > 0) {
                SortUtils.swap(list, current, gt--);
            } else {
                current++;
            }
        }
        return new int[]{lt, gt};
    }
}