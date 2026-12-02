package com.project.concurrency;

import com.project.collection.CustomList;

public interface OccurrenceCounter<T> {
    int countOccurrences(CustomList<T> list, T target);
}