package src.repository;

import src.model.Medicine;

public class MedicineMapper implements CsvMapper<Medicine> {
    @Override
    public Medicine fromCsvRow(String[] cols) {
        if (cols.length < 5) {
            throw new IllegalArgumentException("Expected 5 columns, got " + cols.length);
        }
        return new Medicine(
                cols[0].trim(),
                cols[1].trim(),
                Double.parseDouble(cols[2].trim()),
                Integer.parseInt(cols[3].trim()),
                Integer.parseInt(cols[4].trim())
        );
    }

    @Override
    public String toCsvRow(Medicine item) {
        return String.join(",",
                item.getCode(),
                item.getName(),
                String.valueOf(item.getUnitPrice()),
                String.valueOf(item.getLevel()),
                String.valueOf(item.getStock())
        );
    }

    @Override
    public String header() {
        return "code,name,unitPrice,level,stock";
    }

    @Override
    public String getCode(Medicine item) {
        return item.getCode();
    }
}
