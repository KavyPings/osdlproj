package com.hotel.utils;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.FeedbackEntry;
import com.hotel.model.FoodOrder;
import com.hotel.model.Room;
import com.hotel.model.ServiceTask;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class HotelService {

    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private HotelService() {}

    public static Customer findCustomer(String username) {
        if (!Validator.isNonEmpty(username)) {
            return null;
        }
        List<Customer> customers = FileHandler.loadCustomers();
        for (int index = customers.size() - 1; index >= 0; index--) {
            Customer customer = customers.get(index);
            if (username.equalsIgnoreCase(customer.getUsername())) {
                return customer;
            }
        }
        return null;
    }

    public static Customer findCustomerByRoom(String roomNumber) {
        if (!Validator.isNonEmpty(roomNumber)) {
            return null;
        }
        List<Customer> customers = FileHandler.loadCustomers();
        for (int index = customers.size() - 1; index >= 0; index--) {
            Customer customer = customers.get(index);
            if (roomNumber.equals(customer.getRoomNumber())) {
                return customer;
            }
        }
        return null;
    }

    public static Booking findActiveBookingForCustomer(Customer customer) {
        if (customer == null || !Validator.isNonEmpty(customer.getRoomNumber())) {
            return null;
        }
        return findActiveBookingForRoom(customer.getRoomNumber());
    }

    public static Booking findActiveBookingForRoom(String roomNumber) {
        if (!Validator.isNonEmpty(roomNumber)) {
            return null;
        }
        return FileHandler.loadBookings().stream()
            .filter(booking -> roomNumber.equals(booking.getRoomNumber()) && "Active".equalsIgnoreCase(booking.getStatus()))
            .findFirst()
            .orElse(null);
    }

    public static Room findRoom(String roomNumber) {
        if (!Validator.isNonEmpty(roomNumber)) {
            return null;
        }
        return FileHandler.loadRooms().stream()
            .filter(room -> roomNumber.equals(room.getRoomNumber()))
            .findFirst()
            .orElse(null);
    }

    public static List<String> getBookedRoomNumbers() {
        return FileHandler.loadBookings().stream()
            .filter(booking -> "Active".equalsIgnoreCase(booking.getStatus()))
            .map(Booking::getRoomNumber)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    public static double getFoodTotalForRoom(String roomNumber) {
        return FileHandler.loadFoodOrders().stream()
            .filter(order -> roomNumber.equals(order.getRoomNumber()))
            .mapToDouble(FoodOrder::getTotalPrice)
            .sum();
    }

    public static double getCurrentTotalForRoom(String roomNumber) {
        Booking booking = findActiveBookingForRoom(roomNumber);
        double roomTotal = booking == null ? 0.0 : booking.getTotalAmount();
        return roomTotal + getFoodTotalForRoom(roomNumber);
    }

    public static List<ServiceTask> getHousekeepingForRoom(String roomNumber) {
        return FileHandler.loadServiceTasks().stream()
            .filter(task -> roomNumber.equals(task.getRoomNumber()))
            .sorted(Comparator.comparing(ServiceTask::getRequestedAt).reversed())
            .collect(Collectors.toList());
    }

    public static List<FoodOrder> getFoodOrdersForRoom(String roomNumber) {
        return FileHandler.loadFoodOrders().stream()
            .filter(order -> roomNumber.equals(order.getRoomNumber()))
            .sorted(Comparator.comparing(FoodOrder::getTimestamp).reversed())
            .collect(Collectors.toList());
    }

    public static List<FeedbackEntry> getFeedbackSorted() {
        return FileHandler.loadFeedbackEntries().stream()
            .sorted(Comparator.comparing(FeedbackEntry::getSubmittedAt).reversed())
            .collect(Collectors.toList());
    }

    public static List<FeedbackEntry> getFeedbackForCustomer(String username) {
        if (!Validator.isNonEmpty(username)) {
            return Collections.emptyList();
        }
        return getFeedbackSorted().stream()
            .filter(entry -> username.equalsIgnoreCase(entry.getCustomerUsername()))
            .collect(Collectors.toList());
    }

    public static boolean isRoomOnDnd(String roomNumber) {
        Customer customer = findCustomerByRoom(roomNumber);
        return customer != null && customer.isDoNotDisturb();
    }

    public static void setDoNotDisturb(String username, boolean enabled) {
        Customer customer = findCustomer(username);
        if (customer == null) {
            return;
        }
        customer.setDoNotDisturb(enabled);
        upsertCustomer(customer);
    }

    public static void upsertCustomer(Customer customer) {
        List<Customer> customers = FileHandler.loadCustomers();
        List<Customer> matches = customers.stream()
            .filter(item -> item.getUsername().equalsIgnoreCase(customer.getUsername()))
            .collect(Collectors.toList());

        if (matches.isEmpty()) {
            customers.add(customer);
        } else {
            for (Customer target : matches) {
                target.setFullName(customer.getFullName());
                target.setPassword(customer.getPassword());
                target.setContactNumber(customer.getContactNumber());
                target.setRoomNumber(customer.getRoomNumber());
                target.setDoNotDisturb(customer.isDoNotDisturb());
            }
        }

        FileHandler.saveCustomers(customers);
    }

    public static List<Booking> getBookingsSorted() {
        List<Booking> bookings = FileHandler.loadBookings();
        bookings.sort(Comparator.comparing(Booking::getBookingId).reversed());
        return bookings;
    }

    public static List<Booking> getBookingsForContact(String contactNumber) {
        if (!Validator.isNonEmpty(contactNumber)) {
            return Collections.emptyList();
        }
        return getBookingsSorted().stream()
            .filter(booking -> contactNumber.equals(booking.getContactNumber()))
            .collect(Collectors.toList());
    }

    public static List<Booking> getBookingsForCustomer(String username, String contactNumber) {
        String resolvedContact = contactNumber;
        if (!Validator.isValidContact(resolvedContact) && Validator.isNonEmpty(username)) {
            Customer customer = findCustomer(username);
            if (customer != null) {
                resolvedContact = customer.getContactNumber();
            }
        }
        return getBookingsForContact(resolvedContact);
    }

    public static Bill checkoutRoom(String roomNumber) {
        Booking activeBooking = findActiveBookingForRoom(roomNumber);
        Room room = findRoom(roomNumber);
        if (activeBooking == null || room == null) {
            return null;
        }

        double roomCharges = activeBooking.getTotalAmount();
        double foodCharges = getFoodTotalForRoom(roomNumber);
        double totalAmount = roomCharges + foodCharges;

        List<Booking> bookings = FileHandler.loadBookings();
        bookings.stream()
            .filter(booking -> activeBooking.getBookingId().equals(booking.getBookingId()))
            .findFirst()
            .ifPresent(booking -> booking.setStatus("Completed"));
        FileHandler.saveBookings(bookings);

        List<Bill> bills = FileHandler.loadBills();
        bills.add(new Bill(
            "BILL-" + activeBooking.getBookingId(),
            activeBooking.getCustomerName(),
            activeBooking.getContactNumber(),
            room.getRoomNumber(),
            room.getType(),
            room.getPricePerDay(),
            activeBooking.getCheckInDate(),
            activeBooking.getCheckOutDate(),
            totalAmount
        ));
        FileHandler.saveBills(bills);

        List<Room> rooms = FileHandler.loadRooms();
        rooms.stream()
            .filter(item -> roomNumber.equals(item.getRoomNumber()))
            .findFirst()
            .ifPresent(item -> item.setAvailable(true));
        FileHandler.saveRooms(rooms);

        List<Customer> customers = FileHandler.loadCustomers();
        customers.stream()
            .filter(customer -> roomNumber.equals(customer.getRoomNumber()))
            .forEach(customer -> {
                customer.setRoomNumber("");
                customer.setDoNotDisturb(false);
            });
        FileHandler.saveCustomers(customers);

        return bills.get(bills.size() - 1);
    }

    public static String formatTimestamp(String value) {
        LocalDateTime dateTime = parseDateTime(value);
        return dateTime == null ? "--" : dateTime.format(DISPLAY_TIME);
    }

    public static String formatRemaining(String estimatedCompletionAt, String status) {
        if ("Completed".equalsIgnoreCase(status) || "Delivered".equalsIgnoreCase(status)) {
            return "Done";
        }
        LocalDateTime eta = parseDateTime(estimatedCompletionAt);
        if (eta == null) {
            return "Waiting";
        }
        Duration duration = Duration.between(LocalDateTime.now(), eta);
        long seconds = duration.getSeconds();
        if (seconds <= 0) {
            return "Finishing";
        }
        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;
        return minutes > 0 ? minutes + "m " + remainingSeconds + "s left" : remainingSeconds + "s left";
    }

    public static LocalDateTime parseDateTime(String value) {
        if (!Validator.isNonEmpty(value)) {
            return null;
        }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
