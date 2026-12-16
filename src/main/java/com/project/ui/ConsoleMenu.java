package com.project.ui;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.concurrency.OccurrenceCounter;
import com.project.file.FileExporter;
import com.project.input.DataFiller;
import com.project.model.Bus;
import com.project.model.BusComparators;
import com.project.sort.SortStrategy;

import java.io.PrintStream;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;

public class ConsoleMenu {
    private static final int MAX_COLLECTION_SIZE = 100_000;
    private static final String PLACEHOLDER = "N/A";

    private final MenuDependencies dependencies;
    private final InputReader inputReader;
    private final PrintStream out;

    private CustomList<Bus> buses = new CustomArrayList<>();
    private SortField lastSortField;
    private String lastSearchSummary;

    public ConsoleMenu() {
        this(MenuDependencies.builder().build());
    }

    public ConsoleMenu(MenuDependencies dependencies) {
        this(dependencies, new Scanner(System.in), System.out);
    }

    public ConsoleMenu(MenuDependencies dependencies, Scanner scanner, PrintStream out) {
        this.dependencies = Objects.requireNonNull(dependencies, "MenuDependencies не может быть null");
        this.out = Objects.requireNonNull(out, "PrintStream не может быть null");
        this.inputReader = new InputReader(scanner, out);
    }

    public void start() {
        out.println("=== Приложение для сортировки и обработки автобусов (Bus) ===");
        boolean running = true;

        while (running) {
            printMainMenu();
            OptionalInt choiceOpt = inputReader.readIntInRange("Выберите пункт меню (0-7): ", 0, 7);
            if (choiceOpt.isEmpty()) {
                out.println("\nПоток ввода закрыт. Завершение работы.");
                break;
            }

            try {
                switch (choiceOpt.getAsInt()) {
                    case 1 -> handleFillCollection();
                    case 2 -> handlePrintCollection();
                    case 3 -> handleSortCollection();
                    case 4 -> handleSearch();
                    case 5 -> handleExport();
                    case 6 -> handleCountOccurrences();
                    case 7 -> handleClearCollection();
                    case 0 -> {
                        out.println("Выход из программы. До свидания!");
                        running = false;
                    }
                    default -> out.println("Неизвестный пункт меню.");
                }
            } catch (RuntimeException e) {
                out.println("Ошибка при выполнении операции: " + e.getMessage());
            }
        }
    }

    private void printMainMenu() {
        out.println();
        out.println("---------------- ГЛАВНОЕ МЕНЮ ----------------");
        out.println("Текущая коллекция: " + buses.size() + " шт. ("
                + (lastSortField == null ? "не отсортирована" : "отсортирована: " + lastSortField.title) + ")");
        out.println("1. Заполнить коллекцию автобусов");
        out.println("2. Показать текущую коллекцию");
        out.println("3. Сортировать коллекцию");
        out.println("4. Найти автобус (бинарный поиск)");
        out.println("5. Сохранить в файл в режиме дозаписи (Доп 2)");
        out.println("6. Подсчитать количество вхождений автобуса (Доп 4)");
        out.println("7. Очистить коллекцию");
        out.println("0. Выход");
        out.println("----------------------------------------------");
    }

    private void handleFillCollection() {
        out.println("\n--- Способ заполнения коллекции ---");
        out.println("1. Вручную с клавиатуры");
        out.println("2. Случайная генерация");
        out.println("3. Загрузка из CSV-файла");
        out.println("0. Назад");

        OptionalInt choiceOpt = inputReader.readIntInRange("Выберите способ (0-3): ", 0, 3);
        if (choiceOpt.isEmpty() || choiceOpt.getAsInt() == 0) {
            return;
        }

        switch (choiceOpt.getAsInt()) {
            case 1 -> fillWithDataFiller(dependencies.getManualFiller(), "Ручной ввод (Участник 2)");
            case 2 -> fillWithDataFiller(dependencies.getRandomFiller(), "Случайная генерация (Участник 2)");
            case 3 -> fillFromFile();
            default -> out.println("Неизвестный способ заполнения.");
        }
    }

