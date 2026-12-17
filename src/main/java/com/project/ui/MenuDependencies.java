package com.project.ui;

import com.project.concurrency.OccurrenceCounter;
import com.project.file.FileExporter;
import com.project.input.DataFiller;
import com.project.model.Bus;
import com.project.sort.SortStrategy;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MenuDependencies {
    private final DataFiller<Bus> manualFiller;
    private final DataFiller<Bus> randomFiller;
    private final FileDataLoader fileDataLoader;
    private final Map<String, SortStrategy<Bus>> sortStrategies;
    private final SortStrategy<Bus> evenMileageSortStrategy;
    private final BusSearcher busSearcher;
    private final FileExporter<Bus> fileExporter;
    private final OccurrenceCounter<Bus> occurrenceCounter;

    private MenuDependencies(Builder builder) {
        this.manualFiller = builder.manualFiller;
        this.randomFiller = builder.randomFiller;
        this.fileDataLoader = builder.fileDataLoader;
        this.sortStrategies = Collections.unmodifiableMap(new LinkedHashMap<>(builder.sortStrategies));
        this.evenMileageSortStrategy = builder.evenMileageSortStrategy;
        this.busSearcher = builder.busSearcher;
        this.fileExporter = builder.fileExporter;
        this.occurrenceCounter = builder.occurrenceCounter;
    }

    public static Builder builder() {
        return new Builder();
    }

    public DataFiller<Bus> getManualFiller() {
        return manualFiller;
    }

    public DataFiller<Bus> getRandomFiller() {
        return randomFiller;
    }

    public FileDataLoader getFileDataLoader() {
        return fileDataLoader;
    }

    public Map<String, SortStrategy<Bus>> getSortStrategies() {
        return sortStrategies;
    }

    public SortStrategy<Bus> getEvenMileageSortStrategy() {
        return evenMileageSortStrategy;
    }

    public BusSearcher getBusSearcher() {
        return busSearcher;
    }

    public FileExporter<Bus> getFileExporter() {
        return fileExporter;
    }

    public OccurrenceCounter<Bus> getOccurrenceCounter() {
        return occurrenceCounter;
    }

    public static final class Builder {
        private DataFiller<Bus> manualFiller;
        private DataFiller<Bus> randomFiller;
        private FileDataLoader fileDataLoader;
        private final Map<String, SortStrategy<Bus>> sortStrategies = new LinkedHashMap<>();
        private SortStrategy<Bus> evenMileageSortStrategy;
        private BusSearcher busSearcher;
        private FileExporter<Bus> fileExporter;
        private OccurrenceCounter<Bus> occurrenceCounter;

        public Builder manualFiller(DataFiller<Bus> manualFiller) {
            this.manualFiller = manualFiller;
            return this;
        }

        public Builder randomFiller(DataFiller<Bus> randomFiller) {
            this.randomFiller = randomFiller;
            return this;
        }

        public Builder fileDataLoader(FileDataLoader fileDataLoader) {
            this.fileDataLoader = fileDataLoader;
            return this;
        }

        public Builder addSortStrategy(String name, SortStrategy<Bus> strategy) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Название стратегии сортировки не может быть пустым");
            }
            if (strategy == null) {
                throw new IllegalArgumentException("Стратегия сортировки не может быть null");
            }
            this.sortStrategies.put(name.trim(), strategy);
            return this;
        }

        public Builder evenMileageSortStrategy(SortStrategy<Bus> evenMileageSortStrategy) {
            this.evenMileageSortStrategy = evenMileageSortStrategy;
            return this;
        }

        public Builder busSearcher(BusSearcher busSearcher) {
            this.busSearcher = busSearcher;
            return this;
        }

        public Builder fileExporter(FileExporter<Bus> fileExporter) {
            this.fileExporter = fileExporter;
            return this;
        }

        public Builder occurrenceCounter(OccurrenceCounter<Bus> occurrenceCounter) {
            this.occurrenceCounter = occurrenceCounter;
            return this;
        }

        public MenuDependencies build() {
            return new MenuDependencies(this);
        }
    }
}