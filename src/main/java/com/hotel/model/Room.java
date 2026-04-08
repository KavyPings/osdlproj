package com.hotel.model;

public class Room {

    private String roomNumber;
    private String type;
    private double pricePerDay;
    private boolean available;

    public Room() {}

    public Room(String roomNumber, String type, double pricePerDay, boolean available) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerDay = pricePerDay;
        this.available = available;
    }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getAvailabilityStatus() {
        return available ? "Available" : "Occupied";
    }

    public String toCSV() {
        return roomNumber + "," + type + "," + pricePerDay + "," + available;
    }

    public static Room fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length < 4) return null;
        return new Room(
            parts[0].trim(),
            parts[1].trim(),
            Double.parseDouble(parts[2].trim()),
            Boolean.parseBoolean(parts[3].trim())
        );
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ") - Rs " + pricePerDay + "/day";
    }
}