    private void fillWithDataFiller(DataFiller<Bus> filler, String moduleName) {
        if (filler == null) {
            printModuleNotConnected(moduleName);
            return;
        }
        OptionalInt sizeOpt = inputReader.readIntInRange(
                "Введите количество автобусов (1-" + MAX_COLLECTION_SIZE + "): ",
                1,
                MAX_COLLECTION_SIZE
        );
        if (sizeOpt.isEmpty()) {
            return;
        }
        CustomList<Bus> loaded = filler.fill(sizeOpt.getAsInt());
        applyLoadedCollection(loaded);
    }

    private void fillFromFile() {
        FileDataLoader loader = dependencies.getFileDataLoader();
        if (loader == null) {
            printModuleNotConnected("Чтение из CSV-файла (Участник 4)");
            return;
        }
        Optional<String> pathOpt = inputReader.readNonBlankLine("Введите путь к CSV-файлу: ");
        if (pathOpt.isEmpty()) {
            return;
        }
        OptionalInt sizeOpt = inputReader.readIntInRange(
                "Введите максимальное количество записей (1-" + MAX_COLLECTION_SIZE + "): ",
                1,
                MAX_COLLECTION_SIZE
        );
        if (sizeOpt.isEmpty()) {
            return;
        }
        CustomList<Bus> loaded = loader.load(pathOpt.get(), sizeOpt.getAsInt());
        applyLoadedCollection(loaded);
    }

    private void applyLoadedCollection(CustomList<Bus> loaded) {
        if (loaded == null) {
            out.println("Ошибка: модуль заполнения вернул null вместо коллекции.");
            return;
        }
        this.buses = loaded;
        this.lastSortField = null;
        this.lastSearchSummary = null;
        out.println("Готово! Загружено автобусов: " + buses.size());
    }

    private void handlePrintCollection() {
        if (buses.isEmpty()) {
            out.println("Коллекция пуста. Сначала заполните данные (пункт 1).");
            return;
        }
        out.println("\n--- Список автобусов (" + buses.size() + " шт.) ---");
        for (int i = 0; i < buses.size(); i++) {
            out.println((i + 1) + ". " + buses.get(i));
        }
    }

    private void handleSortCollection() {
        if (buses.isEmpty()) {
            out.println("Коллекция пуста. Нечего сортировать.");
            return;
        }

        out.println("\n--- Режим сортировки ---");
        out.println("1. Обычная сортировка (по выбранному полю)");
        out.println("2. Чётная сортировка по пробегу — нечётные остаются на местах (Доп 1)");
        out.println("0. Назад");

        OptionalInt modeOpt = inputReader.readIntInRange("Выберите режим (0-2): ", 0, 2);
        if (modeOpt.isEmpty() || modeOpt.getAsInt() == 0) {
            return;
        }

        if (modeOpt.getAsInt() == 1) {
            handleStandardSort();
        } else {
            handleEvenMileageSort();
        }
    }

