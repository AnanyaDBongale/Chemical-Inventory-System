package com.mycompany.chemproject;

public class Chemical {

    private int id;
    private String name;
    private double quantity;
    private String unit;
    private String purchaseDate;
    private String mfgDate;
    private String expiryDate;
    private String status;
    private String description;

    // Default Constructor
    public Chemical() {
    }

    // Constructor without ID (used when creating a new chemical before saving to database)
    public Chemical(String name, double quantity, String unit, String purchaseDate, String mfgDate, String expiryDate, String description) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.purchaseDate = purchaseDate;
        this.mfgDate = mfgDate;
        this.expiryDate = expiryDate;
        this.description = description;
    }

    // Full Constructor with ID and Status (used when loading existing records from database)
    public Chemical(int id, String name, double quantity, String unit, String purchaseDate, String mfgDate, String expiryDate, String status, String description) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.purchaseDate = purchaseDate;
        this.mfgDate = mfgDate;
        this.expiryDate = expiryDate;
        this.status = status;
        this.description = description;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(String purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getMfgDate() {
        return mfgDate;
    }

    public void setMfgDate(String mfgDate) {
        this.mfgDate = mfgDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStatus() {
        return (status != null && !status.isEmpty()) ? status : "SAFE";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}