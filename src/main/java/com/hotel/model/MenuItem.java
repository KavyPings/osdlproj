package com.hotel.model;

/**
 * Model class representing a food/beverage menu item.
 * Admin can add new items; customers see the full menu.
 */
public class MenuItem {

    private String category;   // "Breakfast", "Main Course", "Beverages", "Desserts"
    private String itemName;
    private double price;

    public MenuItem() {}

    public MenuItem(String category, String itemName, double price) {
        this.category = category;
        this.itemName = itemName;
        this.price = price;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────────

    public String getCategory()              { return category; }
    public void   setCategory(String c)      { this.category = c; }

    public String getItemName()              { return itemName; }
    public void   setItemName(String n)      { this.itemName = n; }

    public double getPrice()                 { return price; }
    public void   setPrice(double p)         { this.price = p; }

    // ─── CSV Serialization ───────────────────────────────────────────────────────

    public String toCSV() {
        return category + "," + itemName + "," + price;
    }

    public static MenuItem fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length < 3) return null;
        return new MenuItem(
            parts[0].trim(),
            parts[1].trim(),
            Double.parseDouble(parts[2].trim())
        );
    }

    @Override
    public String toString() {
        return itemName + " - ₹" + price;
    }
}
