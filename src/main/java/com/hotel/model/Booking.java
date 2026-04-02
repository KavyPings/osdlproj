package com.hotel.model;

/**
 * Model class representing a Room Booking.
 * Fields: bookingId, customerName, contactNumber, roomNumber, checkInDate, checkOutDate, status
 */
public class Booking {

    private String bookingId;
    private String customerName;
    private String contactNumber;
    private String roomNumber;
    private String checkInDate;
    private String checkOutDate;
    private double totalAmount;
    private String status;   // "Active" or "Completed"

    // ─── Constructors ───────────────────────────────────────────────────────────

    public Booking() {}

    public Booking(String bookingId, String customerName, String contactNumber, 
                   String roomNumber, String checkInDate, String checkOutDate, double totalAmount, String status) {
        this.bookingId     = bookingId;
        this.customerName  = customerName;
        this.contactNumber = contactNumber;
        this.roomNumber    = roomNumber;
        this.checkInDate   = checkInDate;
        this.checkOutDate  = checkOutDate;
        this.totalAmount   = totalAmount;
        this.status        = status;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────────

    public String    getBookingId()               { return bookingId; }
    public void      setBookingId(String id)      { this.bookingId = id; }

    public String    getCustomerName()            { return customerName; }
    public void      setCustomerName(String n)    { this.customerName = n; }

    public String    getContactNumber()           { return contactNumber; }
    public void      setContactNumber(String c)   { this.contactNumber = c; }

    public String    getRoomNumber()              { return roomNumber; }
    public void      setRoomNumber(String r)      { this.roomNumber = r; }

    public String    getCheckInDate()             { return checkInDate; }
    public void      setCheckInDate(String c)     { this.checkInDate = c; }

    public String    getCheckOutDate()            { return checkOutDate; }
    public void      setCheckOutDate(String c)    { this.checkOutDate = c; }

    public double    getTotalAmount()             { return totalAmount; }
    public void      setTotalAmount(double a)     { this.totalAmount = a; }

    public String    getStatus()                  { return status; }
    public void      setStatus(String s)          { this.status = s; }

    // ─── CSV Serialization ───────────────────────────────────────────────────────

    /**
     * Converts this Booking to a CSV line.
     * Format: bookingId,customerName,contactNumber,roomNumber,checkInDate,checkOutDate,totalAmount,status
     */
    public String toCSV() {
        return bookingId + "," + customerName + "," + contactNumber + "," 
             + roomNumber + "," + checkInDate + "," + checkOutDate + "," + totalAmount + "," + status;
    }

    /**
     * Creates a Booking from a CSV line.
     */
    public static Booking fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length < 8) return null;
        return new Booking(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            parts[4].trim(),
            parts[5].trim(),
            Double.parseDouble(parts[6].trim()),
            parts[7].trim()
        );
    }

    @Override
    public String toString() {
        return bookingId + " - " + customerName + " (Room " + roomNumber + ")";
    }
}