    private void handleStandardSort() {
        Map<String, SortStrategy<Bus>> strategies = dependencies.getSortStrategies();
        if (strategies.isEmpty()) {
            printModuleNotConnected("Алгоритмы сортировки (Участник 3)");
            return;
        }

        SortStrategy<Bus> selectedStrategy;
        String selectedName;
        String[] names = strategies.keySet().toArray(new String[0]);

        if (names.length == 1) {
            selectedName = names[0];
            selectedStrategy = strategies.get(selectedName);
            out.println("Используется стратегия сортировки: " + selectedName);
        } else {
            out.println("\nВыберите алгоритм сортировки:");
            for (int i = 0; i < names.length; i++) {
                out.println((i + 1) + ". " + names[i]);
            }
            out.println("0. Назад");
            OptionalInt strategyChoice = inputReader.readIntInRange(
                    "Алгоритм (0-" + names.length + "): ",
                    0,
                    names.length
            );
            if (strategyChoice.isEmpty() || strategyChoice.getAsInt() == 0) {
                return;
            }
            selectedName = names[strategyChoice.getAsInt() - 1];
            selectedStrategy = strategies.get(selectedName);
        }

        Optional<SortField> fieldOpt = askSortField();
        if (fieldOpt.isEmpty()) {
            return;
        }

        SortField field = fieldOpt.get();
        selectedStrategy.sort(buses, field.comparator);
        this.lastSortField = field;
        out.println("Коллекция отсортирована (" + selectedName + ", " + field.title + ").");
        handlePrintCollection();
    }

    private void handleEvenMileageSort() {
        SortStrategy<Bus> evenStrategy = dependencies.getEvenMileageSortStrategy();
        if (evenStrategy == null) {
            printModuleNotConnected("Чётная сортировка по пробегу (Участник 3, Доп 1)");
            return;
        }
        evenStrategy.sort(buses, BusComparators.BY_MILEAGE);
        this.lastSortField = null;
        out.println("Выполнена чётная сортировка по пробегу (нечётные остались на своих позициях).");
        handlePrintCollection();
    }

    private Optional<SortField> askSortField() {
        out.println("\nВыберите поле сортировки:");
        SortField[] fields = SortField.values();
        for (int i = 0; i < fields.length; i++) {
            out.println((i + 1) + ". " + fields[i].title);
        }
        out.println("0. Назад");

        OptionalInt fieldChoice = inputReader.readIntInRange(
                "Поле (0-" + fields.length + "): ",
                0,
                fields.length
        );
        if (fieldChoice.isEmpty() || fieldChoice.getAsInt() == 0) {
            return Optional.empty();
        }
        return Optional.of(fields[fieldChoice.getAsInt() - 1]);
    }

    private void handleSearch() {
        BusSearcher searcher = dependencies.getBusSearcher();
        if (searcher == null) {
            printModuleNotConnected("Бинарный поиск (Участник 4)");
            return;
        }
        if (buses.isEmpty()) {
            out.println("Коллекция пуста. Сначала заполните данные.");
            return;
        }
        if (lastSortField == null) {
            out.println("Для бинарного поиска коллекция должна быть отсортирована обычной сортировкой (пункт 3).");
            return;
        }

        out.println("Бинарный поиск выполняется по полю текущей сортировки: " + lastSortField.title);
        Optional<Bus> probeOpt = readSearchProbe(lastSortField);
        if (probeOpt.isEmpty()) {
            return;
        }

        int index = searcher.search(buses, probeOpt.get(), lastSortField.comparator);
        if (index >= 0 && index < buses.size()) {
            Bus found = buses.get(index);
            out.println("Найден элемент на позиции " + (index + 1) + " (индекс " + index + "): " + found);
            lastSearchSummary = "Результат поиска (" + lastSortField.title + "): найден на индексе "
                    + index + " -> " + found;
        } else {
            out.println("Автобус по заданному критерию не найден.");
            lastSearchSummary = "Результат поиска (" + lastSortField.title + "): элемент не найден";
        }
    }

