package com.hotel.utils;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.FeedbackEntry;
import com.hotel.model.FoodOrder;
import com.hotel.model.Room;
import com.hotel.model.ServiceTask;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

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
        Customer customer = findCustomerByRoom(roomNumber);
        double foodTotal = customer == null || booking == null
            ? 0.0
            : getFoodOrdersForBooking(booking, customer.getUsername()).stream().mapToDouble(FoodOrder::getTotalPrice).sum();
        return roomTotal + foodTotal;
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

    public static List<FoodOrder> getFoodOrdersForStay(String username, String roomNumber) {
        if (!Validator.isNonEmpty(username) || !Validator.isNonEmpty(roomNumber)) {
            return Collections.emptyList();
        }
        Booking booking = findActiveBookingForRoom(roomNumber);
        if (booking == null) {
            return Collections.emptyList();
        }
        return getFoodOrdersForBooking(booking, username).stream()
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

    public static List<Bill> getBillsSorted() {
        return FileHandler.loadBills().stream()
            .sorted(Comparator.comparing(Bill::getBillId).reversed())
            .collect(Collectors.toList());
    }

    public static Optional<Bill> findBillByBookingId(String bookingId) {
        if (!Validator.isNonEmpty(bookingId)) {
            return Optional.empty();
        }
        return FileHandler.loadBills().stream()
            .filter(bill -> bookingId.equalsIgnoreCase(bill.getBookingId()))
            .findFirst();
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

        Customer currentCustomer = findCustomerByRoom(roomNumber);
        double roomCharges = activeBooking.getTotalAmount();
        List<FoodOrder> billedOrders = getFoodOrdersForBooking(activeBooking, currentCustomer == null ? null : currentCustomer.getUsername());
        double foodCharges = billedOrders.stream().mapToDouble(FoodOrder::getTotalPrice).sum();
        double totalAmount = roomCharges + foodCharges;
        String roomServiceDetails = buildRoomServiceBreakdown(billedOrders);

        List<Booking> bookings = FileHandler.loadBookings();
        bookings.stream()
            .filter(booking -> activeBooking.getBookingId().equals(booking.getBookingId()))
            .findFirst()
            .ifPresent(booking -> booking.setStatus("Completed"));
        FileHandler.saveBookings(bookings);

        List<Bill> bills = FileHandler.loadBills();
        bills.add(new Bill(
            "BILL-" + activeBooking.getBookingId(),
            activeBooking.getBookingId(),
            activeBooking.getCustomerName(),
            activeBooking.getContactNumber(),
            room.getRoomNumber(),
            room.getType(),
            room.getPricePerDay(),
            activeBooking.getCheckInDate(),
            activeBooking.getCheckOutDate(),
            roomCharges,
            foodCharges,
            totalAmount,
            roomServiceDetails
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

    public static String buildBillBreakdown(Bill bill) {
        long nights = calculateStayNights(bill.getCheckInDate(), bill.getCheckOutDate());
        StringBuilder builder = new StringBuilder();
        builder.append("Bill ID: ").append(valueOrFallback(bill.getBillId(), "--")).append('\n');
        if (Validator.isNonEmpty(bill.getBookingId())) {
            builder.append("Booking ID: ").append(bill.getBookingId()).append('\n');
        }
        builder.append("Customer: ").append(valueOrFallback(bill.getCustomerName(), "--")).append('\n');
        builder.append("Contact: ").append(valueOrFallback(bill.getContactNumber(), "--")).append('\n');
        builder.append("Room: ").append(valueOrFallback(bill.getRoomNumber(), "--"))
            .append(" (").append(valueOrFallback(bill.getRoomType(), "--")).append(")").append('\n');
        builder.append("Stay: ").append(valueOrFallback(bill.getCheckInDate(), "--"))
            .append(" to ").append(valueOrFallback(bill.getCheckOutDate(), "--")).append('\n');
        builder.append("Nights: ").append(nights).append('\n');
        builder.append("Rate / Day: ").append(currency(bill.getPricePerDay())).append('\n');
        builder.append('\n');
        builder.append("Room Charges: ").append(currency(bill.getRoomCharges())).append('\n');
        builder.append("Room Service Charges: ").append(currency(bill.getFoodCharges())).append('\n');
        builder.append("Total Amount: ").append(currency(bill.getTotalAmount())).append('\n');
        builder.append('\n');
        builder.append("Room Service Details").append('\n');
        builder.append(valueOrFallback(bill.getRoomServiceDetails(), "No room service orders billed."));
        return builder.toString();
    }

    public static void showBillDialog(Bill bill, String title, String header) {
        if (bill == null) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);

        TextArea textArea = new TextArea(buildBillBreakdown(bill));
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefWidth(560);
        textArea.setPrefHeight(420);
        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setExpandableContent(null);
        alert.showAndWait();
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

    private static List<FoodOrder> getFoodOrdersForBooking(Booking booking, String customerUsername) {
        if (booking == null || !Validator.isNonEmpty(booking.getRoomNumber())) {
            return Collections.emptyList();
        }
        LocalDate checkIn = parseDate(booking.getCheckInDate());
        LocalDate checkOut = parseDate(booking.getCheckOutDate());
        LocalDateTime checkoutBoundary = checkOut == null ? null : checkOut.plusDays(1).atStartOfDay();
        return FileHandler.loadFoodOrders().stream()
            .filter(order -> booking.getRoomNumber().equals(order.getRoomNumber()))
            .filter(order -> !Validator.isNonEmpty(customerUsername) || customerUsername.equalsIgnoreCase(order.getCustomerUsername()))
            .filter(order -> {
                LocalDateTime orderedAt = parseDateTime(order.getTimestamp());
                if (orderedAt == null) {
                    return true;
                }
                if (checkIn != null && orderedAt.toLocalDate().isBefore(checkIn)) {
                    return false;
                }
                return checkoutBoundary == null || orderedAt.isBefore(checkoutBoundary);
            })
            .sorted(Comparator.comparing(FoodOrder::getTimestamp))
            .collect(Collectors.toList());
    }

    private static String buildRoomServiceBreakdown(List<FoodOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return "No room service orders billed.";
        }
        return orders.stream()
            .map(order -> "- " + order.getItemName() + " x" + order.getQuantity()
                + " @ " + currency(order.getPrice())
                + " = " + currency(order.getTotalPrice())
                + " [" + formatTimestamp(order.getTimestamp()) + "]")
            .collect(Collectors.joining("\n"));
    }

    private static long calculateStayNights(String checkInDate, String checkOutDate) {
        LocalDate checkIn = parseDate(checkInDate);
        LocalDate checkOut = parseDate(checkOutDate);
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            return 1L;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    private static LocalDate parseDate(String value) {
        if (!Validator.isNonEmpty(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static String currency(double value) {
        return "Rs " + String.format("%.2f", value);
    }

    private static String valueOrFallback(String value, String fallback) {
        return Validator.isNonEmpty(value) ? value : fallback;
    }
}
