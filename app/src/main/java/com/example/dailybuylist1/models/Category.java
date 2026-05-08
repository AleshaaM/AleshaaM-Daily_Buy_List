package com.example.dailybuylist1.models;

public class Category {
    private String category;
    private double total;

    public Category(String category, double total) {
        this.category = category;
        this.total = total;
    }

    public String getCategory() { return category; }
    public double getTotal() { return total; }
}