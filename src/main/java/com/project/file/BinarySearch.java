package com.project.file;

import com.project.collection.CustomList;

import java.util.Comparator;
import java.util.Objects;

public final class BinarySearch {

    private BinarySearch() {
    }

    /**
     * Возвращает индекс первого совпадения или -1.
     * Коллекция должна быть полностью отсортирована
     * по переданному компаратору.
     * Совпадение определяется результатом compare == 0.
     */

    public static <T> int findIndex(
            CustomList<T> list,
            T target,
            Comparator<? super T> comparator) {

        Objects.requireNonNull(list, "Коллекция не задана");
        Objects.requireNonNull(comparator, "Компаратор не задан");

        int left = 0;
        int right = list.size() - 1;
        int result = -1;

        while (left <= right) {
            int middle = left + (right - left) / 2;
            int comparison = comparator.compare(
                    list.get(middle), target);

            if (comparison < 0) {
                left = middle + 1;
            } else if (comparison > 0) {
                right = middle - 1;
            } else {
                result = middle;
                right = middle - 1;
            }
        }

        return result;
    }
}