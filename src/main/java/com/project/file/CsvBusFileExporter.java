package com.project.file;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.model.Bus;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
import java.util.stream.Stream;

public final class CsvBusFileExporter implements FileExporter<Bus> {

    @Override
    public void appendToFile(String filePath, CustomList<Bus> data) {
        Objects.requireNonNull(data, "Коллекция не задана");

        // Проверяем все записи до открытия файла на запись
        CustomList<String> lines = data.stream()
                .map(this::toCsv)
                .collect(CustomArrayList.toCustomList());

        appendLines(filePath, lines);
    }

    @Override
    public void appendTextToFile(String filePath, String text) {
        Objects.requireNonNull(text, "Текст не задан");

        CustomList<String> lines = Stream.of(text)
                .collect(CustomArrayList.toCustomList());

        appendLines(filePath, lines);
    }

    private void appendLines(String filePath, CustomList<String> lines) {
        Objects.requireNonNull(filePath, "Путь к файлу не задан");
        Path path = Path.of(filePath);

        if (lines.isEmpty()) {
            return;
        }

        try {
            boolean addSeparator = needsLineSeparator(path);

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {

                if (addSeparator) {
                    writer.newLine();
                }

                for (String line : lines) {
                    writer.write(line);

                    if (!line.endsWith("\n") && !line.endsWith("\r")) {
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Не удалось записать файл: " + path, e);
        }
    }

    private String toCsv(Bus bus) {
        Objects.requireNonNull(bus, "Автобус не может быть null");

        validateCsvField(bus.getNumber());
        validateCsvField(bus.getModel());

        return bus.getNumber()
                + ";" + bus.getModel()
                + ";" + bus.getMileage();
    }

    private void validateCsvField(String value) {
        if (value.indexOf(';') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0) {

            throw new IllegalArgumentException(
                    "Поле CSV содержит разделитель или перевод строки");
        }
    }

    private boolean needsLineSeparator(Path path) throws IOException {
        if (!Files.exists(path) || Files.size(path) == 0) {
            return false;
        }

        try (RandomAccessFile file =
                     new RandomAccessFile(path.toFile(), "r")) {

            file.seek(file.length() - 1);
            int lastByte = file.read();

            return lastByte != '\n' && lastByte != '\r';
        }
    }
}