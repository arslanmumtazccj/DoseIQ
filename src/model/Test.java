package src.model;
import java.time.LocalDate;

public class Test {
    public static void main(String[] args) {
        // Test code can be added here to create instances of Sale, Medicine, and Batch classes
     
        // and test their methods and validations.

        Medicine medicine = new Medicine("M001", "Paracetamol", 0.5, 1, 100);
        Batch batch = new Batch("B001", "M001", 50, LocalDate.of(2025, 12, 31));
        Sale sale = new Sale("S001", "M001", 10, 5.0, LocalDate.now());
        System.out.println("Medicine Code: " + medicine.getCode());
        System.out.println("Medicine Name: " + medicine.getName());
        System.out.println("Medicine Price: " + medicine.getUnitPrice());
        System.out.println("Batch ID: " + batch.getBatchId());
        System.out.println("Batch Quantity: " + batch.getQuantity());
        System.out.println("Batch Expiry Date: " + batch.getExpiry());
        System.out.println("Sale ID: " + sale.getSaleId());
        System.out.println("Sale Quantity: " + sale.getQuantity());
        System.out.println("Sale Price: " + sale.getPrice());
        System.out.println("Sale Date: " + sale.getDate());
    }
    
}