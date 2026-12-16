package com.project.input;

import com.project.collection.CustomList;
import com.project.model.Bus;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManualBusDataFillerTest {

    private ManualBusDataFiller createFiller(String input, ByteArrayOutputStream outputBuffer) {
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        PrintStream out = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);
        return new ManualBusDataFiller(scanner, out);
    }

    @Test
    void shouldReadMultipleValidBusesAndRetryOnInvalidInput() {
        String input = String.join("\n",
                "   ", // пустой номер -> повтор
                "А123;ВС", // запрещённый ';' -> повтор
                "  А123ВС  ", // валидный номер 1
                "", // пустая модель -> повтор
                "ЛиАЗ;5292", // запрещённый ';' -> повтор
                " ЛиАЗ-5292 ", // валидная модель 1
                "не_число", // не int -> повтор
                "-10", // меньше минимума -> повтор
                "2000001", // больше максимума -> повтор
                "150000", // валидный пробег 1
                "В456ОР", // валидный номер 2
                "ПАЗ-3205", // валидная модель 2
                "0" // граничный валидный пробег 2
        ) + "\n";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ManualBusDataFiller filler = createFiller(input, output);

        CustomList<Bus> buses = filler.fill(2);

        assertEquals(2, buses.size());
        assertEquals(Bus.builder().number("А123ВС").model("ЛиАЗ-5292").mileage(150_000).build(), buses.get(0));
        assertEquals(Bus.builder().number("В456ОР").model("ПАЗ-3205").mileage(0).build(), buses.get(1));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Ошибка"));
    }

    @Test
    void shouldReturnPartiallyFilledListOnUnexpectedEof() {
        String input = "А123ВС\nЛиАЗ\n50000\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ManualBusDataFiller filler = createFiller(input, output);

        CustomList<Bus> buses = filler.fill(3);

        assertEquals(1, buses.size());
        assertEquals("А123ВС", buses.get(0).getNumber());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Ввод прерван"));
    }

    @Test
    void shouldNotCloseSharedScannerAfterFill() {
        String input = "А123ВС\nЛиАЗ\n1000\nследующая_команда\n";
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        PrintStream out = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);

        ManualBusDataFiller filler = new ManualBusDataFiller(scanner, out);
        CustomList<Bus> buses = filler.fill(1);

        assertEquals(1, buses.size());
        assertTrue(scanner.hasNextLine());
        assertEquals("следующая_команда", scanner.nextLine());
        scanner.close();
    }

    @Test
    void shouldReturnEmptyListForZeroSizeAndRejectInvalidArgs() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ManualBusDataFiller filler = createFiller("", output);

        assertTrue(filler.fill(0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> filler.fill(-1));
        assertThrows(NullPointerException.class, () -> new ManualBusDataFiller(null));
        assertThrows(NullPointerException.class, () -> new ManualBusDataFiller(new Scanner(""), null));
    }
}