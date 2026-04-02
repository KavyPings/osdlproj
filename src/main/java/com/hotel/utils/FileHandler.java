package com.hotel.utils;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Room;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to handle file-based CSV storage for all data entities.
 */
public class FileHandler {

    // ─── File paths ─────────────────────────────────────────────────────────────
    private static final String DATA_DIR       = "data";
    private static final String ROOMS_FILE     = DATA_DIR + "/rooms.csv";
    private static final String BOOKINGS_FILE  = DATA_DIR + "/bookings.csv";
    private static final String BILLS_FILE     = DATA_DIR + "/bills.csv";

    public static void initialize() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            boolean roomsExisted = new File(ROOMS_FILE).exists() && new File(ROOMS_FILE).length() > 0;
            
            createIfAbsent(ROOMS_FILE);
            createIfAbsent(BOOKINGS_FILE);
            createIfAbsent(BILLS_FILE);

            // Seed pre-added data if rooms.csv was empty
            if (!roomsExisted || loadRooms().isEmpty()) {
                seedDummyData();
            }

        } catch (IOException e) {
            System.err.println("Failed to initialize data directory: " + e.getMessage());
        }
    }

    private static void createIfAbsent(String filePath) throws IOException {
        File f = new File(filePath);
        if (!f.exists()) {
            f.createNewFile();
        }
    }

    private static void seedDummyData() {
        System.out.println("Seeding dummy data...");
        // 10 Dummy Rooms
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

        // 3 Dummy Bookings (Occupying 101, 201, 301)
        List<Booking> bookings = new ArrayList<>();
        LocalDate today = LocalDate.now();
        bookings.add(new Booking("BK1001", "Alice Smith",   "9876543210", "101", today.toString(), today.plusDays(3).toString(), 1500 * 3, "Active"));
        bookings.add(new Booking("BK1002", "Bob Johnson",   "9123456780", "201", today.toString(), today.plusDays(2).toString(), 2500 * 2, "Active"));
        bookings.add(new Booking("BK1003", "Charlie Brown", "9988776655", "301", today.toString(), today.plusDays(5).toString(), 4500 * 5, "Active"));
        saveBookings(bookings);
    }

    // ─── Room CRUD ───────────────────────────────────────────────────────────────

    public static List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        for (String line : readLines(ROOMS_FILE)) {
            Room r = Room.fromCSV(line);
            if (r != null) rooms.add(r);
        }
        return rooms;
    }

    public static void saveRooms(List<Room> rooms) {
        List<String> lines = new ArrayList<>();
        for (Room r : rooms) lines.add(r.toCSV());
        writeLines(ROOMS_FILE, lines);
    }

    // ─── Booking CRUD ────────────────────────────────────────────────────────────

    public static List<Booking> loadBookings() {
        List<Booking> bookings = new ArrayList<>();
        for (String line : readLines(BOOKINGS_FILE)) {
            Booking b = Booking.fromCSV(line);
            if (b != null) bookings.add(b);
        }
        return bookings;
    }

    public static void saveBookings(List<Booking> bookings) {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) lines.add(b.toCSV());
        writeLines(BOOKINGS_FILE, lines);
    }

    // ─── Bill CRUD ───────────────────────────────────────────────────────────────

    public static List<Bill> loadBills() {
        List<Bill> bills = new ArrayList<>();
        for (String line : readLines(BILLS_FILE)) {
            Bill b = Bill.fromCSV(line);
            if (b != null) bills.add(b);
        }
        return bills;
    }

    public static void saveBills(List<Bill> bills) {
        List<String> lines = new ArrayList<>();
        for (Bill b : bills) lines.add(b.toCSV());
        writeLines(BILLS_FILE, lines);
    }

    // ─── Internal helpers ────────────────────────────────────────────────────────

    private static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) lines.add(line);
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
