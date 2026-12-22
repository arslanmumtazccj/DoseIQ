package src.repository;

import java.time.LocalDate;
import src.model.Batch;

public class BatchMapper implements CsvMapper<Batch> {
    @Override
    public Batch fromCsvRow(String[] cols) {
        if (cols.length < 4) {
            throw new IllegalArgumentException("Expected 4 columns, got " + cols.length);
        }
        return new Batch(
                cols[0].trim(),
                cols[1].trim(),
                Integer.parseInt(cols[2].trim()),
                LocalDate.parse(cols[3].trim())
        );
    }

    @Override   
    public String toCsvRow(Batch item) {
        return String.join(",",
                item.getBatchId(),
                item.getMedicineCode(),
                String.valueOf(item.getQuantity()),
                item.getExpiry().toString()
        );
    }

    @Override
    public String header() {
        return "batchId,medicineCode,quantity,expiry";
    }

    @Override
    public String getCode(Batch item) {
        return item.getBatchId();
    }
}
