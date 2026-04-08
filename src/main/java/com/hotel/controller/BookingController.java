package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.model.UserSession;
import com.hotel.utils.AppNavigator;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import com.hotel.utils.Validator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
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

public class BookingController implements Initializable {

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;
    @FXML private Label lblIdentityHint;
    @FXML private Label lblPasswordHint;
    @FXML private TextField tfCustomerName;
    @FXML private TextField tfContactNumber;
    @FXML private TextField tfUsername;
    @FXML private ComboBox<Room> cbRoom;
    @FXML private DatePicker dpCheckIn;
    @FXML private DatePicker dpCheckOut;
    @FXML private Label lblStatus;

    @FXML private TableView<Room> availableRoomsTable;
    @FXML private TableColumn<Room, String> colRoomNum;
    @FXML private TableColumn<Room, String> colType;
    @FXML private TableColumn<Room, Double> colPrice;

    @FXML private TableView<Booking> bookingsTable;
    @FXML private TableColumn<Booking, String> colBookingId;
    @FXML private TableColumn<Booking, String> colCustomer;
    @FXML private TableColumn<Booking, String> colContact;
    @FXML private TableColumn<Booking, String> colBookedRoom;
    @FXML private TableColumn<Booking, String> colCheckIn;
    @FXML private TableColumn<Booking, String> colCheckOut;
    @FXML private TableColumn<Booking, Double> colAmount;
    @FXML private TableColumn<Booking, String> colStatusText;

