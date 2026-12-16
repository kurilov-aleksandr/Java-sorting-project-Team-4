package com.project;

import com.project.ui.ConsoleMenu;
import com.project.ui.MenuDependencies;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            MenuDependencies dependencies = MenuDependencies.builder()
                    // TODO (Участник 2): подключить реализации DataFiller<Bus>
                    // .manualFiller(new ManualBusDataFiller(scanner))м
                    // .randomFiller(new RandomBusDataFiller())

                    // TODO (Участник 3): подключить реализации SortStrategy<Bus> и Доп 1
                    // .addSortStrategy("MergeSort", new MergeSortStrategy<>())
                    // .addSortStrategy("QuickSort", new QuickSortStrategy<>())
                    // .evenMileageSortStrategy(new EvenMileageSortStrategy<>())

                    // TODO (Участник 4): подключить CSV-чтение, бинарный поиск, Доп 2 и Доп 4
                    // .fileDataLoader((path, size) -> new FileCsvDataFiller(path).fill(size))
                    // .busSearcher(new BinaryBusSearcher()::search)
                    // .fileExporter(new BusFileExporter())
                    // .occurrenceCounter(new MultithreadedOccurrenceCounter<>())
                    .build();

            ConsoleMenu menu = new ConsoleMenu(dependencies, scanner, System.out);
            menu.start();
        }
    }
}