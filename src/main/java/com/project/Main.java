package com.project;

import com.project.concurrency.ParallelOccurrenceCounter;
import com.project.file.BinarySearch;
import com.project.file.CsvBusFileExporter;
import com.project.file.FileCsvDataFiller;
import com.project.input.ManualBusDataFiller;
import com.project.input.RandomBusDataFiller;
import com.project.model.Bus;
import com.project.sort.MergeSortStrategy;
import com.project.sort.ParitySortStrategy;
import com.project.sort.QuickSortStrategy;
import com.project.ui.ConsoleMenu;
import com.project.ui.MenuDependencies;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            MenuDependencies dependencies = createDependencies(scanner);
            ConsoleMenu menu = new ConsoleMenu(dependencies, scanner, System.out);
            menu.start();
        }
    }

    public static MenuDependencies createDependencies(Scanner scanner) {
        return MenuDependencies.builder()
                // Участник 2: ввод, генерация и валидация
                .manualFiller(new ManualBusDataFiller(scanner))
                .randomFiller(new RandomBusDataFiller())

                // Участник 3: стратегии сортировки и Доп 1
                .addSortStrategy("MergeSort", new MergeSortStrategy<>())
                .addSortStrategy("QuickSort", new QuickSortStrategy<>())
                .evenMileageSortStrategy(
                        new ParitySortStrategy<>(new MergeSortStrategy<>(), Bus::getMileage)
                )

                // Участник 4: CSV, бинарный поиск, Доп 2 и Доп 4
                .fileDataLoader((path, size) -> new FileCsvDataFiller(Path.of(path)).fill(size))
                .busSearcher(BinarySearch::findIndex)
                .fileExporter(new CsvBusFileExporter())
                .occurrenceCounter(new ParallelOccurrenceCounter<>())
                .build();
    }
}