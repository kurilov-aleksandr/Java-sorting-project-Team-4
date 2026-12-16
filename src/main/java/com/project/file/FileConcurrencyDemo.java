package com.project.file;

import com.project.collection.CustomList;
import com.project.concurrency.ParallelOccurrenceCounter;
import com.project.model.Bus;
import com.project.model.BusComparators;

import java.nio.file.Path;

public final class FileConcurrencyDemo {

    private FileConcurrencyDemo() {
    }

    public static void main(String[] args) {
        Path input = Path.of(
                args.length > 0 ? args[0] : "buses.csv");

        System.out.println("Читаем: " + input.toAbsolutePath());

        CustomList<Bus> buses =
                new FileCsvDataFiller(input).fill(100);

        System.out.println("Загружено автобусов: " + buses.size());

        for (Bus bus : buses) {
            System.out.println(bus);
        }

        if (buses.isEmpty()) {
            return;
        }

        // Для этого примера входной файл уже должен быть отсортирован.
        for (int i = 1; i < buses.size(); i++) {
            if (BusComparators.BY_ALL_FIELDS.compare(
                    buses.get(i - 1), buses.get(i)) > 0) {

                throw new IllegalArgumentException(
                        "Для бинарного поиска данные должны быть отсортированы по BY_ALL_FIELDS");
            }
        }

        Bus target = buses.get(0);

        int index = BinarySearch.findIndex(
                buses, target, BusComparators.BY_ALL_FIELDS);

        System.out.println("Индекс найденного автобуса: " + index);

        CsvBusFileExporter exporter = new CsvBusFileExporter();

        exporter.appendToFile("buses-result.csv", buses);
        exporter.appendTextToFile(
                "search-results.txt", "Индекс: " + index + "; найден: " + buses.get(index));

        ParallelOccurrenceCounter<Bus> counter =
                new ParallelOccurrenceCounter<>(4);

        counter.countAndPrint(buses, target);

        System.out.println("Результаты дописаны в файлы.");
    }
}