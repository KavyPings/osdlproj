package com.hotel.controller;

import com.hotel.model.Bill;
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
import javafx.scene.layout.HBox;

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * RoomController manages the Rooms screen:
 * - Add new rooms
 * - Display all rooms and their status
 * - Check out an occupied room calculating days based on CheckIn/CheckOut
 */
public class RoomController implements Initializable {

    @FXML private TextField   tfRoomNumber;
    @FXML private ComboBox<String> cbRoomType;
    @FXML private TextField   tfPrice;
    @FXML private Label       lblStatus;

    @FXML private TableView<Room>              roomTable;
    @FXML private TableColumn<Room, String>    colRoomNumber;
    @FXML private TableColumn<Room, String>    colType;
    @FXML private TableColumn<Room, Double>    colPrice;
    @FXML private TableColumn<Room, String>    colAvailability;
    @FXML private TableColumn<Room, Void>      colAction;

    @FXML private ComboBox<String> cbFilter;
    private ObservableList<Room> roomList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cbRoomType.setItems(FXCollections.observableArrayList("Single", "Double", "Deluxe"));
        cbFilter.setItems(FXCollections.observableArrayList("All Rooms", "Available Only", "Occupied Only"));
        cbFilter.setValue("All Rooms");

        colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));
        colAvailability.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));

        colAvailability.setCellFactory(col -> new TableCell<Room, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); } 
                else {
                    setText(item);
                    if ("Available".equals(item)) setStyle("-fx-text-fill: #00B894; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #E17055; -fx-font-weight: bold;");
                }
            }
        });

        setupActionColumn();
        roomTable.setItems(roomList);
        cbFilter.setOnAction(e -> applyFilter());
        loadRooms();
    }

    private void setupActionColumn() {
        colAction.setCellFactory(param -> new TableCell<Room, Void>() {
            private final Button btnCheckout = new Button("Checkout");
            {
                btnCheckout.getStyleClass().add("btn-checkout-small");
                btnCheckout.setOnAction(event -> {
                    Room room = getTableView().getItems().get(getIndex());
                    handleCheckout(room);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Room room = getTableView().getItems().get(getIndex());
                    if (!room.isAvailable()) setGraphic(btnCheckout);
                    else setGraphic(null);
                }
            }
        });
    }

    private void handleCheckout(Room room) {
        List<Booking> bookings = FileHandler.loadBookings();
        Booking activeBooking = bookings.stream()
            .filter(b -> b.getRoomNumber().equals(room.getRoomNumber()) && "Active".equals(b.getStatus()))
            .findFirst().orElse(null);

        if (activeBooking == null) {
            showStatus("❌ Could not find an active booking for Room " + room.getRoomNumber(), false);
            return;
        }

        // Calculate Days between Check-in and Check-out
        LocalDate inDate  = LocalDate.parse(activeBooking.getCheckInDate());
        LocalDate outDate = LocalDate.parse(activeBooking.getCheckOutDate());
        long daysStayed   = ChronoUnit.DAYS.between(inDate, outDate);
        
        // Failsafe if same day checkout
        if (daysStayed <= 0) daysStayed = 1;

        double totalAmount = room.getPricePerDay() * daysStayed;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Checkout Successful");
        alert.setHeaderText("Guest: " + activeBooking.getCustomerName() + " (Room " + room.getRoomNumber() + ")");
        alert.setContentText(
            "Check-In: " + activeBooking.getCheckInDate() + "\n" +
            "Check-Out: " + activeBooking.getCheckOutDate() + "\n" +
            "Total Days: " + daysStayed + "\n" +
            "Rate per Day: ₹" + room.getPricePerDay() + "\n" +
            "-----------------------------\n" +
            "Total Bill: ₹" + totalAmount
        );
        alert.showAndWait();

        activeBooking.setStatus("Completed");
        FileHandler.saveBookings(bookings);

        List<Bill> bills = FileHandler.loadBills();
        String billId = "BILL-" + activeBooking.getBookingId();
        bills.add(new Bill(
            billId, activeBooking.getCustomerName(), activeBooking.getContactNumber(), room.getRoomNumber(), 
            room.getType(), room.getPricePerDay(), activeBooking.getCheckInDate(), activeBooking.getCheckOutDate(), totalAmount
        ));
        FileHandler.saveBills(bills);

        List<Room> rooms = FileHandler.loadRooms();
        for (Room r : rooms) {
            if (r.getRoomNumber().equals(room.getRoomNumber())) {
                r.setAvailable(true);
                break;
            }
        }
        FileHandler.saveRooms(rooms);

        showStatus("✅ Room " + room.getRoomNumber() + " is now free.", true);
        loadRooms();
    }

    @FXML
    private void addRoom() {
        String roomNumber = tfRoomNumber.getText().trim();
        String roomType   = cbRoomType.getValue();
        String priceStr   = tfPrice.getText().trim();

        if (!Validator.isValidRoomNumber(roomNumber)) {
            showStatus("❌ Enter a valid room number.", false); return;
        }
        if (!Validator.isValidRoomType(roomType)) {
            showStatus("❌ Please select a room type.", false); return;
        }
        if (!Validator.isValidPrice(priceStr)) {
            showStatus("❌ Enter a valid positive price.", false); return;
        }

        List<Room> rooms = FileHandler.loadRooms();
        if (rooms.stream().anyMatch(r -> r.getRoomNumber().equalsIgnoreCase(roomNumber))) {
            showStatus("❌ Room number already exists.", false); return;
        }

        rooms.add(new Room(roomNumber, roomType, Double.parseDouble(priceStr), true));
        FileHandler.saveRooms(rooms);

        showStatus("✅ Room " + roomNumber + " added successfully!", true);
        clearForm();
        loadRooms();
    }

    @FXML
    private void applyFilter() {
        String filter = cbFilter.getValue();
        List<Room> all = FileHandler.loadRooms();
        if ("Available Only".equals(filter)) {
            roomList.setAll(all.stream().filter(Room::isAvailable).collect(Collectors.toList()));
        } else if ("Occupied Only".equals(filter)) {
            roomList.setAll(all.stream().filter(r -> !r.isAvailable()).collect(Collectors.toList()));
        } else {
            roomList.setAll(all);
        }
    }

    private void loadRooms() {
        roomList.setAll(FileHandler.loadRooms());
        applyFilter();
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #00B894; -fx-font-weight: bold;" : "-fx-text-fill: #E17055; -fx-font-weight: bold;");
    }

    @FXML
    private void clearForm() {
        tfRoomNumber.clear();
        cbRoomType.setValue(null);
        tfPrice.clear();
    }
}
