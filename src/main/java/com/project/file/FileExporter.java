package com.project.file;

import com.project.collection.CustomList;

public interface FileExporter<T> {
    void appendToFile(String filePath, CustomList<T> data);

    void appendTextToFile(String filePath, String text);
}