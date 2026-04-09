package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.UserSession;
import com.hotel.utils.AppNavigator;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private Label lblSidebarTitle;
    @FXML private Label lblSidebarSubtitle;
    @FXML private Label lblUserName;
    @FXML private Label lblUserRole;
    @FXML private StackPane contentArea;

    @FXML private Button btnDashboard;
    @FXML private Button btnBookings;
    @FXML private Button btnRooms;
    @FXML private Button btnHousekeeping;
    @FXML private Button btnRoomService;
    @FXML private Button btnFeedback;
    @FXML private Button btnBills;

    private final UserSession session = UserSession.getInstance();
    private final List<Button> navButtons = new ArrayList<>();
    private boolean customerHasActiveBooking;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        FileHandler.initialize();
        navButtons.add(btnDashboard);
        navButtons.add(btnBookings);
        navButtons.add(btnRooms);
        navButtons.add(btnHousekeeping);
        navButtons.add(btnRoomService);
        navButtons.add(btnFeedback);
        navButtons.add(btnBills);

        if (!session.isLoggedIn()) {
            AppNavigator.showLoginChoice();
            return;
        }

        configureShell();
    }

    @FXML
    private void showDashboard() {
        loadScreen("Dashboard.fxml", btnDashboard);
    }

    @FXML
    private void showBookings() {
        loadScreen("Booking.fxml", btnBookings);
    }

    @FXML
    private void showRooms() {
        if (session.isAdmin()) {
            loadScreen("Rooms.fxml", btnRooms);
        }
    }

    @FXML
    private void showHousekeeping() {
        if (session.isAdmin() || customerHasActiveBooking) {
            loadScreen("Housekeeping.fxml", btnHousekeeping);
        }
    }

    @FXML
    private void showRoomService() {
        if (session.isAdmin() || customerHasActiveBooking) {
            loadScreen("FoodService.fxml", btnRoomService);
        }
    }

    @FXML
    private void showFeedback() {
        if (session.isAdmin() || customerHasActiveBooking) {
            loadScreen("Feedback.fxml", btnFeedback);
        }
    }

    @FXML
    private void showBills() {
        if (session.isAdmin()) {
            loadScreen("Bills.fxml", btnBills);
        }
    }

    @FXML
    private void logout() {
        session.logout();
        AppNavigator.showLoginChoice();
    }

    private void configureShell() {
        if (session.isAdmin()) {
            lblSidebarTitle.setText("Malibu Hotel");
            lblSidebarSubtitle.setText("Admin console for bookings, rooms and live logs");
            lblUserName.setText(session.getFullName());
            lblUserRole.setText("Administrator");
            configureVisibility(true, true, true, true, true, true, true);
            btnBookings.setText("Bookings");
            loadScreen("Dashboard.fxml", btnDashboard);
            return;
        }

        Customer customer = HotelService.findCustomer(session.getUsername());
        if (customer != null) {
            if (customer.getFullName() != null && !customer.getFullName().isBlank()) {
                session.setFullName(customer.getFullName());
            }
            if (customer.getContactNumber() != null && !customer.getContactNumber().isBlank()) {
                session.setContactNumber(customer.getContactNumber());
            }
            session.setRoomNumber(customer.getRoomNumber());
        }

        Booking activeBooking = customer == null ? null : HotelService.findActiveBookingForCustomer(customer);
        customerHasActiveBooking = activeBooking != null;

        lblSidebarTitle.setText("Malibu Hotel");
        lblSidebarSubtitle.setText(customerHasActiveBooking
            ? "Customer portal for your stay, services and updates"
            : "Complete your booking to unlock your stay dashboard");
        lblUserName.setText(session.getFullName());
        lblUserRole.setText(customerHasActiveBooking ? "Checked In" : "Awaiting Booking");

        if (customerHasActiveBooking) {
            configureVisibility(true, false, false, true, true, true, false);
            loadScreen("Dashboard.fxml", btnDashboard);
        } else {
            configureVisibility(false, true, false, false, false, false, false);
            btnBookings.setText("Book Room");
            loadScreen("Booking.fxml", btnBookings);
        }
    }

    private void configureVisibility(boolean dashboard, boolean bookings, boolean rooms, boolean housekeeping, boolean roomService, boolean feedback, boolean bills) {
        setButtonVisible(btnDashboard, dashboard);
        setButtonVisible(btnBookings, bookings);
        setButtonVisible(btnRooms, rooms);
        setButtonVisible(btnHousekeeping, housekeeping);
        setButtonVisible(btnRoomService, roomService);
        setButtonVisible(btnFeedback, feedback);
        setButtonVisible(btnBills, bills);
    }

    private void setButtonVisible(Button button, boolean visible) {
        button.setVisible(visible);
        button.setManaged(visible);
    }

    private void loadScreen(String fxmlFileName, Button activeButton) {
        try {
            URL fxmlUrl = getClass().getResource("/com/hotel/view/" + fxmlFileName);
            if (fxmlUrl == null) {
                return;
            }
            Node screen = FXMLLoader.load(fxmlUrl);
            contentArea.getChildren().setAll(screen);
            setActiveButton(activeButton);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveButton(Button activeButton) {
        for (Button button : navButtons) {
            button.getStyleClass().remove("nav-button-active");
            if (!button.getStyleClass().contains("nav-button")) {
                button.getStyleClass().add("nav-button");
            }
        }
        if (activeButton != null && !activeButton.getStyleClass().contains("nav-button-active")) {
            activeButton.getStyleClass().add("nav-button-active");
        }
    }
}