    private Optional<Bus> readSearchProbe(SortField field) {
        return switch (field) {
            case NUMBER -> inputReader.readNonBlankLine("Введите искомый номер автобуса: ")
                    .map(number -> Bus.builder().number(number).model(PLACEHOLDER).mileage(0).build());
            case MODEL -> inputReader.readNonBlankLine("Введите искомую модель автобуса: ")
                    .map(model -> Bus.builder().number(PLACEHOLDER).model(model).mileage(0).build());
            case MILEAGE -> {
                OptionalInt mileage = inputReader.readIntInRange(
                        "Введите искомый пробег (" + Bus.MIN_MILEAGE + ".." + Bus.MAX_MILEAGE + "): ",
                        Bus.MIN_MILEAGE,
                        Bus.MAX_MILEAGE
                );
                yield mileage.isPresent()
                        ? Optional.of(Bus.builder()
                                .number(PLACEHOLDER)
                                .model(PLACEHOLDER)
                                .mileage(mileage.getAsInt())
                                .build())
                        : Optional.empty();
            }
            case ALL_FIELDS -> inputReader.readBus("Введите все поля искомого автобуса:");
        };
    }

    private void handleExport() {
        FileExporter<Bus> exporter = dependencies.getFileExporter();
        if (exporter == null) {
            printModuleNotConnected("Дозапись в файл (Участник 4, Доп 2)");
            return;
        }

        out.println("\n--- Экспорт в файл (режим дозаписи) ---");
        out.println("1. Записать текущую коллекцию автобусов");
        out.println("2. Записать результат последнего поиска");
        out.println("0. Назад");

        OptionalInt choiceOpt = inputReader.readIntInRange("Выберите вариант (0-2): ", 0, 2);
        if (choiceOpt.isEmpty() || choiceOpt.getAsInt() == 0) {
            return;
        }

        if (choiceOpt.getAsInt() == 1) {
            if (buses.isEmpty()) {
                out.println("Коллекция пуста. Нечего записывать в файл.");
                return;
            }
            Optional<String> pathOpt = inputReader.readNonBlankLine("Введите путь к файлу для дозаписи: ");
            if (pathOpt.isEmpty()) {
                return;
            }
            exporter.appendToFile(pathOpt.get(), buses);
            out.println("Коллекция (" + buses.size() + " шт.) дозаписана в файл: " + pathOpt.get());
        } else {
            if (lastSearchSummary == null) {
                out.println("Поиск ещё не выполнялся. Сначала выполните пункт 4.");
                return;
            }
            Optional<String> pathOpt = inputReader.readNonBlankLine("Введите путь к файлу для дозаписи: ");
            if (pathOpt.isEmpty()) {
                return;
            }
            exporter.appendTextToFile(pathOpt.get(), lastSearchSummary);
            out.println("Результат поиска дозаписан в файл: " + pathOpt.get());
        }
    }

    private void handleCountOccurrences() {
        OccurrenceCounter<Bus> counter = dependencies.getOccurrenceCounter();
        if (counter == null) {
            printModuleNotConnected("Многопоточный подсчёт вхождений (Участник 4, Доп 4)");
            return;
        }
        if (buses.isEmpty()) {
            out.println("Коллекция пуста. Сначала заполните данные.");
            return;
        }

        Optional<Bus> targetOpt = inputReader.readBus("Введите параметры автобуса для подсчёта вхождений:");
        if (targetOpt.isEmpty()) {
            return;
        }
        int count = counter.countOccurrences(buses, targetOpt.get());
        out.println("Количество вхождений " + targetOpt.get() + ": " + count);
    }

    private void handleClearCollection() {
        this.buses = new CustomArrayList<>();
        this.lastSortField = null;
        this.lastSearchSummary = null;
        out.println("Коллекция очищена.");
    }

    private void printModuleNotConnected(String moduleName) {
        out.println("Модуль «" + moduleName + "» ещё не подключён в Main.java.");
    }

    private enum SortField {
        NUMBER("по номеру", BusComparators.BY_NUMBER),
        MODEL("по модели", BusComparators.BY_MODEL),
        MILEAGE("по пробегу", BusComparators.BY_MILEAGE),
        ALL_FIELDS("по всем полям", BusComparators.BY_ALL_FIELDS);

        private final String title;
        private final Comparator<Bus> comparator;

        SortField(String title, Comparator<Bus> comparator) {
            this.title = title;
            this.comparator = comparator;
        }
    }
}