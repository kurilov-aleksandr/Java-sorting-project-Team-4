package com.project.file;

import com.project.collection.CustomList;
import com.project.model.Bus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileCsvDataFillerTest {

    @TempDir
    Path directory;

    @Test
    void shouldReadValidFileAndTrimFields() throws IOException {
        Path file = writeCsv(
                " A123BC ; ЛиАЗ ; 150000 \n"
                        + "B456DE;ПАЗ;80000\n");

        CustomList<Bus> buses = new FileCsvDataFiller(file).fill(10);

        assertEquals(2, buses.size());
        assertEquals("A123BC", buses.get(0).getNumber());
        assertEquals("ЛиАЗ", buses.get(0).getModel());
        assertEquals(150000, buses.get(0).getMileage());
        assertEquals("B456DE", buses.get(1).getNumber());
    }

    @Test
    void shouldSkipBrokenRowsAndLimitValidRecords() throws IOException {
        Path file = writeCsv("""
                broken
                A123BC;ЛиАЗ;фывафваа
                ;ЛиАЗ;100
                A123BC;;100
                A123BC;ЛиАЗ;-1
                A123BC;ЛиАЗ;2000001
                A123BC;ЛиАЗ;999999999999999999999
                A123BC;ЛиАЗ;
                A123BC;ЛиАЗ;100;extra

                A123BC;ЛиАЗ;150000
                фывафывафывафва
                B456DE;ПАЗ;80000
                C789FG;МАЗ;230000
                """);

        CustomList<Bus> buses = new FileCsvDataFiller(file).fill(2);

        assertEquals(2, buses.size());
        assertEquals("A123BC", buses.get(0).getNumber());
        assertEquals("B456DE", buses.get(1).getNumber());
    }

    @Test
    void shouldReturnEmptyCollectionForEmptyFile() throws IOException {
        Path file = writeCsv("");

        assertTrue(new FileCsvDataFiller(file).fill(5).isEmpty());
    }

    @Test
    void shouldReturnAvailableRecordsWhenFileIsTooShort()
            throws IOException {

        Path file = writeCsv("A123BC;ЛиАЗ;100\n");

        assertEquals(1, new FileCsvDataFiller(file).fill(100).size());
    }

    @Test
    void shouldReturnEmptyCollectionForZeroSizeWithoutOpeningFile() {
        Path missing = directory.resolve("missing.csv");

        assertTrue(new FileCsvDataFiller(missing).fill(0).isEmpty());
    }

    @Test
    void shouldRejectNegativeSize() {
        FileCsvDataFiller filler =
                new FileCsvDataFiller(directory.resolve("buses.csv"));

        assertThrows(IllegalArgumentException.class,
                () -> filler.fill(-1));
    }

    @Test
    void shouldReportMissingFile() {
        FileCsvDataFiller filler =
                new FileCsvDataFiller(directory.resolve("missing.csv"));

        assertThrows(UncheckedIOException.class,
                () -> filler.fill(1));
    }


    @Test
    void shouldRejectNullPath() {
        assertThrows(NullPointerException.class,
                () -> new FileCsvDataFiller(null));
    }

    private Path writeCsv(String content) throws IOException {
        return Files.writeString(
                directory.resolve("buses.csv"),
                content,
                StandardCharsets.UTF_8);
    }
}