    private final ObservableList<Room> availableRooms = FXCollections.observableArrayList();
    private final ObservableList<Booking> bookings = FXCollections.observableArrayList();
    private final UserSession session = UserSession.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colRoomNum.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));
        availableRoomsTable.setItems(availableRooms);

        colBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
        colBookedRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colStatusText.setCellValueFactory(new PropertyValueFactory<>("status"));
        bookingsTable.setItems(bookings);

        availableRoomsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                cbRoom.setValue(newValue);
            }
        });

        refreshAvailableRooms();
        configureForRole();
        loadBookingHistory();
    }

    @FXML
    private void bookRoom() {
        boolean adminMode = session.isAdmin();

        Customer resolvedCustomer = adminMode ? null : resolveCustomerForCurrentSession();
        String name = adminMode ? read(tfCustomerName) : safe(resolvedCustomer.getFullName());
        String contact = adminMode ? read(tfContactNumber) : safe(resolvedCustomer.getContactNumber());
        String username = adminMode ? read(tfUsername) : safe(resolvedCustomer.getUsername());
        Room room = cbRoom.getValue();
        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        if (!adminMode) {
            fillCustomerFields(resolvedCustomer);
        }

        if (!Validator.isValidName(name)) {
            showStatus("Enter a valid customer name.", false);
            return;
        }
        if (!Validator.isValidContact(contact)) {
            showStatus("Contact number must be exactly 10 digits.", false);
            return;
        }
        if (!Validator.isNonEmpty(username) || username.contains(",")) {
            showStatus("Enter a valid username.", false);
            return;
        }
        if (room == null) {
            showStatus("Please select a room.", false);
            return;
        }
        if (!Validator.isValidDateRange(checkIn, checkOut)) {
            showStatus("Check-out date must be after check-in date.", false);
            return;
        }

        Customer customer = adminMode ? HotelService.findCustomer(username) : resolvedCustomer;
        if (!adminMode && customer == null) {
            showStatus("Could not find your customer account.", false);
            return;
        }
        if (!adminMode) {
            name = customer.getFullName();
            contact = customer.getContactNumber();
            username = customer.getUsername();
        }
        if (customer != null && HotelService.findActiveBookingForCustomer(customer) != null) {
            showStatus("This customer already has an active room.", false);
            return;
        }

        List<Room> allRooms = FileHandler.loadRooms();
        Room selectedRoom = allRooms.stream()
            .filter(item -> item.getRoomNumber().equals(room.getRoomNumber()))
            .findFirst()
            .orElse(null);

        if (selectedRoom == null || !selectedRoom.isAvailable()) {
            showStatus("The selected room is no longer available.", false);
            refreshAvailableRooms();
            return;
        }

        long days = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (days <= 0) {
            days = 1;
        }
        double totalAmount = days * selectedRoom.getPricePerDay();

        Booking booking = new Booking(
            "BK" + System.currentTimeMillis(),
            name,
            contact,
            selectedRoom.getRoomNumber(),
            checkIn.toString(),
            checkOut.toString(),
            totalAmount,
            "Active"
        );

        List<Booking> allBookings = FileHandler.loadBookings();
        allBookings.add(booking);
        FileHandler.saveBookings(allBookings);

        selectedRoom.setAvailable(false);
        FileHandler.saveRooms(allRooms);

        Customer updatedCustomer = customer == null
            ? new Customer(name, username, contact, contact, selectedRoom.getRoomNumber(), false)
            : new Customer(name, username, adminMode ? contact : customer.getPassword(), contact, selectedRoom.getRoomNumber(), customer.isDoNotDisturb());
        if (adminMode) {
            updatedCustomer.setPassword(contact);
        }
        HotelService.upsertCustomer(updatedCustomer);

        showStatus("Booking confirmed for room " + selectedRoom.getRoomNumber() + ".", true);
        clearForm();
        refreshAvailableRooms();
        loadBookingHistory();

        if (!adminMode) {
            session.setRoomNumber(selectedRoom.getRoomNumber());
            AppNavigator.showMainShell();
        }
    }

    @FXML
    private void clearForm() {
        cbRoom.setValue(null);
        dpCheckIn.setValue(null);
        dpCheckOut.setValue(null);

        if (session.isAdmin()) {
            tfCustomerName.clear();
            tfContactNumber.clear();
            tfUsername.clear();
        }
    }

    private void configureForRole() {
        if (session.isAdmin()) {
            lblPageTitle.setText("Bookings");
            lblPageSubtitle.setText("Create new guest bookings and review all booking records");
            lblIdentityHint.setText("Create or update a customer login while booking a room.");
            lblPasswordHint.setText("Admin-created customer password will be set to the mobile number.");
            return;
        }

        fillCustomerFields(resolveCustomerForCurrentSession());

        tfCustomerName.setEditable(false);
        tfContactNumber.setEditable(false);
        tfUsername.setEditable(false);
        lblPageTitle.setText("Book Your Room");
        lblPageSubtitle.setText("Finish your room booking to unlock the customer dashboard");
        lblIdentityHint.setText("Your account details are locked to your customer profile.");
        lblPasswordHint.setText("Your existing customer password stays unchanged.");
    }

    private void refreshAvailableRooms() {
        List<Room> available = FileHandler.loadRooms().stream()
            .filter(Room::isAvailable)
            .collect(Collectors.toList());
        availableRooms.setAll(available);
        cbRoom.setItems(FXCollections.observableArrayList(available));
    }

    private void loadBookingHistory() {
        if (session.isAdmin()) {
            bookings.setAll(HotelService.getBookingsSorted());
            return;
        }
        Customer customer = resolveCustomerForCurrentSession();
        bookings.setAll(HotelService.getBookingsForCustomer(customer.getUsername(), customer.getContactNumber()));
    }

    private String read(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private Customer resolveCustomerForCurrentSession() {
        Customer storedCustomer = HotelService.findCustomer(session.getUsername());
        String username = storedCustomer != null && Validator.isNonEmpty(storedCustomer.getUsername())
            ? storedCustomer.getUsername()
            : session.getUsername();
        String fullName = storedCustomer != null && Validator.isValidName(storedCustomer.getFullName())
            ? storedCustomer.getFullName()
            : session.getFullName();
        String contact = storedCustomer != null && Validator.isValidContact(storedCustomer.getContactNumber())
            ? storedCustomer.getContactNumber()
            : session.getContactNumber();
        String roomNumber = storedCustomer != null ? storedCustomer.getRoomNumber() : session.getRoomNumber();

        if (!Validator.isNonEmpty(fullName)) {
            fullName = username;
        }

        return new Customer(
            fullName,
            username,
            storedCustomer != null ? storedCustomer.getPassword() : "",
            contact,
            roomNumber,
            storedCustomer != null && storedCustomer.isDoNotDisturb()
        );
    }

    private void fillCustomerFields(Customer customer) {
        if (customer == null) {
            return;
        }
        tfCustomerName.setText(safe(customer.getFullName()));
        tfContactNumber.setText(safe(customer.getContactNumber()));
        tfUsername.setText(safe(customer.getUsername()));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #1f8b4c;" : "-fx-text-fill: #c0392b;");
    }
}
