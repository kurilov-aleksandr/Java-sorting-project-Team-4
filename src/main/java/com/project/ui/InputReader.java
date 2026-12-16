package com.project.ui;

import com.project.model.Bus;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;

public class InputReader {
    private final Scanner scanner;
    private final PrintStream out;

    public InputReader(Scanner scanner, PrintStream out) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner не может быть null");
        this.out = Objects.requireNonNull(out, "PrintStream не может быть null");
    }

    public OptionalInt readIntInRange(String prompt, int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Нижняя граница больше верхней: " + min + " > " + max);
        }
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                return OptionalInt.empty();
            }
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                out.println("Ошибка: пустой ввод. Введите целое число от " + min + " до " + max + ".");
                continue;
            }
            try {
                int value = Integer.parseInt(raw);
                if (value < min || value > max) {
                    out.println("Ошибка: число должно быть в диапазоне от " + min + " до " + max + ".");
                    continue;
                }
                return OptionalInt.of(value);
            } catch (NumberFormatException e) {
                out.println("Ошибка: «" + raw + "» не является корректным целым числом.");
            }
        }
    }

    public Optional<String> readNonBlankLine(String prompt) {
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                return Optional.empty();
            }
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                out.println("Ошибка: значение не может быть пустым.");
                continue;
            }
            return Optional.of(value);
        }
    }

    public Optional<Bus> readBus(String header) {
        out.println(header);
        while (true) {
            Optional<String> number = readNonBlankLine("  Номер автобуса: ");
            if (number.isEmpty()) {
                return Optional.empty();
            }
            Optional<String> model = readNonBlankLine("  Модель автобуса: ");
            if (model.isEmpty()) {
                return Optional.empty();
            }
            OptionalInt mileage = readIntInRange(
                    "  Пробег (" + Bus.MIN_MILEAGE + ".." + Bus.MAX_MILEAGE + "): ",
                    Bus.MIN_MILEAGE,
                    Bus.MAX_MILEAGE);
            if (mileage.isEmpty()) {
                return Optional.empty();
            }
            try {
                Bus bus = Bus.builder()
                        .number(number.get())
                        .model(model.get())
                        .mileage(mileage.getAsInt())
                        .build();
                return Optional.of(bus);
            } catch (IllegalArgumentException e) {
                out.println("Некорректные данные автобуса: " + e.getMessage() + ". Попробуйте снова.");
            }
        }
    }
}