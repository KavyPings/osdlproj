package com.hotel.controller;

import com.hotel.model.Customer;
import com.hotel.model.ServiceTask;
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
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

public class HousekeepingController implements Initializable {

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;
    @FXML private Label lblStatus;
    @FXML private VBox requestCard;
    @FXML private ComboBox<String> cbRoomNumber;
    @FXML private ComboBox<String> cbServiceType;
    @FXML private TableView<ServiceTask> taskTable;
    @FXML private TableColumn<ServiceTask, String> colRequestId;
    @FXML private TableColumn<ServiceTask, String> colRoomNumber;
    @FXML private TableColumn<ServiceTask, String> colCustomer;
    @FXML private TableColumn<ServiceTask, String> colCreatedBy;
    @FXML private TableColumn<ServiceTask, String> colTaskType;
    @FXML private TableColumn<ServiceTask, String> colStatusText;
    @FXML private TableColumn<ServiceTask, String> colStage;
    @FXML private TableColumn<ServiceTask, String> colRequestedAt;
    @FXML private TableColumn<ServiceTask, String> colEta;

    private final ObservableList<ServiceTask> tasks = FXCollections.observableArrayList();
    private final UserSession session = UserSession.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colRequestId.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getRequestId()));
        colRoomNumber.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getRoomNumber()));
        colCustomer.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCustomerUsername()));
        colCreatedBy.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCreatedBy()));
        colTaskType.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getTaskType()));
        colStatusText.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));
        colStage.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStage()));
        colRequestedAt.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatTimestamp(item.getValue().getRequestedAt())));
        colEta.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatRemaining(item.getValue().getEstimatedCompletionAt(), item.getValue().getStatus())));
        taskTable.setItems(tasks);

        cbServiceType.setItems(FXCollections.observableArrayList("Cleaning", "Linen Change", "Maintenance"));
        configureForRole();
        loadTasks();
        startAutoRefresh();
    }

    @FXML
    private void addTask() {
        String roomNumber = session.isAdmin() ? cbRoomNumber.getValue() : session.getRoomNumber();
        String serviceType = cbServiceType.getValue();

        if (roomNumber == null || roomNumber.isBlank()) {
            showStatus("Select a booked room.", false);
            return;
        }
        if (serviceType == null || serviceType.isBlank()) {
            showStatus("Select a housekeeping request type.", false);
            return;
        }

        Customer customer = HotelService.findCustomerByRoom(roomNumber);
        if (customer == null) {
            showStatus("No checked-in customer found for that room.", false);
            return;
        }

        if (session.isAdmin() && customer.isDoNotDisturb()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Room On DND");
            alert.setHeaderText("Room " + roomNumber + " is on Do Not Disturb");
            alert.setContentText("This room cannot receive an admin housekeeping task right now.");
            alert.showAndWait();
            return;
        }

        ServiceTask task = new ServiceTask(
            "HK" + System.currentTimeMillis(),
            customer.getUsername(),
            roomNumber,
            serviceType,
            "Pending",
            LocalDateTime.now().toString(),
            "Queued",
            session.isAdmin() ? "admin" : "customer",
            0L,
            "",
            "",
            ""
        );

        List<ServiceTask> allTasks = FileHandler.loadServiceTasks();
        allTasks.add(task);
        FileHandler.saveServiceTasks(allTasks);
        ServiceSyncManager.getInstance().enqueueHousekeeping(task);

        cbServiceType.setValue(null);
        if (session.isAdmin()) {
            cbRoomNumber.setValue(null);
        }
        loadTasks();
        showStatus("Housekeeping task added successfully.", true);
    }

    private void configureForRole() {
        if (session.isAdmin()) {
            lblPageTitle.setText("Housekeeping");
            lblPageSubtitle.setText("Assign housekeeping to booked rooms and monitor the synchronized log");
            requestCard.setManaged(true);
            requestCard.setVisible(true);
            cbRoomNumber.setManaged(true);
            cbRoomNumber.setVisible(true);
            cbRoomNumber.setItems(FXCollections.observableArrayList(HotelService.getBookedRoomNumbers()));
            cbRoomNumber.setPromptText("Select booked room");
            colCustomer.setVisible(true);
            colCreatedBy.setVisible(true);
            return;
        }

        lblPageTitle.setText("Housekeeping");
        lblPageSubtitle.setText("Raise a housekeeping request for your room. Requests for the same room run one after another.");
        cbRoomNumber.setManaged(false);
        cbRoomNumber.setVisible(false);
        colCustomer.setVisible(false);
        colCreatedBy.setVisible(true);
    }

    private void loadTasks() {
        if (session.isAdmin()) {
            cbRoomNumber.setItems(FXCollections.observableArrayList(HotelService.getBookedRoomNumbers()));
        }

        List<ServiceTask> loaded = session.isAdmin()
            ? FileHandler.loadServiceTasks()
            : HotelService.getHousekeepingForRoom(session.getRoomNumber());

        loaded.sort(Comparator.comparing(ServiceTask::getRequestedAt).reversed());
        tasks.setAll(loaded);
        taskTable.refresh();
    }

    private void startAutoRefresh() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> loadTasks()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #1f8b4c;" : "-fx-text-fill: #c0392b;");
    }
}
