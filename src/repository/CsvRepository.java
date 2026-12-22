package src.repository;

import src.exception.InvalidRecordException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvRepository<T> implements DataRepository<T> {
    private final Path filePath;
    private final CsvMapper<T> mapper;
    private List<T> cache = new ArrayList<>();
    private int skippedCount = 0;
    private final List<String> skippedErrors = new ArrayList<>();

    public CsvRepository(Path filePath, CsvMapper<T> mapper) {
        this.filePath = filePath;
        this.mapper = mapper;
    }

    @Override
    public List<T> load() throws IOException {
        List<T> loaded = new ArrayList<>();
        skippedCount = 0;
        skippedErrors.clear();

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            reader.readLine(); // skip header row (line 1)
            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;

                try {
                    String[] cols = line.split(",", -1);
                    loaded.add(mapper.fromCsvRow(cols));
                } catch (RuntimeException e) {
                    InvalidRecordException invalid = new InvalidRecordException(
                            "Line " + lineNumber + ": " + e.getMessage());
                    skippedCount++;
                    skippedErrors.add(invalid.getMessage());
                    System.err.println("Skipped " + invalid.getMessage());
                }
            }
        }

        this.cache = loaded;
        return new ArrayList<>(cache); // return a copy so callers can't corrupt internal cache
    }

    @Override
    public void save(List<T> items) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(mapper.header());
            writer.newLine();
            for (T item : items) {
                writer.write(mapper.toCsvRow(item));
                writer.newLine();
            }
        }
        this.cache = new ArrayList<>(items);
    }

    @Override
    public Optional<T> findByCode(String code) {
        return cache.stream()
                .filter(item -> mapper.getCode(item).equalsIgnoreCase(code))
                .findFirst();
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public List<String> getSkippedErrors() {
        return new ArrayList<>(skippedErrors);
    }
}