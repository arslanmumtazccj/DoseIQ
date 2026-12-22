package src.repository;

public interface CsvMapper<T> {
    T fromCsvRow(String[] cols);
    String toCsvRow(T item);
    String header();
    String getCode(T item);
}