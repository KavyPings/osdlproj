package com.hotel.utils;

import java.time.LocalDate;

public class Validator {

    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidRoomNumber(String roomNumber) {
        return isNonEmpty(roomNumber) && !roomNumber.contains(",");
    }

    public static boolean isValidPrice(String price) {
        if (!isNonEmpty(price)) return false;
        try {
            double val = Double.parseDouble(price.trim());
            return val > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidName(String name) {
        return isNonEmpty(name) && !name.contains(",");
    }

    public static boolean isValidContact(String contact) {
        if (!isNonEmpty(contact)) return false;
        return contact.trim().matches("\\d{10}");
    }

    public static boolean isValidRoomType(String type) {
        return "Single".equals(type) || "Double".equals(type) || "Deluxe".equals(type);
    }

    public static boolean isValidDateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) return false;
        return checkOut.isAfter(checkIn);
    }
}
