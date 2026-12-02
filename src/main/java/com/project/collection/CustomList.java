package com.project.collection;

import java.util.stream.Stream;

public interface CustomList<T> extends Iterable<T> {
    void add(T element);

    T get(int index);

    void set(int index, T element);

    int size();

    boolean isEmpty();

    Stream<T> stream();
}