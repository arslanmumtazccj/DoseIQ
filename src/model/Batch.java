package src.model;

import java.time.LocalDate;

    public class Batch{
        private String batchId;
        private String medicineCode;
        private int quantity;
        private LocalDate expiry;

        public Batch(String batchId, String medicineCode, int quantity, LocalDate expiry ){
            if(batchId == null || batchId.isBlank()){
                throw new IllegalArgumentException("Batch ID cannot be empty!");
            }
            this.batchId = batchId.trim();

            if(medicineCode == null || medicineCode.isBlank()){
                throw new IllegalArgumentException("Medicine Code cannot be empty!");
            }
            this.medicineCode = medicineCode.trim();

            if(quantity <0){
                throw new IllegalArgumentException("Quantity cannot be negative!");
            }
            this.quantity = quantity;

            if(expiry == null){
                throw new IllegalArgumentException("Expiry Date cannot be empty!");
            }
            this.expiry = expiry;
        }
        public String getBatchId(){
            return this.batchId;
        }
        public String getMedicineCode(){
            return this.medicineCode;
        }
        public int getQuantity(){
            return this.quantity;
        }
        public LocalDate getExpiry(){
            return this.expiry;
        }

        public void setQuantity(int quantity){

            if(quantity <0){
                throw new IllegalArgumentException("Quantity cannot be negative!");
            }
            this.quantity = quantity;


        }
        public void setExpiry(LocalDate expiry){
            if(expiry == null){
                throw new IllegalArgumentException("Expiry Date cannot be empty!");
            }
            this.expiry = expiry;

        }

    }

