package src.model;
import java.time.LocalDate;

public class Sale {
    private String saleId;
    private String medicineCode;
    private int quantity;
    private double price;
    private LocalDate date;

    public Sale(String saleId, String medicineCode, int quantity, double price, LocalDate date){
        if(saleId == null || saleId.isBlank()){
            throw new IllegalArgumentException("Sale ID cannot be empty");
        }
        this.saleId = saleId.trim();

        if(medicineCode == null || medicineCode.isBlank()){
            throw new IllegalArgumentException("Please enter a medicine code");
        }
        this.medicineCode = medicineCode.trim();

        if(quantity <= 0){
            throw new IllegalArgumentException("Quantity cannot be empty or less than zero");
        }
        this.quantity = quantity;

        if(price < 0.0){
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;

        if(date == null){
            throw new IllegalArgumentException("Please enter a date");
        }
        this.date = date;
    }
    public String getSaleId(){
        return this.saleId;
    }
    public String getMedicineCode(){
        return this.medicineCode;
    }
    public int getQuantity(){
        return this.quantity;
    }
    public double getPrice(){
        return this.price;
    }
    public LocalDate getDate(){
        return this.date;
    }


}
