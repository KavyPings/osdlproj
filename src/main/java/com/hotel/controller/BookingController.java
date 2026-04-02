package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Room;
import com.hotel.utils.FileHandler;
import com.hotel.utils.Validator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * BookingController manages the Booking screen:
 * - Book a room with Customer Name, Contact Number, Room Selection, and Dates
 */
public class BookingController implements Initializable {

    // ─── Booking Form ────────────────────────────────────────────────────────────
    @FXML private TextField         tfCustomerName;
    @FXML private TextField         tfContactNumber;
    @FXML private ComboBox<Room>    cbRoom;
    @FXML private DatePicker        dpCheckIn;
    @FXML private DatePicker        dpCheckOut;
    @FXML private Label             lblStatus;

    // ─── Available Rooms Table ───────────────────────────────────────────────────
    @FXML private TableView<Room>              availableRoomsTable;
    @FXML private TableColumn<Room, String>    colRoomNum;
    @FXML private TableColumn<Room, String>    colType;
    @FXML private TableColumn<Room, Double>    colPrice;

    private ObservableList<Room> availableRooms = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colRoomNum.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));

        availableRoomsTable.setItems(availableRooms);
        availableRoomsTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) cbRoom.setValue(newVal);
            }
        );

        refreshAvailableRooms();
    }

    // ─── Book Room ───────────────────────────────────────────────────────────────

    @FXML
    private void bookRoom() {
        String name    = tfCustomerName.getText() != null ? tfCustomerName.getText().trim() : "";
        String contact = tfContactNumber.getText() != null ? tfContactNumber.getText().trim() : "";
        Room   room    = cbRoom.getValue();
        LocalDate checkIn  = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        // ── Validation ──
        if (!Validator.isValidName(name)) {
            showStatus("❌ Enter a valid customer name.", false); return;
        }
        if (!Validator.isValidContact(contact)) {
            showStatus("❌ Contact must be exactly 10 digits.", false); return;
        }
        if (room == null) {
            showStatus("❌ Please select a room.", false); return;
        }
        if (!Validator.isValidDateRange(checkIn, checkOut)) {
            showStatus("❌ Check-out date must be securely after Check-in date.", false); return;
        }

        // ── Double-booking check ──
        List<Room> allRooms = FileHandler.loadRooms();
        Room freshRoom = allRooms.stream()
            .filter(r -> r.getRoomNumber().equals(room.getRoomNumber()))
            .findFirst().orElse(null);

        if (freshRoom == null || !freshRoom.isAvailable()) {
            showStatus("❌ Room " + room.getRoomNumber() + " is already occupied!", false);
            refreshAvailableRooms();
            return;
        }

        long days = ChronoUnit.DAYS.between(checkIn, checkOut);
        if(days <= 0) days = 1;
        double totalAmount = days * freshRoom.getPricePerDay();

        String bookingId = "BK" + System.currentTimeMillis();
        Booking booking = new Booking(
            bookingId, name, contact, room.getRoomNumber(), 
            checkIn.toString(), checkOut.toString(), totalAmount, "Active"
        );

        freshRoom.setAvailable(false);

        List<Booking> bookings = FileHandler.loadBookings();
        bookings.add(booking);
        FileHandler.saveBookings(bookings);
        FileHandler.saveRooms(allRooms);

        showStatus("✅ Booking confirmed! ID: " + bookingId, true);
        clearForm();
        refreshAvailableRooms();
    }

    // ─── Clear Form ──────────────────────────────────────────────────────────────

    @FXML
    private void clearForm() {
        tfCustomerName.clear();
        tfContactNumber.clear();
        cbRoom.setValue(null);
        dpCheckIn.setValue(null);
        dpCheckOut.setValue(null);
    }

    private void refreshAvailableRooms() {
        List<Room> available = FileHandler.loadRooms().stream()
            .filter(Room::isAvailable)
            .collect(Collectors.toList());

        availableRooms.setAll(available);
        cbRoom.setItems(FXCollections.observableArrayList(available));
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #00B894; -fx-font-weight: bold;" : "-fx-text-fill: #D63031; -fx-font-weight: bold;");
    }
}
