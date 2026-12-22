package src.repository;

import java.time.LocalDate;
import src.model.Sale;

public class SaleMapper implements CsvMapper<Sale> {
    @Override
    public Sale fromCsvRow(String[] cols) {
        if (cols.length < 5) {
            throw new IllegalArgumentException("Expected 5 columns, got " + cols.length);
        }
        return new Sale(
                cols[0].trim(),
                cols[1].trim(),
                Integer.parseInt(cols[2].trim()),
                Double.parseDouble(cols[3].trim()),
                LocalDate.parse(cols[4].trim())
        );
    }

    @Override
    public String toCsvRow(Sale item) {
        return String.join(",",
                item.getSaleId(),
                item.getMedicineCode(),
                String.valueOf(item.getQuantity()),
                String.valueOf(item.getPrice()),
                item.getDate().toString()
        );
    }

    @Override
    public String header() {
        return "saleId,medicineCode,quantity,price,date";
    }

    @Override
    public String getCode(Sale item) {
        return item.getSaleId();
    }
}
