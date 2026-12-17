package com.project.ui;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.file.FileExporter;
import com.project.model.Bus;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleMenuTest {

    private String runMenu(MenuDependencies dependencies, String userInput) {
        ByteArrayInputStream in = new ByteArrayInputStream(userInput.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(in, StandardCharsets.UTF_8);
                PrintStream out = new PrintStream(outBuffer, true, StandardCharsets.UTF_8)) {
            ConsoleMenu menu = new ConsoleMenu(dependencies, scanner, out);
            menu.start();
        }
        return outBuffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void shouldHandleGarbageInputAndExitCleanly() {
        MenuDependencies deps = MenuDependencies.builder().build();
        String output = runMenu(deps, "hello\n\n99\n-3\n0\n");

        assertTrue(output.contains("Ошибка"));
        assertTrue(output.contains("Выход из программы"));
    }

    @Test
    void shouldReportNotConnectedModulesWithoutCrashing() {
        MenuDependencies deps = MenuDependencies.builder().build();
        // 1 -> 1 (ручной ввод не подключён), 4 (поиск не подключён), 5 (экспорт не
        // подключён),
        // 6 (подсчёт не подключён), 0 (выход)
        String output = runMenu(deps, "1\n1\n4\n5\n6\n0\n");

        assertTrue(output.contains("ещё не подключён"));
        assertTrue(output.contains("Выход из программы"));
    }

    @Test
    void shouldKeepRunningWhenExternalModuleThrowsException() {
        MenuDependencies deps = MenuDependencies.builder()
                .randomFiller(size -> {
                    throw new IllegalStateException("Сбой генератора");
                })
                .build();

        // 1 -> 2 (рандом) -> размер 5 -> ошибка перехвачена -> 0 (выход)
        String output = runMenu(deps, "1\n2\n5\n0\n");

        assertTrue(output.contains("Ошибка при выполнении операции: Сбой генератора"));
        assertTrue(output.contains("Выход из программы"));
    }

    @Test
    void shouldExecuteFullEndToEndWorkflowWithStubs() {
        Bus bus1 = Bus.builder().number("Б200").model("ПАЗ").mileage(50_000).build();
        Bus bus2 = Bus.builder().number("А100").model("ЛиАЗ").mileage(10_000).build();
        Bus bus3 = Bus.builder().number("В300").model("МАЗ").mileage(30_001).build();

        AtomicReference<String> exportedCollectionPath = new AtomicReference<>();
        AtomicReference<Integer> exportedCollectionSize = new AtomicReference<>();
        AtomicReference<String> exportedText = new AtomicReference<>();

        FileExporter<Bus> stubExporter = new FileExporter<>() {
            @Override
            public void appendToFile(String filePath, CustomList<Bus> data) {
                exportedCollectionPath.set(filePath);
                exportedCollectionSize.set(data.size());
            }

            @Override
            public void appendTextToFile(String filePath, String text) {
                exportedText.set(filePath + "|" + text);
            }
        };

        MenuDependencies deps = MenuDependencies.builder()
                .randomFiller(size -> {
                    CustomList<Bus> list = new CustomArrayList<>();
                    list.add(bus1);
                    list.add(bus2);
                    list.add(bus3);
                    return list;
                })
                .addSortStrategy("StubSort", ConsoleMenuTest::insertionSort)
                .evenMileageSortStrategy((list, comparator) -> {
                    // В тестовой заглушке достаточно подтвердить вызов Доп 1
                })
                .busSearcher((sortedList, target, comparator) -> {
                    for (int i = 0; i < sortedList.size(); i++) {
                        if (comparator.compare(sortedList.get(i), target) == 0) {
                            return i;
                        }
                    }
                    return -1;
                })
                .fileExporter(stubExporter)
                .occurrenceCounter((list, target) -> {
                    int count = 0;
                    for (Bus bus : list) {
                        if (bus.equals(target)) {
                            count++;
                        }
                    }
                    return count;
                })
                .build();

        String scenario = String.join("\n",
                "1", "2", "3", // 1. Заполнить случайно (3 шт.)
                "2", // 2. Показать коллекцию
                "4", // 3. Попытка поиска до сортировки -> предупреждение
                "3", "1", "3", // 4. Обычная сортировка по пробегу (поле 3)
                "4", "10000", // 5. Бинарный поиск по пробегу 10000 -> найден bus2 (индекс 0)
                "5", "1", "out_buses.csv", // 6. Дозапись коллекции в файл
                "5", "2", "out_search.txt", // 7. Дозапись результата поиска в файл
                "6", "А100", "ЛиАЗ", "10000", // 8. Многопоточный подсчёт вхождений bus2 -> 1
                "3", "2", // 9. Чётная сортировка (Доп 1) -> сбрасывает флаг полной сортировки
                "4", // 10. Поиск после чётной сортировки -> предупреждение
                "7", // 11. Очистить коллекцию
                "2", // 12. Проверка, что коллекция пуста
                "0" // 13. Выход
        ) + "\n";

        String output = runMenu(deps, scenario);

        assertTrue(output.contains("Загружено автобусов: 3"));
        assertTrue(output.contains("коллекция должна быть отсортирована"));
        assertTrue(output.contains("Найден элемент на позиции 1 (индекс 0)"));
        assertEquals("out_buses.csv", exportedCollectionPath.get());
        assertEquals(3, exportedCollectionSize.get());
        assertNotNull(exportedText.get());
        assertTrue(exportedText.get().startsWith("out_search.txt|"));
        assertTrue(output.contains("Количество вхождений " + bus2 + ": 1"));
        assertTrue(output.contains("Выполнена чётная сортировка"));
        assertTrue(output.contains("Коллекция очищена"));
        assertTrue(output.contains("Выход из программы"));
    }

    private static <T> void insertionSort(CustomList<T> list, Comparator<T> comparator) {
        for (int i = 1; i < list.size(); i++) {
            T key = list.get(i);
            int j = i - 1;
            while (j >= 0 && comparator.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}