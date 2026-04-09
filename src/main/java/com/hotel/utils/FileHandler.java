package com.hotel.utils;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.FeedbackEntry;
import com.hotel.model.FoodOrder;
import com.hotel.model.MenuItem;
import com.hotel.model.Room;
import com.hotel.model.ServiceTask;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private static final String DATA_DIR = "data";
    private static final String ROOMS_FILE = DATA_DIR + "/rooms.csv";
    private static final String BOOKINGS_FILE = DATA_DIR + "/bookings.csv";
    private static final String BILLS_FILE = DATA_DIR + "/bills.csv";
    private static final String CUSTOMERS_FILE = DATA_DIR + "/customers.csv";
    private static final String TASKS_FILE = DATA_DIR + "/housekeeping.csv";
    private static final String MENU_FILE = DATA_DIR + "/menu.csv";
    private static final String ORDERS_FILE = DATA_DIR + "/food_orders.csv";
    private static final String FEEDBACK_FILE = DATA_DIR + "/feedback.csv";

    public static void initialize() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            boolean roomsExisted = new File(ROOMS_FILE).exists() && new File(ROOMS_FILE).length() > 0;

            createIfAbsent(ROOMS_FILE);
            createIfAbsent(BOOKINGS_FILE);
            createIfAbsent(BILLS_FILE);
            createIfAbsent(CUSTOMERS_FILE);
            createIfAbsent(TASKS_FILE);
            createIfAbsent(MENU_FILE);
            createIfAbsent(ORDERS_FILE);
            createIfAbsent(FEEDBACK_FILE);

            if (!roomsExisted || loadRooms().isEmpty()) {
                seedDummyData();
            }
            if (loadMenuItems().isEmpty()) {
                seedMenu();
            }
        } catch (IOException e) {
            System.err.println("Failed to initialize data directory: " + e.getMessage());
        }
    }

    private static void createIfAbsent(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            file.createNewFile();
        }
    }

    private static void seedDummyData() {
        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room("101", "Single", 1500, false));
        rooms.add(new Room("102", "Single", 1500, true));
        rooms.add(new Room("103", "Single", 1500, true));
        rooms.add(new Room("201", "Double", 2500, false));
        rooms.add(new Room("202", "Double", 2500, true));
        rooms.add(new Room("203", "Double", 2500, true));
        rooms.add(new Room("204", "Double", 2500, true));
        rooms.add(new Room("301", "Deluxe", 4500, false));
        rooms.add(new Room("302", "Deluxe", 4500, true));
        rooms.add(new Room("303", "Deluxe", 4500, true));
        saveRooms(rooms);

        List<Booking> bookings = new ArrayList<>();
        LocalDate today = LocalDate.now();
        bookings.add(new Booking("BK1001", "Alice Smith", "9876543210", "101", today.toString(), today.plusDays(3).toString(), 4500, "Active"));
        bookings.add(new Booking("BK1002", "Bob Johnson", "9123456780", "201", today.toString(), today.plusDays(2).toString(), 5000, "Active"));
        bookings.add(new Booking("BK1003", "Charlie Brown", "9988776655", "301", today.toString(), today.plusDays(5).toString(), 22500, "Active"));
        saveBookings(bookings);

        List<Customer> customers = new ArrayList<>();
        customers.add(new Customer("Alice Smith", "alice", "9876543210", "9876543210", "101", false));
        customers.add(new Customer("Bob Johnson", "bob", "9123456780", "9123456780", "201", false));
        customers.add(new Customer("Charlie Brown", "charlie", "9988776655", "9988776655", "301", false));
        saveCustomers(customers);
    }

    private static void seedMenu() {
        List<MenuItem> menuItems = new ArrayList<>();
        menuItems.add(new MenuItem("Breakfast", "Veg Sandwich", 120));
        menuItems.add(new MenuItem("Breakfast", "Masala Omelette", 140));
        menuItems.add(new MenuItem("Main Course", "Paneer Butter Masala", 280));
        menuItems.add(new MenuItem("Main Course", "Chicken Biryani", 320));
        menuItems.add(new MenuItem("Beverages", "Cold Coffee", 110));
        menuItems.add(new MenuItem("Beverages", "Fresh Lime Soda", 90));
        menuItems.add(new MenuItem("Desserts", "Brownie with Ice Cream", 180));
        saveMenuItems(menuItems);
    }

    public static List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        for (String line : readLines(ROOMS_FILE)) {
            Room room = Room.fromCSV(line);
            if (room != null) {
                rooms.add(room);
            }
        }
        return rooms;
    }

    public static void saveRooms(List<Room> rooms) {
        List<String> lines = new ArrayList<>();
        for (Room room : rooms) {
            lines.add(room.toCSV());
        }
        writeLines(ROOMS_FILE, lines);
    }

    public static List<Booking> loadBookings() {
        List<Booking> bookings = new ArrayList<>();
        for (String line : readLines(BOOKINGS_FILE)) {
            Booking booking = Booking.fromCSV(line);
            if (booking != null) {
                bookings.add(booking);
            }
        }
        return bookings;
    }

    public static void saveBookings(List<Booking> bookings) {
        List<String> lines = new ArrayList<>();
        for (Booking booking : bookings) {
            lines.add(booking.toCSV());
        }
        writeLines(BOOKINGS_FILE, lines);
    }

    public static List<Bill> loadBills() {
        List<Bill> bills = new ArrayList<>();
        for (String line : readLines(BILLS_FILE)) {
            Bill bill = Bill.fromCSV(line);
            if (bill != null) {
                bills.add(bill);
            }
        }
        return bills;
    }

    public static void saveBills(List<Bill> bills) {
        List<String> lines = new ArrayList<>();
        for (Bill bill : bills) {
            lines.add(bill.toCSV());
        }
        writeLines(BILLS_FILE, lines);
    }

    public static List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        for (String line : readLines(CUSTOMERS_FILE)) {
            Customer customer = Customer.fromCSV(line);
            if (customer != null) {
                customers.add(customer);
            }
        }
        return customers;
    }

    public static void saveCustomers(List<Customer> customers) {
        List<String> lines = new ArrayList<>();
        for (Customer customer : customers) {
            lines.add(customer.toCSV());
        }
        writeLines(CUSTOMERS_FILE, lines);
    }

    public static List<ServiceTask> loadServiceTasks() {
        List<ServiceTask> tasks = new ArrayList<>();
        for (String line : readLines(TASKS_FILE)) {
            ServiceTask task = ServiceTask.fromCSV(line);
            if (task != null) {
                tasks.add(task);
            }
        }
        return tasks;
    }

    public static void saveServiceTasks(List<ServiceTask> tasks) {
        List<String> lines = new ArrayList<>();
        for (ServiceTask task : tasks) {
            lines.add(task.toCSV());
        }
        writeLines(TASKS_FILE, lines);
    }

    public static List<MenuItem> loadMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        for (String line : readLines(MENU_FILE)) {
            MenuItem item = MenuItem.fromCSV(line);
            if (item != null) {
                items.add(item);
            }
        }
        return items;
    }

    public static void saveMenuItems(List<MenuItem> menuItems) {
        List<String> lines = new ArrayList<>();
        for (MenuItem item : menuItems) {
            lines.add(item.toCSV());
        }
        writeLines(MENU_FILE, lines);
    }

    public static List<FoodOrder> loadFoodOrders() {
        List<FoodOrder> orders = new ArrayList<>();
        for (String line : readLines(ORDERS_FILE)) {
            FoodOrder order = FoodOrder.fromCSV(line);
            if (order != null) {
                orders.add(order);
            }
        }
        return orders;
    }

    public static void saveFoodOrders(List<FoodOrder> orders) {
        List<String> lines = new ArrayList<>();
        for (FoodOrder order : orders) {
            lines.add(order.toCSV());
        }
        writeLines(ORDERS_FILE, lines);
    }

    public static List<FeedbackEntry> loadFeedbackEntries() {
        List<FeedbackEntry> feedbackEntries = new ArrayList<>();
        for (String line : readLines(FEEDBACK_FILE)) {
            FeedbackEntry feedbackEntry = FeedbackEntry.fromCSV(line);
            if (feedbackEntry != null) {
                feedbackEntries.add(feedbackEntry);
            }
        }
        return feedbackEntries;
    }

    public static void saveFeedbackEntries(List<FeedbackEntry> feedbackEntries) {
        List<String> lines = new ArrayList<>();
        for (FeedbackEntry feedbackEntry : feedbackEntries) {
            lines.add(feedbackEntry.toCSV());
        }
        writeLines(FEEDBACK_FILE, lines);
    }

    private static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading " + filePath + ": " + e.getMessage());
        }
        return lines;
    }

    private static void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing " + filePath + ": " + e.getMessage());
        }
    }
}
