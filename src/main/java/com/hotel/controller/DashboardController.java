package com.hotel.controller;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Room;
import com.hotel.utils.FileHandler;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * DashboardController manages the Dashboard screen:
 * - Load and aggregate KPIs (Total Rooms, Available Rooms, Active Bookings, Revenue)
 * - Display recent bookings in a table
 */
public class DashboardController implements Initializable {

    // ─── KPI Cards ───────────────────────────────────────────────────────────────
    @FXML private Label lblTotalRooms;
    @FXML private Label lblAvailableRooms;
    @FXML private Label lblActiveBookings;
    @FXML private Label lblTotalRevenue;

    // ─── Recent Bookings Table ───────────────────────────────────────────────────
    @FXML private TableView<Booking>              recentBookingsTable;
    @FXML private TableColumn<Booking, String>    colBookingId;
    @FXML private TableColumn<Booking, String>    colCustomerName;
    @FXML private TableColumn<Booking, String>    colContact;
    @FXML private TableColumn<Booking, String>    colRoomNumber;
    @FXML private TableColumn<Booking, String>    colCheckIn;
    @FXML private TableColumn<Booking, String>    colCheckOut;
    @FXML private TableColumn<Booking, Double>    colAmount;
    @FXML private TableColumn<Booking, String>    colStatus;

    private ObservableList<Booking> recentList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configure columns
        colBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colCustomerName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
        colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        recentBookingsTable.setItems(recentList);

        loadDashboardData();
    }

    private void loadDashboardData() {
        List<Room> allRooms = FileHandler.loadRooms();
        List<Booking> allBookings = FileHandler.loadBookings();
        List<Bill> allBills = FileHandler.loadBills();

        // 1. Total Rooms
        lblTotalRooms.setText(String.valueOf(allRooms.size()));

        // 2. Available Rooms
        long available = allRooms.stream().filter(Room::isAvailable).count();
        lblAvailableRooms.setText(String.valueOf(available));

        // 3. Active Bookings
        long activeBookings = allBookings.stream()
            .filter(b -> "Active".equals(b.getStatus()))
            .count();
        lblActiveBookings.setText(String.valueOf(activeBookings));

        // 4. Total Revenue
        double totalRevenue = allBills.stream().mapToDouble(Bill::getTotalAmount).sum();
        lblTotalRevenue.setText("₹" + totalRevenue);

        // 5. Populate Table (sort by newest first, assuming append-only list)
        List<Booking> reversed = allBookings.stream()
            .sorted((b1, b2) -> b2.getBookingId().compareTo(b1.getBookingId())) // rough sort
            .collect(Collectors.toList());

        recentList.setAll(reversed);
    }
}
