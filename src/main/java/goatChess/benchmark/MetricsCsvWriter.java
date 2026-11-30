package goatChess.benchmark;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Bezpieczny wątkowo zapis wierszy do pliku CSV (separator {@code ,}).
 * Nagłówek jest zapisywany tylko dla nowego pliku, kolejne uruchomienia dopisują dane.
 * Po każdym wierszu następuje {@code flush}, żeby przerwana seria nie traciła danych.
 */
public class MetricsCsvWriter implements Closeable {
    public static final String PIPELINE_FILE = "pipeline_metrics.csv";
    public static final String BATCH_FILE = "batch_metrics.csv";
    public static final String CLASSIFICATION_FILE = "classification_metrics.csv";
    public static final String ENGINE_CALLS_FILE = "engine_calls.csv";

    private final BufferedWriter writer;

    public MetricsCsvWriter(Path file, String[] header) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            rotateIfHeaderChanged(file, header);
            boolean writeHeader = !Files.exists(file) || Files.size(file) == 0;
            writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            if (writeHeader) {
                writeRow(header);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Nie można otworzyć pliku " + file, e);
        }
    }

    /**
     * Gdy istniejący plik ma inny nagłówek niż obecny format (np. po dodaniu kolumny),
     * przenosi go do {@code <nazwa>.<znacznik czasu>.old.csv}, żeby nie mieszać wierszy
     * o różnej liczbie pól w jednym pliku.
     */
    private static void rotateIfHeaderChanged(Path file, String[] header) throws IOException {
        if (!Files.exists(file) || Files.size(file) == 0) {
            return;
        }
        String existing;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            existing = reader.readLine();
        }
        if (existing != null && existing.startsWith("﻿")) {
            existing = existing.substring(1);
        }
        String expected = String.join(",", header);
        if (expected.equals(existing == null ? null : existing.strip())) {
            return;
        }
        String name = file.getFileName().toString();
        String base = name.endsWith(".csv") ? name.substring(0, name.length() - 4) : name;
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        Path backup = file.resolveSibling(base + "." + stamp + ".old.csv");
        Files.move(file, backup);
        System.err.printf("[MetricsCsvWriter] Zmieniony format %s, stary plik przeniesiony do %s%n",
                name, backup.getFileName());
    }

    /** Tworzy writer dla {@code pipeline_metrics.csv} w podanym katalogu. */
    public static MetricsCsvWriter forPipeline(Path outputDir) {
        return new MetricsCsvWriter(outputDir.resolve(PIPELINE_FILE), PuzzleMetrics.csvHeader());
    }

    public synchronized void write(PuzzleMetrics metrics) {
        writeRow(metrics.toCsvRow());
    }

    public synchronized void writeRow(String... values) {
        try {
            for (int i = 0; i < values.length; i++) {
                if (i > 0) {
                    writer.write(',');
                }
                writer.write(escape(values[i]));
            }
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    @Override
    public synchronized void close() throws IOException {
        writer.close();
    }
}
