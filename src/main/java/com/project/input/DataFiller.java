package com.project.input;

import com.project.collection.CustomList;

public interface DataFiller<T> {
    CustomList<T> fill(int size);
}