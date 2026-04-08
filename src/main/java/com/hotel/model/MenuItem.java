package com.hotel.model;

public class MenuItem {

    private String category;
    private String itemName;
    private double price;

    public MenuItem() {}

    public MenuItem(String category, String itemName, double price) {
        this.category = category;
        this.itemName = itemName;
        this.price = price;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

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
        return itemName + " - Rs " + price;
    }
}
