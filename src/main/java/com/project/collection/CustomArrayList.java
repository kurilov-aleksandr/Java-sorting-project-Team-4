package com.project.collection;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Stream;

public class CustomArrayList<T> implements CustomList<T> {
    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elements;
    private int size;

    public CustomArrayList() {
        this.elements = new Object[DEFAULT_CAPACITY];
    }

    public CustomArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Начальная ёмкость не может быть отрицательной: " + initialCapacity);
        }
        this.elements = new Object[initialCapacity];
    }

    @Override
    public void add(T element) {
        ensureCapacity(size + 1);
        elements[size++] = element;
    }

    public void addAll(CustomList<? extends T> other) {
        if (other == null) {
            throw new IllegalArgumentException("Коллекция для добавления не может быть null");
        }
        int otherSize = other.size();
        ensureCapacity(size + otherSize);
        for (int i = 0; i < otherSize; i++) {
            elements[size++] = other.get(i);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) elements[index];
    }

    @Override
    public void set(int index, T element) {
        checkIndex(index);
        elements[index] = element;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        Arrays.fill(elements, 0, size, null);
        size = 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Stream<T> stream() {
        return Arrays.stream(elements, 0, size).map(element -> (T) element);
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("Достигнут конец списка");
                }
                return (T) elements[cursor++];
            }
        };
    }

    public static <T> Collector<T, ?, CustomList<T>> toCustomList() {
        return Collector.<T, CustomArrayList<T>, CustomList<T>>of(
                CustomArrayList::new,
                CustomArrayList::add,
                (left, right) -> {
                    left.addAll(right);
                    return left;
                },
                list -> list);
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= elements.length) {
            return;
        }
        int newCapacity = elements.length == 0
                ? DEFAULT_CAPACITY
                : elements.length + Math.max(1, elements.length >> 1);
        if (newCapacity < minCapacity) {
            newCapacity = minCapacity;
        }
        elements = Arrays.copyOf(elements, newCapacity);
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Индекс " + index + " вне границ [0, " + (size - 1) + "]");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CustomList<?> other)) {
            return false;
        }
        if (this.size != other.size()) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (!Objects.equals(elements[i], other.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = 1;
        for (int i = 0; i < size; i++) {
            result = 31 * result + Objects.hashCode(elements[i]);
        }
        return result;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        return sb.append(']').toString();
    }
}