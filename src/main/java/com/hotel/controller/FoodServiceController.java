package com.hotel.controller;

import com.hotel.model.FoodOrder;
import com.hotel.model.MenuItem;
import com.hotel.model.UserSession;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import com.hotel.utils.ServiceSyncManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

public class FoodServiceController implements Initializable {

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;
    @FXML private Label lblStatus;
    @FXML private VBox orderCard;
    @FXML private ComboBox<MenuItem> cbMenuItem;
    @FXML private Spinner<Integer> spQuantity;
    @FXML private TableView<FoodOrder> orderTable;
    @FXML private TableColumn<FoodOrder, String> colOrderId;
    @FXML private TableColumn<FoodOrder, String> colCustomer;
    @FXML private TableColumn<FoodOrder, String> colRoom;
    @FXML private TableColumn<FoodOrder, String> colItem;
    @FXML private TableColumn<FoodOrder, String> colQuantity;
    @FXML private TableColumn<FoodOrder, String> colStatusText;
    @FXML private TableColumn<FoodOrder, String> colStage;
    @FXML private TableColumn<FoodOrder, String> colTotal;
    @FXML private TableColumn<FoodOrder, String> colTime;
    @FXML private TableColumn<FoodOrder, String> colEta;

    private final ObservableList<FoodOrder> orders = FXCollections.observableArrayList();
    private final UserSession session = UserSession.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colOrderId.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getOrderId()));
        colCustomer.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCustomerUsername()));
        colRoom.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getRoomNumber()));
        colItem.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getItemName()));
        colQuantity.setCellValueFactory(item -> new ReadOnlyStringWrapper(String.valueOf(item.getValue().getQuantity())));
        colStatusText.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));
        colStage.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStage()));
        colTotal.setCellValueFactory(item -> new ReadOnlyStringWrapper("Rs " + String.format("%.2f", item.getValue().getTotalPrice())));
        colTime.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatTimestamp(item.getValue().getTimestamp())));
        colEta.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatRemaining(item.getValue().getEstimatedCompletionAt(), item.getValue().getStatus())));
        orderTable.setItems(orders);

        cbMenuItem.setItems(FXCollections.observableArrayList(FileHandler.loadMenuItems()));
        spQuantity.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        configureForRole();
        loadOrders();
        startAutoRefresh();
    }

    @FXML
    private void placeOrder() {
        MenuItem item = cbMenuItem.getValue();
        int quantity = spQuantity.getValue();

        if (item == null) {
            showStatus("Select a menu item first.", false);
            return;
        }
        if (session.getRoomNumber() == null || session.getRoomNumber().isBlank()) {
            showStatus("You need an active room before ordering room service.", false);
            return;
        }

        FoodOrder order = new FoodOrder(
            "FO" + System.currentTimeMillis(),
            session.getUsername(),
            session.getRoomNumber(),
            item.getItemName(),
            quantity,
            item.getPrice(),
            item.getPrice() * quantity,
            "Pending",
            LocalDateTime.now().toString(),
            "Queued",
            0L,
            "",
            "",
            ""
        );

        List<FoodOrder> allOrders = FileHandler.loadFoodOrders();
        allOrders.add(order);
        FileHandler.saveFoodOrders(allOrders);
        ServiceSyncManager.getInstance().enqueueFoodOrder(order);

        cbMenuItem.setValue(null);
        spQuantity.getValueFactory().setValue(1);
        loadOrders();
        showStatus("Room service order placed successfully.", true);
    }

    private void configureForRole() {
        if (session.isAdmin()) {
            lblPageTitle.setText("Room Service");
            lblPageSubtitle.setText("View the synchronized room service log only");
            orderCard.setManaged(false);
            orderCard.setVisible(false);
            colCustomer.setVisible(true);
            colRoom.setVisible(true);
            return;
        }

        lblPageTitle.setText("Room Service");
        lblPageSubtitle.setText("Order food and beverages directly to your room");
        colCustomer.setVisible(false);
        colRoom.setVisible(false);
    }

    private void loadOrders() {
        List<FoodOrder> loaded = session.isAdmin()
            ? FileHandler.loadFoodOrders()
            : HotelService.getFoodOrdersForRoom(session.getRoomNumber());

        loaded.sort(Comparator.comparing(FoodOrder::getTimestamp).reversed());
        orders.setAll(loaded);
        orderTable.refresh();
    }

    private void startAutoRefresh() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> loadOrders()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #1f8b4c;" : "-fx-text-fill: #c0392b;");
    }
}
