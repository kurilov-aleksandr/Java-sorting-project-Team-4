package com.project.ui;

import com.project.model.Bus;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputReaderTest {

    private InputReader createReader(String input, ByteArrayOutputStream outputBuffer) {
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        PrintStream out = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);
        return new InputReader(scanner, out);
    }

    @Test
    void shouldRejectInvalidNumbersAndAcceptValidOne() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        InputReader reader = createReader("abc\n\n999999999999\n-1\n10\n3\n", output);

        OptionalInt result = reader.readIntInRange("Выбор: ", 0, 5);

        assertTrue(result.isPresent());
        assertEquals(3, result.getAsInt());
        String log = output.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains("Ошибка"));
    }

    @Test
    void shouldReturnEmptyOnEof() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        InputReader reader = createReader("", output);

        assertTrue(reader.readIntInRange("Выбор: ", 0, 5).isEmpty());
        assertTrue(reader.readNonBlankLine("Текст: ").isEmpty());
    }

    @Test
    void shouldSkipBlankLinesAndTrimResult() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        InputReader reader = createReader("   \n\n  А123ВС  \n", output);

        Optional<String> result = reader.readNonBlankLine("Номер: ");

        assertTrue(result.isPresent());
        assertEquals("А123ВС", result.get());
    }

    @Test
    void shouldReadValidBusAfterRetries() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        String input = "\nА123ВС\n   \nЛиАЗ-5292\n-50\nnot_a_number\n120000\n";
        InputReader reader = createReader(input, output);

        Optional<Bus> busOpt = reader.readBus("Новый автобус:");

        assertTrue(busOpt.isPresent());
        Bus bus = busOpt.get();
        assertEquals("А123ВС", bus.getNumber());
        assertEquals("ЛиАЗ-5292", bus.getModel());
        assertEquals(120_000, bus.getMileage());
    }
}