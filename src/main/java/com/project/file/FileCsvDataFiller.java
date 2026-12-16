package com.project.file;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.input.DataFiller;
import com.project.input.Validator;
import com.project.model.Bus;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Читает CSV в формате: номер;модель;пробег
 * Некорректные строки пропускаются
 */

public final class FileCsvDataFiller implements DataFiller<Bus> {

    private final Path filePath;

    public FileCsvDataFiller(Path filePath) {
        this.filePath = Objects.requireNonNull(
                filePath, "Путь к файлу не задан");
    }

    @Override
    public CustomList<Bus> fill(int size) {
        if (size < 0) {
            throw new IllegalArgumentException(
                    "Количество автобусов не может быть отрицательным");
        }

        if (size == 0) {
            return new CustomArrayList<>();
        }

        try (Stream<String> lines =
                     Files.lines(filePath, StandardCharsets.UTF_8)) {

            return lines
                    .flatMap(line -> {
                        try {
                            return Stream.of(parseLine(line));
                        } catch (IllegalArgumentException e) {
                            return Stream.empty();
                        }
                    })
                    .limit(size)
                    .collect(CustomArrayList.toCustomList());

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Не удалось прочитать файл: " + filePath, e);
        }
    }

    private Bus parseLine(String line) {

        String[] fields = line.split(";", -1);

        if (fields.length != 3) {
            throw new IllegalArgumentException(
                    "Строка должна содержать три поля");
        }

        String number = fields[0].trim();
        String model = fields[1].trim();
        int mileage = Integer.parseInt(fields[2].trim());

        if (!Validator.isValidBus(number, model, mileage)) {
            throw new IllegalArgumentException(
                    "Некорректные данные автобуса");
        }

        return Bus.builder()
                .number(number)
                .model(model)
                .mileage(mileage)
                .build();
    }
}