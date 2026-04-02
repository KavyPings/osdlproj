package com.hotel.controller;

import com.hotel.model.Room;
import com.hotel.model.ServiceTask;
import com.hotel.utils.FileHandler;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class ServiceController implements Initializable {

    @FXML private ComboBox<String> cbRoomNumber;
    @FXML private ComboBox<String> cbServiceType;
    @FXML private Label lblStatus;

    @FXML private TableView<ServiceTask> taskTable;
    @FXML private TableColumn<ServiceTask, String> colRoomNumber;
    @FXML private TableColumn<ServiceTask, String> colTaskType;
    @FXML private TableColumn<ServiceTask, String> colStatus;

    private ObservableList<ServiceTask> serviceList = FXCollections.observableArrayList();
    
    // Executors mapped by room number so tasks for different rooms can run simultaneously,
    // while tasks for the same room are executed sequentially in FIFO order.
    private final Map<String, ExecutorService> roomExecutors = new HashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize columns
        colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colTaskType.setCellValueFactory(new PropertyValueFactory<>("taskType"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colStatus.setCellFactory(col -> new TableCell<ServiceTask, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("Pending".equals(item)) {
                        setStyle("-fx-text-fill: #FDCB6E; -fx-font-weight: bold;");
                    } else if ("In Progress".equals(item)) {
                        setStyle("-fx-text-fill: #0984E3; -fx-font-weight: bold;");
                    } else if ("Completed".equals(item)) {
                        setStyle("-fx-text-fill: #00B894; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Initialize combo box items
        cbServiceType.setItems(FXCollections.observableArrayList("Cleaning", "Maintenance"));
        taskTable.setItems(serviceList);

        loadOccupiedRooms();
    }

    private void loadOccupiedRooms() {
        // Load only currently occupied rooms
        List<Room> allRooms = FileHandler.loadRooms();
        List<String> occupiedRoomNumbers = allRooms.stream()
                .filter(room -> !room.isAvailable())
                .map(Room::getRoomNumber)
                .collect(Collectors.toList());
        cbRoomNumber.setItems(FXCollections.observableArrayList(occupiedRoomNumbers));
    }

    @FXML
    private void addTask() {
        String roomNumber = cbRoomNumber.getValue();
        String serviceType = cbServiceType.getValue();

        if (roomNumber == null || roomNumber.isEmpty()) {
            showStatus("❌ Please select a room number.", false);
            return;
        }

        if (serviceType == null || serviceType.isEmpty()) {
            showStatus("❌ Please select a service type.", false);
            return;
        }

        // Add task as pending to the UI Memory list
        ServiceTask newTask = new ServiceTask(roomNumber, serviceType, "Pending");
        serviceList.add(newTask);
        
        showStatus("✅ Task added to queue. (" + (serviceList.size() - getCompletedCount()) + " in queue)", true);

        // Submit task to background thread Executor corresponding to the room to ensure FIFO per-room processing
        ExecutorService roomExecutor = roomExecutors.computeIfAbsent(roomNumber, k -> Executors.newSingleThreadExecutor());
        roomExecutor.submit(() -> processTask(newTask));
        
        clearForm();
    }

    private int getCompletedCount() {
        return (int) serviceList.stream().filter(t -> "Completed".equals(t.getStatus())).count();
    }

    /**
     * Executes the task process. Uses Platform.runLater to update the UI thread.
     */
    private void processTask(ServiceTask task) {
        try {
            // Update UI to show In Progress
            Platform.runLater(() -> {
                task.setStatus("In Progress");
                taskTable.refresh();
            });

            // Sleep and Wait based on task type to signify processing
            long sleepTime = "Cleaning".equals(task.getTaskType()) ? 5000 : 7000;
            Thread.sleep(sleepTime);

            // Update UI to show Completed
            Platform.runLater(() -> {
                task.setStatus("Completed");
                taskTable.refresh();
                showStatus("✅ Task completed for Room " + task.getRoomNumber(), true);
            });

        } catch (InterruptedException e) {
            System.err.println("Task was interrupted: " + e.getMessage());
            Platform.runLater(() -> {
                task.setStatus("Failed");
                taskTable.refresh();
            });
            Thread.currentThread().interrupt();
        }
    }

    @FXML
    private void clearForm() {
        cbRoomNumber.setValue(null);
        cbServiceType.setValue(null);
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #00B894; -fx-font-weight: bold;" : "-fx-text-fill: #E17055; -fx-font-weight: bold;");
    }
    
    // Good practice to shut down executor if navigating away, but since it's a hotel app single instance, it may live for the view lifetime.
}
