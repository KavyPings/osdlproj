package com.hotel.model;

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

    public Bill() {}

    public Bill(String billId, String customerName, String contactNumber, String roomNumber,
                String roomType, double pricePerDay, String checkInDate, String checkOutDate, double totalAmount) {
        this.billId = billId;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerDay = pricePerDay;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = totalAmount;
    }

    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }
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
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String toCSV() {
        return billId + "," + customerName + "," + contactNumber + "," + roomNumber + ","
            + roomType + "," + pricePerDay + "," + checkInDate + "," + checkOutDate + "," + totalAmount;
    }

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
        return billId + " - " + customerName + " - Rs " + totalAmount;
    }
}
