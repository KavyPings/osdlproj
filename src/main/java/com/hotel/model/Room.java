package com.hotel.model;

/**
 * Model class representing a Hotel Room.
 * Fields: roomNumber, type (Single/Double/Deluxe), pricePerDay, available
 */
public class Room {

    private String roomNumber;
    private String type;        // Single, Double, Deluxe
    private double pricePerDay;
    private boolean available;

    // ─── Constructors ───────────────────────────────────────────────────────────

    public Room() {}

    public Room(String roomNumber, String type, double pricePerDay, boolean available) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerDay = pricePerDay;
        this.available = available;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────────

    public String getRoomNumber()             { return roomNumber; }
    public void   setRoomNumber(String n)     { this.roomNumber = n; }

    public String getType()                   { return type; }
    public void   setType(String t)           { this.type = t; }

    public double getPricePerDay()            { return pricePerDay; }
    public void   setPricePerDay(double p)    { this.pricePerDay = p; }

    public boolean isAvailable()              { return available; }
    public void    setAvailable(boolean a)    { this.available = a; }

    /** Convenience method for TableView display */
    public String getAvailabilityStatus() {
        return available ? "Available" : "Occupied";
    }

    // ─── CSV Serialization ───────────────────────────────────────────────────────

    /**
     * Converts this Room to a CSV line: roomNumber,type,pricePerDay,available
     */
    public String toCSV() {
        return roomNumber + "," + type + "," + pricePerDay + "," + available;
    }

    /**
     * Creates a Room from a CSV line.
     * Expected format: roomNumber,type,pricePerDay,available
     */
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
        return "Room " + roomNumber + " (" + type + ") - ₹" + pricePerDay + "/day";
    }
}
