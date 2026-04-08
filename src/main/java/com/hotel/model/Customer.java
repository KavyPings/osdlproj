package com.hotel.model;

public class Customer {

    private String fullName;
    private String username;
    private String password;
    private String contactNumber;
    private String roomNumber;
    private boolean doNotDisturb;

    public Customer() {}

    public Customer(String fullName, String username, String password, String contactNumber, String roomNumber, boolean doNotDisturb) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
        this.doNotDisturb = doNotDisturb;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public boolean isDoNotDisturb() { return doNotDisturb; }
    public void setDoNotDisturb(boolean doNotDisturb) { this.doNotDisturb = doNotDisturb; }

    public String toCSV() {
        return fullName + "," + username + "," + password + "," + contactNumber + "," + roomNumber + "," + doNotDisturb;
    }

    public static Customer fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 6) {
            return new Customer(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                Boolean.parseBoolean(parts[5].trim())
            );
        }
        if (parts.length >= 5) {
            return new Customer(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                false
            );
        }
        if (parts.length >= 4) {
            String username = parts[0].trim();
            return new Customer(
                username,
                username,
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                false
            );
        }
        return null;
    }

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}
