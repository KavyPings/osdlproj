package com.hotel.controller;

import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.DashboardRow;
import com.hotel.model.FoodOrder;
import com.hotel.model.Room;
import com.hotel.model.ServiceTask;
import com.hotel.model.UserSession;
import com.hotel.utils.AppNavigator;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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
    @FXML private Button btnCustomerCheckout;
    @FXML private TableView<Booking> customerBookingTable;
    @FXML private TableColumn<Booking, String> bkColBookingId;
    @FXML private TableColumn<Booking, String> bkColRoom;
    @FXML private TableColumn<Booking, String> bkColCheckIn;
    @FXML private TableColumn<Booking, String> bkColCheckOut;
    @FXML private TableColumn<Booking, String> bkColAmount;
    @FXML private TableColumn<Booking, String> bkColStatus;
    @FXML private TableView<ServiceTask> customerHousekeepingTable;
    @FXML private TableColumn<ServiceTask, String> hkColTask;
    @FXML private TableColumn<ServiceTask, String> hkColCreatedBy;
    @FXML private TableColumn<ServiceTask, String> hkColStatus;
    @FXML private TableColumn<ServiceTask, String> hkColStage;
    @FXML private TableColumn<ServiceTask, String> hkColRequestedAt;
    @FXML private TableView<FoodOrder> customerRoomServiceTable;
    @FXML private TableColumn<FoodOrder, String> rsColItem;
    @FXML private TableColumn<FoodOrder, String> rsColQuantity;
    @FXML private TableColumn<FoodOrder, String> rsColStatus;
    @FXML private TableColumn<FoodOrder, String> rsColStage;
    @FXML private TableColumn<FoodOrder, String> rsColOrderedAt;

    private final ObservableList<DashboardRow> adminRows = FXCollections.observableArrayList();
    private final ObservableList<Booking> bookingHistoryRows = FXCollections.observableArrayList();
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

    @FXML
    private void checkoutCurrentRoom() {
        String roomNumber = session.getRoomNumber();
        if (roomNumber == null || roomNumber.isBlank()) {
            return;
        }

        Bill bill = HotelService.checkoutRoom(roomNumber);
        if (bill == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Checkout Unavailable");
            alert.setHeaderText("No active stay found");
            alert.setContentText("This room is already checked out or no active booking exists.");
            alert.showAndWait();
            return;
        }

        session.setRoomNumber("");
        HotelService.showBillDialog(bill, "Checkout Successful", "You have checked out of room " + bill.getRoomNumber());
        AppNavigator.showMainShell();
    }

    private void configureAdminTable() {
        adminCol1.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getColumn1()));
        adminCol2.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getColumn2()));
        adminCol3.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getColumn3()));
        adminCol4.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getColumn4()));
        adminCol5.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getColumn5()));
        adminCol6.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getColumn6()));
        adminTable.setItems(adminRows);
    }

    private void configureCustomerTables() {
        customerBookingTable.setItems(bookingHistoryRows);
        bkColBookingId.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getBookingId()));
        bkColRoom.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getRoomNumber()));
        bkColCheckIn.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCheckInDate()));
        bkColCheckOut.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCheckOutDate()));
        bkColAmount.setCellValueFactory(item -> new ReadOnlyStringWrapper("Rs " + String.format("%.2f", item.getValue().getTotalAmount())));
        bkColStatus.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));

        customerHousekeepingTable.setItems(housekeepingRows);
        hkColTask.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getTaskType()));
        hkColCreatedBy.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCreatedBy()));
        hkColStatus.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));
        hkColStage.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStage()));
        hkColRequestedAt.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatTimestamp(item.getValue().getRequestedAt())));

        customerRoomServiceTable.setItems(roomServiceRows);
        rsColItem.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getItemName()));
        rsColQuantity.setCellValueFactory(item -> new ReadOnlyStringWrapper(String.valueOf(item.getValue().getQuantity())));
        rsColStatus.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));
        rsColStage.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStage()));
        rsColOrderedAt.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatTimestamp(item.getValue().getTimestamp())));

        customerBookingTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Booking selected = customerBookingTable.getSelectionModel().getSelectedItem();
                if (selected != null && "Completed".equalsIgnoreCase(selected.getStatus())) {
                    HotelService.findBillByBookingId(selected.getBookingId())
                        .ifPresent(bill -> HotelService.showBillDialog(bill, "Bill Details", "Bill for room " + bill.getRoomNumber()));
                }
            }
        });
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
        List<Booking> bookingHistory = HotelService.getBookingsForCustomer(
            session.getUsername(),
            customer == null ? session.getContactNumber() : customer.getContactNumber()
        );
        List<ServiceTask> tasks = booking == null ? List.of() : loadHousekeepingRows(booking.getRoomNumber());
        List<FoodOrder> orders = booking == null ? List.of() : loadRoomServiceRows(session.getUsername(), booking.getRoomNumber());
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
        btnCustomerCheckout.setDisable(booking == null);
        lblDndStatus.setText(booking == null
            ? "DND becomes available after check-in."
            : (dnd ? "DND is ON. Admin cannot assign housekeeping." : "DND is OFF. Housekeeping can be assigned."));

        bookingHistoryRows.setAll(bookingHistory);
        housekeepingRows.setAll(tasks);
        roomServiceRows.setAll(orders);
        customerBookingTable.refresh();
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

    private List<ServiceTask> loadHousekeepingRows(String roomNumber) {
        return HotelService.getHousekeepingForRoom(roomNumber);
    }

    private List<FoodOrder> loadRoomServiceRows(String username, String roomNumber) {
        return HotelService.getFoodOrdersForStay(username, roomNumber);
    }
}
