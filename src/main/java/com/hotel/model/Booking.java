package com.hotel.model;

public class Booking {

    private String bookingId;
    private String customerName;
    private String contactNumber;
    private String roomNumber;
    private String checkInDate;
    private String checkOutDate;
    private double totalAmount;
    private String status;

    public Booking() {}

    public Booking(String bookingId, String customerName, String contactNumber,
                   String roomNumber, String checkInDate, String checkOutDate, double totalAmount, String status) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getCheckInDate() { return checkInDate; }
    public void setCheckInDate(String checkInDate) { this.checkInDate = checkInDate; }
    public String getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(String checkOutDate) { this.checkOutDate = checkOutDate; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toCSV() {
        return bookingId + "," + customerName + "," + contactNumber + ","
            + roomNumber + "," + checkInDate + "," + checkOutDate + "," + totalAmount + "," + status;
    }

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
