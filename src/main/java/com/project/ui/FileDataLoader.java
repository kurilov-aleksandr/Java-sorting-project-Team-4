package com.project.ui;

import com.project.collection.CustomList;
import com.project.model.Bus;

@FunctionalInterface
public interface FileDataLoader {
    CustomList<Bus> load(String filePath, int size);
}