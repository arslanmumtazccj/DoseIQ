package src.model;

public class Medicine{
    private String code;
    private String name;
    private double unitPrice;
    private int level;
    private int stock;

    public Medicine(String code, String name, double unitPrice, int level, int stock){
        if(code == null || code.isBlank()){
            throw new IllegalArgumentException("Code cannot be empty!");
        }
        this.code = code.trim();
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Name is required!");
        }
        this.name = name.trim();
        if(unitPrice < 0.0){
            throw new IllegalArgumentException("Unit Price cannot be negative!");
        }
        this.unitPrice = unitPrice;
        if(level < 0){
            throw new IllegalArgumentException("Level cannot be negative!");
        }
        this.level = level;
        if(stock < 0){
            throw new IllegalArgumentException("Stock cannot be negative!");
        }
        this.stock = stock;

    }

    public String getCode(){
        return this.code;
    }
    public String getName(){
        return this.name;
    }
    public double getUnitPrice(){
        return this.unitPrice;
    }
    public int getLevel(){
        return this.level;
    }
    public int getStock(){
        return this.stock;
    }

    public void setName(String name){
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Name is required!");
        }
        this.name = name.trim();
    }

    public void setUnitPrice(double unitPrice){
        if(unitPrice < 0.0){
            throw new IllegalArgumentException("Unit Price cannot be negative!");
        }
        this.unitPrice = unitPrice;
    }
    public void setLevel(int level){
        if(level < 0){
            throw new IllegalArgumentException("Level cannot be negative!");
        }
        this.level = level;
    }
    public void setStock(int stock){
        if(stock < 0){
            throw new IllegalArgumentException("Stock cannot be negative!");
        }
        this.stock = stock;
    }


}