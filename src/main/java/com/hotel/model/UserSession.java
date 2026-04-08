package com.hotel.model;

/**
 * Singleton that stores the current application session.
 */
public class UserSession {

    public enum UserType { ADMIN, CUSTOMER }

    private static UserSession instance;

    private UserType userType;
    private String username;
    private String fullName;
    private String contactNumber;
    private String roomNumber;

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void loginAsAdmin() {
        this.userType = UserType.ADMIN;
        this.username = "Kavy";
        this.fullName = "Kavy";
        this.contactNumber = null;
        this.roomNumber = null;
    }

    public void loginAsCustomer(String username, String fullName, String contactNumber, String roomNumber) {
        this.userType = UserType.CUSTOMER;
        this.username = username;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
    }

    public void logout() {
        this.userType = null;
        this.username = null;
        this.fullName = null;
        this.contactNumber = null;
        this.roomNumber = null;
    }

    public boolean isLoggedIn() {
        return userType != null;
    }

    public boolean isAdmin() {
        return userType == UserType.ADMIN;
    }

    public boolean isCustomer() {
        return userType == UserType.CUSTOMER;
    }

    public UserType getUserType() {
        return userType;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}
