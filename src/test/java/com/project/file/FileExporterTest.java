package com.project.file;

import com.project.collection.CustomArrayList;
import com.project.collection.CustomList;
import com.project.model.Bus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileExporterTest {

    @TempDir
    Path directory;

    private final CsvBusFileExporter exporter =
            new CsvBusFileExporter();

    @Test
    void shouldAppendWithoutOverwritingAndAllowReadingBack()
            throws IOException {

        Path file = directory.resolve("buses.csv");
        Bus first = bus("A123BC", "ЛиАЗ", 150000);
        Bus second = bus("B456DE", "ПАЗ", 80000);

        exporter.appendToFile(file.toString(), buses(first));
        exporter.appendToFile(file.toString(), buses(second));

        String newline = System.lineSeparator();

        assertEquals(
                "A123BC;ЛиАЗ;150000" + newline
                        + "B456DE;ПАЗ;80000" + newline,
                Files.readString(file, StandardCharsets.UTF_8));

        CustomList<Bus> restored =
                new FileCsvDataFiller(file).fill(10);

        assertEquals(2, restored.size());
        assertEquals(first, restored.get(0));
        assertEquals(second, restored.get(1));
    }

    @Test
    void shouldSeparateExistingContentWithoutFinalNewline()
            throws IOException {

        Path file = directory.resolve("result.csv");
        Files.writeString(file, "existing", StandardCharsets.UTF_8);

        exporter.appendToFile(
                file.toString(),
                buses(bus("A123BC", "ЛиАЗ", 100)));

        String newline = System.lineSeparator();

        assertEquals(
                "existing" + newline
                        + "A123BC;ЛиАЗ;100" + newline,
                Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void shouldAppendTextResults() throws IOException {
        Path file = directory.resolve("search-results.txt");
        String newline = System.lineSeparator();

        exporter.appendTextToFile(file.toString(), "Первая запись");
        exporter.appendTextToFile(file.toString(), "Вторая запись");
        exporter.appendTextToFile(
                file.toString(), "Третья запись" + newline);

        assertEquals(
                "Первая запись" + newline
                        + "Вторая запись" + newline
                        + "Третья запись" + newline,
                Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void shouldValidateAllRecordsBeforeWriting() throws IOException {
        Path file = directory.resolve("buses.csv");
        String original = "Существующие данные\n";

        Files.writeString(file, original, StandardCharsets.UTF_8);

        CustomList<Bus> data = buses(
                bus("A123BC", "ЛиАЗ", 100),
                bus("B456DE", "ПАЗ;3205", 200));

        assertThrows(IllegalArgumentException.class,
                () -> exporter.appendToFile(file.toString(), data));

        assertEquals(original,
                Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void shouldReportWriteFailure() {
        assertThrows(UncheckedIOException.class,
                () -> exporter.appendToFile(
                        directory.toString(),
                        buses(bus("A123BC", "ЛиАЗ", 100))));
    }

    private CustomList<Bus> buses(Bus... values) {
        return Stream.of(values)
                .collect(CustomArrayList.toCustomList());
    }

    private Bus bus(String number, String model, int mileage) {
        return Bus.builder()
                .number(number)
                .model(model)
                .mileage(mileage)
                .build();
    }
}