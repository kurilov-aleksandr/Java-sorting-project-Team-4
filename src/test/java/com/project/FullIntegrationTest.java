package com.project;

import com.project.collection.CustomList;
import com.project.file.FileCsvDataFiller;
import com.project.model.Bus;
import com.project.ui.ConsoleMenu;
import com.project.ui.MenuDependencies;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FullIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldRunFullWorkflowWithAllRealModules() throws IOException {
        Path inputCsv = tempDir.resolve("input.csv");
        Path exportedCsv = tempDir.resolve("exported.csv");
        Path exportedSearch = tempDir.resolve("search.txt");

        Files.writeString(
                inputCsv,
                """
                        В300ВВ;МАЗ;30001
                        А100АА;ЛиАЗ;40000
                        broken_line_should_be_skipped
                        Б200ББ;ПАЗ;20000
                        А100АА;ЛиАЗ;40000
                        """,
                StandardCharsets.UTF_8);

        String userScenario = String.join("\n",
                "1", "3", inputCsv.toString(), "10", // 1. Загрузка CSV (4 валидных, 1 битая пропущена)
                "3", "2", // 2. Чётная сортировка (Доп 1): 30001 остаётся на 1-й позиции
                "3", "1", "1", "3", // 3. MergeSort по пробегу: 20000, 30001, 40000, 40000
                "4", "40000", // 4. Бинарный поиск пробега 40000 -> первый индекс 2 (позиция 3)
                "5", "1", exportedCsv.toString(), // 5. Дозапись отсортированной коллекции (Доп 2)
                "5", "2", exportedSearch.toString(), // 6. Дозапись результата поиска (Доп 2)
                "6", "А100АА", "ЛиАЗ", "40000", // 7. Многопоточный подсчёт вхождений (Доп 4) -> 2
                "3", "1", "2", "1", // 8. QuickSort по номеру
                "1", "2", "5", // 9. Случайная генерация 5 автобусов (Доп 3)
                "0" // 10. Выход
        ) + "\n";

        ByteArrayInputStream in = new ByteArrayInputStream(userScenario.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();

        try (Scanner scanner = new Scanner(in, StandardCharsets.UTF_8);
                PrintStream out = new PrintStream(outBuffer, true, StandardCharsets.UTF_8)) {
            MenuDependencies dependencies = Main.createDependencies(scanner);
            ConsoleMenu menu = new ConsoleMenu(dependencies, scanner, out);
            menu.start();
        }

        String output = outBuffer.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("Загружено автобусов: 4"));
        assertTrue(output.contains("Выполнена чётная сортировка"));
        assertTrue(output.contains("1. Bus{number='В300ВВ', model='МАЗ', mileage=30001}"));
        assertTrue(output.contains("Коллекция отсортирована (MergeSort, по пробегу)"));
        assertTrue(output.contains("Найден элемент на позиции 3 (индекс 2)"));
        assertTrue(output.contains("Количество вхождений Bus{number='А100АА', model='ЛиАЗ', mileage=40000}: 2"));
        assertTrue(output.contains("Коллекция отсортирована (QuickSort, по номеру)"));
        assertTrue(output.contains("Загружено автобусов: 5"));
        assertTrue(output.contains("Выход из программы"));

        List<String> exportedLines = Files.readAllLines(exportedCsv, StandardCharsets.UTF_8);
        assertEquals(
                List.of(
                        "Б200ББ;ПАЗ;20000",
                        "В300ВВ;МАЗ;30001",
                        "А100АА;ЛиАЗ;40000",
                        "А100АА;ЛиАЗ;40000"),
                exportedLines);

        CustomList<Bus> reimported = new FileCsvDataFiller(exportedCsv).fill(10);
        assertEquals(4, reimported.size());
        assertEquals("Б200ББ", reimported.get(0).getNumber());

        String searchLog = Files.readString(exportedSearch, StandardCharsets.UTF_8);
        assertTrue(searchLog.contains("индексе 2"));
        assertTrue(searchLog.contains("А100АА"));
    }
}