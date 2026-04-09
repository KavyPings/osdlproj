package com.hotel.model;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Bill {

    private String billId;
    private String bookingId;
    private String customerName;
    private String contactNumber;
    private String roomNumber;
    private String roomType;
    private double pricePerDay;
    private String checkInDate;
    private String checkOutDate;
    private double roomCharges;
    private double foodCharges;
    private double totalAmount;
    private String roomServiceDetails;

    public Bill() {}

    public Bill(String billId, String customerName, String contactNumber, String roomNumber,
                String roomType, double pricePerDay, String checkInDate, String checkOutDate, double totalAmount) {
        this(billId, "", customerName, contactNumber, roomNumber, roomType, pricePerDay, checkInDate, checkOutDate,
            totalAmount, 0.0, totalAmount, "");
    }

    public Bill(String billId, String bookingId, String customerName, String contactNumber, String roomNumber,
                String roomType, double pricePerDay, String checkInDate, String checkOutDate,
                double roomCharges, double foodCharges, double totalAmount, String roomServiceDetails) {
        this.billId = billId;
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerDay = pricePerDay;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.roomCharges = roomCharges;
        this.foodCharges = foodCharges;
        this.totalAmount = totalAmount;
        this.roomServiceDetails = roomServiceDetails;
    }

    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }
    public String getCheckInDate() { return checkInDate; }
    public void setCheckInDate(String checkInDate) { this.checkInDate = checkInDate; }
    public String getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(String checkOutDate) { this.checkOutDate = checkOutDate; }
    public double getRoomCharges() { return roomCharges; }
    public void setRoomCharges(double roomCharges) { this.roomCharges = roomCharges; }
    public double getFoodCharges() { return foodCharges; }
    public void setFoodCharges(double foodCharges) { this.foodCharges = foodCharges; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getRoomServiceDetails() { return roomServiceDetails; }
    public void setRoomServiceDetails(String roomServiceDetails) { this.roomServiceDetails = roomServiceDetails; }

    public String toCSV() {
        return billId + "," + bookingId + "," + customerName + "," + contactNumber + "," + roomNumber + ","
            + roomType + "," + pricePerDay + "," + checkInDate + "," + checkOutDate + "," + roomCharges + ","
            + foodCharges + "," + totalAmount + "," + encode(roomServiceDetails);
    }

    public static Bill fromCSV(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length >= 13) {
            return new Bill(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim(),
                Double.parseDouble(parts[6].trim()),
                parts[7].trim(),
                parts[8].trim(),
                Double.parseDouble(parts[9].trim()),
                Double.parseDouble(parts[10].trim()),
                Double.parseDouble(parts[11].trim()),
                decode(parts[12].trim())
            );
        }
        if (parts.length < 9) return null;
        return new Bill(
            parts[0].trim(),
            "",
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            parts[4].trim(),
            Double.parseDouble(parts[5].trim()),
            parts[6].trim(),
            parts[7].trim(),
            Double.parseDouble(parts[8].trim()),
            0.0,
            Double.parseDouble(parts[8].trim()),
            ""
        );
    }

    @Override
    public String toString() {
        return billId + " - " + customerName + " - Rs " + totalAmount;
    }

    private static String encode(String value) {
        String safeValue = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safeValue.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            return value;
        }
    }
}
