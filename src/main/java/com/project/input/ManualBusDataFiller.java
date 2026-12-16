package com.project.input;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.model.Bus;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;
import java.util.function.Predicate;
import java.util.stream.IntStream;

public final class ManualBusDataFiller implements DataFiller<Bus> {
    private final Scanner scanner;
    private final PrintStream out;

    public ManualBusDataFiller(Scanner scanner) {
        this(scanner, System.out);
    }

    public ManualBusDataFiller(Scanner scanner, PrintStream out) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner не может быть null");
        this.out = Objects.requireNonNull(out, "PrintStream не может быть null");
    }

    @Override
    public CustomList<Bus> fill(int size) {
        if (size < 0) {
            throw new IllegalArgumentException(
                    "Количество автобусов не может быть отрицательным: " + size);
        }
        if (size == 0) {
            return new CustomArrayList<>();
        }

        return IntStream.range(0, size)
                .mapToObj(index -> readBus(index + 1, size))
                .takeWhile(Optional::isPresent)
                .map(Optional::get)
                .collect(CustomArrayList.toCustomList());
    }

    private Optional<Bus> readBus(int current, int total) {
        out.println("Автобус " + current + " из " + total + ":");

        while (true) {
            Optional<String> number = readValidText(
                    "  Номер автобуса: ",
                    Validator::isValidNumber,
                    "Ошибка: номер не может быть пустым или содержать ';'.");
            if (number.isEmpty()) {
                return Optional.empty();
            }

            Optional<String> model = readValidText(
                    "  Модель автобуса: ",
                    Validator::isValidModel,
                    "Ошибка: модель не может быть пустой или содержать ';'.");
            if (model.isEmpty()) {
                return Optional.empty();
            }

            OptionalInt mileage = readValidMileage(
                    "  Пробег (" + Bus.MIN_MILEAGE + ".." + Bus.MAX_MILEAGE + "): ");
            if (mileage.isEmpty()) {
                return Optional.empty();
            }

            if (Validator.isValidBus(number.get(), model.get(), mileage.getAsInt())) {
                Bus bus = Bus.builder()
                        .number(number.get())
                        .model(model.get())
                        .mileage(mileage.getAsInt())
                        .build();
                return Optional.of(bus);
            }

            out.println("Ошибка: данные автобуса не прошли валидацию. Попробуйте снова.");
        }
    }

    private Optional<String> readValidText(
            String prompt,
            Predicate<String> validator,
            String errorMessage) {
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                out.println("\nВвод прерван.");
                return Optional.empty();
            }
            String value = scanner.nextLine().trim();
            if (validator.test(value)) {
                return Optional.of(value);
            }
            out.println(errorMessage);
        }
    }

    private OptionalInt readValidMileage(String prompt) {
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                out.println("\nВвод прерван.");
                return OptionalInt.empty();
            }
            String raw = scanner.nextLine().trim();
            try {
                int mileage = Integer.parseInt(raw);
                if (Validator.isValidMileage(mileage)) {
                    return OptionalInt.of(mileage);
                }
                out.println("Ошибка: пробег должен быть от "
                        + Bus.MIN_MILEAGE + " до " + Bus.MAX_MILEAGE + ".");
            } catch (NumberFormatException e) {
                out.println("Ошибка: «" + raw + "» не является целым числом.");
            }
        }
    }
}