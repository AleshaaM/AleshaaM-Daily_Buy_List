package com.example.dailybuylist1.models;

public class Purchase {
    private long id;
    private String itemName;
    private String category;   // اسم التصنيف النصي (للعرض)
    private double price;
    private int quantity;
    private double totalCost;  // price * quantity
    private long date;         // تاريخ الشراء
    private int categoryId;    // ربط بجدول categories

    // كونستركتور كامل (يُستخدم عند جلب البيانات)
    public Purchase(long id, String itemName, String category, double price, int quantity,
                    double totalCost, long date, int categoryId) {
        this.id = id;
        this.itemName = itemName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.date = date;
        this.categoryId = categoryId;
    }

    // كونستركتور مختصر (يُستخدم عند إضافة جديد - يحسب totalCost تلقائياً)
    public Purchase(String itemName, String category, double price, int quantity) {
        this.itemName = itemName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.totalCost = price * quantity;   // حساب تلقائي
        this.date = System.currentTimeMillis(); // تاريخ اليوم
    }

    // ========== Getters and Setters ==========
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
}