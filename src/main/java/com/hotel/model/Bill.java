package com.hotel.model;

/**
 * Model class representing a generated Bill at checkout.
 * Fields: billId, customerName, contactNumber, roomNumber, roomType, 
 *         pricePerDay, checkInDate, checkOutDate, totalAmount
 */
public class Bill {

    private String billId;
    private String customerName;
    private String contactNumber;
    private String roomNumber;
    private String roomType;
    private double pricePerDay;
    private String checkInDate;
    private String checkOutDate;
    private double totalAmount;

    // ─── Constructors ───────────────────────────────────────────────────────────

    public Bill() {}

    public Bill(String billId, String customerName, String contactNumber, String roomNumber, 
                String roomType, double pricePerDay, String checkInDate, String checkOutDate, double totalAmount) {
        this.billId        = billId;
        this.customerName  = customerName;
        this.contactNumber = contactNumber;
        this.roomNumber    = roomNumber;
        this.roomType      = roomType;
        this.pricePerDay   = pricePerDay;
        this.checkInDate   = checkInDate;
        this.checkOutDate  = checkOutDate;
        this.totalAmount   = totalAmount;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────────

    public String getBillId()                { return billId; }
    public void   setBillId(String id)       { this.billId = id; }

    public String getCustomerName()          { return customerName; }
    public void   setCustomerName(String n)  { this.customerName = n; }

    public String getContactNumber()         { return contactNumber; }
    public void   setContactNumber(String c) { this.contactNumber = c; }

    public String getRoomNumber()            { return roomNumber; }
    public void   setRoomNumber(String r)    { this.roomNumber = r; }

    public String getRoomType()              { return roomType; }
    public void   setRoomType(String t)      { this.roomType = t; }

    public double getPricePerDay()           { return pricePerDay; }
    public void   setPricePerDay(double p)   { this.pricePerDay = p; }

    public String getCheckInDate()           { return checkInDate; }
    public void   setCheckInDate(String c)   { this.checkInDate = c; }

    public String getCheckOutDate()          { return checkOutDate; }
    public void   setCheckOutDate(String c)  { this.checkOutDate = c; }

    public double getTotalAmount()           { return totalAmount; }
    public void   setTotalAmount(double t)   { this.totalAmount = t; }

    // ─── CSV Serialization ───────────────────────────────────────────────────────

    /**
     * Converts this Bill to a CSV line.
     * Format: billId,customerName,contactNumber,roomNumber,roomType,pricePerDay,checkInDate,checkOutDate,totalAmount
     */
    public String toCSV() {
        return billId + "," + customerName + "," + contactNumber + "," + roomNumber + ","
             + roomType + "," + pricePerDay + "," + checkInDate + "," + checkOutDate + "," + totalAmount;
    }

    /**
     * Creates a Bill from a CSV line.
     */
    public static Bill fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length < 9) return null;
        return new Bill(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            parts[4].trim(),
            Double.parseDouble(parts[5].trim()),
            parts[6].trim(),
            parts[7].trim(),
            Double.parseDouble(parts[8].trim())
        );
    }

    @Override
    public String toString() {
        return billId + " - " + customerName + " - ₹" + totalAmount;
    }
}
