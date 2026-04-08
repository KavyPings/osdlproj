package com.hotel.controller;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.DashboardRow;
import com.hotel.model.FoodOrder;
import com.hotel.model.Room;
import com.hotel.model.ServiceTask;
import com.hotel.model.UserSession;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;
    @FXML private Label lblCard1Title;
    @FXML private Label lblCard1Value;
    @FXML private Label lblCard1Hint;
    @FXML private Label lblCard2Title;
    @FXML private Label lblCard2Value;
    @FXML private Label lblCard2Hint;
    @FXML private Label lblCard3Title;
    @FXML private Label lblCard3Value;
    @FXML private Label lblCard3Hint;
    @FXML private Label lblCard4Title;
    @FXML private Label lblCard4Value;
    @FXML private Label lblCard4Hint;

    @FXML private VBox adminTableCard;
    @FXML private Label lblAdminTableTitle;
    @FXML private TableView<DashboardRow> adminTable;
    @FXML private TableColumn<DashboardRow, String> adminCol1;
    @FXML private TableColumn<DashboardRow, String> adminCol2;
    @FXML private TableColumn<DashboardRow, String> adminCol3;
    @FXML private TableColumn<DashboardRow, String> adminCol4;
    @FXML private TableColumn<DashboardRow, String> adminCol5;
    @FXML private TableColumn<DashboardRow, String> adminCol6;

    @FXML private VBox customerPanel;
    @FXML private CheckBox chkDnd;
    @FXML private Label lblDndStatus;
    @FXML private TableView<ServiceTask> customerHousekeepingTable;
    @FXML private TableColumn<ServiceTask, String> hkColTask;
    @FXML private TableColumn<ServiceTask, String> hkColCreatedBy;
    @FXML private TableColumn<ServiceTask, String> hkColStatus;
    @FXML private TableColumn<ServiceTask, String> hkColStage;
    @FXML private TableColumn<ServiceTask, String> hkColRequestedAt;
    @FXML private TableColumn<ServiceTask, String> hkColEta;
    @FXML private TableView<FoodOrder> customerRoomServiceTable;
    @FXML private TableColumn<FoodOrder, String> rsColItem;
    @FXML private TableColumn<FoodOrder, String> rsColQuantity;
    @FXML private TableColumn<FoodOrder, String> rsColStatus;
    @FXML private TableColumn<FoodOrder, String> rsColStage;
    @FXML private TableColumn<FoodOrder, String> rsColOrderedAt;
    @FXML private TableColumn<FoodOrder, String> rsColEta;

    private final ObservableList<DashboardRow> adminRows = FXCollections.observableArrayList();
    private final ObservableList<ServiceTask> housekeepingRows = FXCollections.observableArrayList();
    private final ObservableList<FoodOrder> roomServiceRows = FXCollections.observableArrayList();
    private final UserSession session = UserSession.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configureAdminTable();
        configureCustomerTables();

        if (session.isAdmin()) {
            loadAdminDashboard();
        } else {
            loadCustomerDashboard();
            startAutoRefresh();
        }
    }

    @FXML
    private void toggleDnd() {
        HotelService.setDoNotDisturb(session.getUsername(), chkDnd.isSelected());
        lblDndStatus.setText(chkDnd.isSelected() ? "DND is ON. Admin cannot assign housekeeping." : "DND is OFF. Housekeeping can be assigned.");
        loadCustomerDashboard();
    }

    private void configureAdminTable() {
        adminCol1.setCellValueFactory(new PropertyValueFactory<>("column1"));
        adminCol2.setCellValueFactory(new PropertyValueFactory<>("column2"));
        adminCol3.setCellValueFactory(new PropertyValueFactory<>("column3"));
        adminCol4.setCellValueFactory(new PropertyValueFactory<>("column4"));
        adminCol5.setCellValueFactory(new PropertyValueFactory<>("column5"));
        adminCol6.setCellValueFactory(new PropertyValueFactory<>("column6"));
        adminTable.setItems(adminRows);
    }

    private void configureCustomerTables() {
        customerHousekeepingTable.setItems(housekeepingRows);
        hkColTask.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getTaskType()));
        hkColCreatedBy.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCreatedBy()));
        hkColStatus.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));
        hkColStage.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStage()));
        hkColRequestedAt.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatTimestamp(item.getValue().getRequestedAt())));
        hkColEta.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatRemaining(item.getValue().getEstimatedCompletionAt(), item.getValue().getStatus())));

        customerRoomServiceTable.setItems(roomServiceRows);
        rsColItem.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getItemName()));
        rsColQuantity.setCellValueFactory(item -> new ReadOnlyStringWrapper(String.valueOf(item.getValue().getQuantity())));
        rsColStatus.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));
        rsColStage.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStage()));
        rsColOrderedAt.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatTimestamp(item.getValue().getTimestamp())));
        rsColEta.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatRemaining(item.getValue().getEstimatedCompletionAt(), item.getValue().getStatus())));
    }

    private void loadAdminDashboard() {
        customerPanel.setManaged(false);
        customerPanel.setVisible(false);
        adminTableCard.setManaged(true);
        adminTableCard.setVisible(true);

        List<Room> rooms = FileHandler.loadRooms();
        List<Booking> bookings = HotelService.getBookingsSorted();
        List<Bill> bills = FileHandler.loadBills();

        long availableRooms = rooms.stream().filter(Room::isAvailable).count();
        long activeBookings = bookings.stream().filter(booking -> "Active".equalsIgnoreCase(booking.getStatus())).count();
        double totalRevenue = bills.stream().mapToDouble(Bill::getTotalAmount).sum();

        lblPageTitle.setText("Admin Dashboard");
        lblPageSubtitle.setText("Live overview of rooms, bookings and overall revenue");
        setCard(lblCard1Title, lblCard1Value, lblCard1Hint, "Total Rooms", String.valueOf(rooms.size()), "All configured hotel rooms");
        setCard(lblCard2Title, lblCard2Value, lblCard2Hint, "Available", String.valueOf(availableRooms), "Ready for the next booking");
        setCard(lblCard3Title, lblCard3Value, lblCard3Hint, "Active Bookings", String.valueOf(activeBookings), "Current in-house guests");
        setCard(lblCard4Title, lblCard4Value, lblCard4Hint, "Revenue", currency(totalRevenue), "Checkout revenue collected so far");
        lblAdminTableTitle.setText("Recent Bookings");

        adminCol1.setText("Booking ID");
        adminCol2.setText("Customer");
        adminCol3.setText("Contact");
        adminCol4.setText("Room");
        adminCol5.setText("Stay");
        adminCol6.setText("Status");

        adminRows.setAll(bookings.stream()
            .map(booking -> new DashboardRow(
                booking.getBookingId(),
                booking.getCustomerName(),
                booking.getContactNumber(),
                booking.getRoomNumber(),
                booking.getCheckInDate() + " to " + booking.getCheckOutDate(),
                booking.getStatus()
            ))
            .toList());
    }

    private void loadCustomerDashboard() {
        adminTableCard.setManaged(false);
        adminTableCard.setVisible(false);
        customerPanel.setManaged(true);
        customerPanel.setVisible(true);

        Customer customer = HotelService.findCustomer(session.getUsername());
        Booking booking = customer == null ? null : HotelService.findActiveBookingForCustomer(customer);
        Room room = booking == null ? null : HotelService.findRoom(booking.getRoomNumber());
        List<ServiceTask> tasks = booking == null ? List.of() : HotelService.getHousekeepingForRoom(booking.getRoomNumber());
        List<FoodOrder> orders = booking == null ? List.of() : HotelService.getFoodOrdersForRoom(booking.getRoomNumber());
        double totalCost = booking == null ? 0.0 : HotelService.getCurrentTotalForRoom(booking.getRoomNumber());

        lblPageTitle.setText("Customer Dashboard");
        lblPageSubtitle.setText(booking == null
            ? "No active room booked yet"
            : "Everything linked to your current stay in room " + booking.getRoomNumber());

        setCard(lblCard1Title, lblCard1Value, lblCard1Hint, "Room Number", booking == null ? "--" : booking.getRoomNumber(), "Current assigned room");
        setCard(lblCard2Title, lblCard2Value, lblCard2Hint, "Room Type", room == null ? "--" : room.getType(), "Your booked room category");
        setCard(lblCard3Title, lblCard3Value, lblCard3Hint, "Housekeeping", String.valueOf(tasks.size()), "Customer and admin raised tasks");
        setCard(lblCard4Title, lblCard4Value, lblCard4Hint, "Total Cost", currency(totalCost), "Room charges plus room service");

        boolean dnd = customer != null && customer.isDoNotDisturb();
        chkDnd.setSelected(dnd);
        chkDnd.setDisable(booking == null);
        lblDndStatus.setText(booking == null
            ? "DND becomes available after check-in."
            : (dnd ? "DND is ON. Admin cannot assign housekeeping." : "DND is OFF. Housekeeping can be assigned."));

        housekeepingRows.setAll(tasks);
        roomServiceRows.setAll(orders);
        customerHousekeepingTable.refresh();
        customerRoomServiceTable.refresh();
    }

    private void startAutoRefresh() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> loadCustomerDashboard()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void setCard(Label title, Label value, Label hint, String titleText, String valueText, String hintText) {
        title.setText(titleText);
        value.setText(valueText);
        hint.setText(hintText);
    }

    private String currency(double value) {
        return "Rs " + String.format("%.2f", value);
    }
}
