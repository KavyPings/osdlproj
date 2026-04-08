package com.hotel.controller;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import com.hotel.utils.Validator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class RoomController implements Initializable {

    @FXML private TextField tfRoomNumber;
    @FXML private ComboBox<String> cbRoomType;
    @FXML private TextField tfPrice;
    @FXML private Label lblStatus;

    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String> colRoomNumber;
    @FXML private TableColumn<Room, String> colType;
    @FXML private TableColumn<Room, Double> colPrice;
    @FXML private TableColumn<Room, String> colAvailability;
    @FXML private TableColumn<Room, Void> colAction;

    @FXML private ComboBox<String> cbFilter;

    private final ObservableList<Room> roomList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cbRoomType.setItems(FXCollections.observableArrayList("Single", "Double", "Deluxe"));
        cbFilter.setItems(FXCollections.observableArrayList("All Rooms", "Available Only", "Occupied Only"));
        cbFilter.setValue("All Rooms");

        colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));
        colAvailability.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        setupActionColumn();

        roomTable.setItems(roomList);
        cbFilter.setOnAction(event -> applyFilter());
        loadRooms();
    }

    @FXML
    private void addRoom() {
        String roomNumber = read(tfRoomNumber);
        String roomType = cbRoomType.getValue();
        String priceStr = read(tfPrice);

        if (!Validator.isValidRoomNumber(roomNumber)) {
            showStatus("Enter a valid room number.", false);
            return;
        }
        if (!Validator.isValidRoomType(roomType)) {
            showStatus("Select a room type.", false);
            return;
        }
        if (!Validator.isValidPrice(priceStr)) {
            showStatus("Enter a valid positive room price.", false);
            return;
        }

        List<Room> rooms = FileHandler.loadRooms();
        if (rooms.stream().anyMatch(room -> room.getRoomNumber().equalsIgnoreCase(roomNumber))) {
            showStatus("That room number already exists.", false);
            return;
        }

        rooms.add(new Room(roomNumber, roomType, Double.parseDouble(priceStr), true));
        FileHandler.saveRooms(rooms);
        clearForm();
        loadRooms();
        showStatus("Room " + roomNumber + " added successfully.", true);
    }

    @FXML
    private void applyFilter() {
        List<Room> allRooms = FileHandler.loadRooms();
        String filter = cbFilter.getValue();

        if ("Available Only".equals(filter)) {
            roomList.setAll(allRooms.stream().filter(Room::isAvailable).collect(Collectors.toList()));
        } else if ("Occupied Only".equals(filter)) {
            roomList.setAll(allRooms.stream().filter(room -> !room.isAvailable()).collect(Collectors.toList()));
        } else {
            roomList.setAll(allRooms);
        }
    }

    @FXML
    private void clearForm() {
        tfRoomNumber.clear();
        cbRoomType.setValue(null);
        tfPrice.clear();
    }

    private void setupActionColumn() {
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnCheckout = new Button("Checkout");

            {
                btnCheckout.getStyleClass().add("btn-danger");
                btnCheckout.setOnAction(event -> {
                    Room room = getTableView().getItems().get(getIndex());
                    handleCheckout(room);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                Room room = getTableView().getItems().get(getIndex());
                setGraphic(room.isAvailable() ? null : btnCheckout);
            }
        });
    }

    private void handleCheckout(Room room) {
        List<Booking> bookings = FileHandler.loadBookings();
        Booking activeBooking = bookings.stream()
            .filter(booking -> room.getRoomNumber().equals(booking.getRoomNumber()) && "Active".equalsIgnoreCase(booking.getStatus()))
            .findFirst()
            .orElse(null);

        if (activeBooking == null) {
            showStatus("No active booking found for room " + room.getRoomNumber() + ".", false);
            return;
        }

        LocalDate checkInDate = LocalDate.parse(activeBooking.getCheckInDate());
        LocalDate checkOutDate = LocalDate.parse(activeBooking.getCheckOutDate());
        long daysStayed = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (daysStayed <= 0) {
            daysStayed = 1;
        }

        double roomCharges = room.getPricePerDay() * daysStayed;
        double foodCharges = HotelService.getFoodTotalForRoom(room.getRoomNumber());
        double totalAmount = roomCharges + foodCharges;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Checkout Successful");
        alert.setHeaderText(activeBooking.getCustomerName() + " - Room " + room.getRoomNumber());
        alert.setContentText(
            "Stay: " + activeBooking.getCheckInDate() + " to " + activeBooking.getCheckOutDate() + "\n" +
            "Room Charges: Rs " + String.format("%.2f", roomCharges) + "\n" +
            "Room Service: Rs " + String.format("%.2f", foodCharges) + "\n" +
            "Total Bill: Rs " + String.format("%.2f", totalAmount)
        );
        alert.showAndWait();

        activeBooking.setStatus("Completed");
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
            .filter(item -> item.getRoomNumber().equals(room.getRoomNumber()))
            .findFirst()
            .ifPresent(item -> item.setAvailable(true));
        FileHandler.saveRooms(rooms);

        List<Customer> customers = FileHandler.loadCustomers();
        customers.stream()
            .filter(customer -> room.getRoomNumber().equals(customer.getRoomNumber()))
            .findFirst()
            .ifPresent(customer -> customer.setRoomNumber(""));
        FileHandler.saveCustomers(customers);

        loadRooms();
        showStatus("Room " + room.getRoomNumber() + " checked out successfully.", true);
    }

    private void loadRooms() {
        roomList.setAll(FileHandler.loadRooms());
        applyFilter();
    }

    private String read(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #1f8b4c;" : "-fx-text-fill: #c0392b;");
    }
}
