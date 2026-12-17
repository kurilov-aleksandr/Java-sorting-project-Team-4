package com.project.ui;

import com.project.collection.CustomList;
import com.project.model.Bus;

import java.util.Comparator;

@FunctionalInterface
public interface BusSearcher {
    /**
     * Выполняет поиск автобуса в отсортированной коллекции.
     *
     * @return индекс найденного элемента или отрицательное число, если элемент не
     *         найден
     */
    int search(CustomList<Bus> sortedList, Bus target, Comparator<Bus> comparator);
}