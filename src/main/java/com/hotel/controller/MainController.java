package com.hotel.controller;

import com.hotel.utils.FileHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

/**
 * MainController manages the overall application shell:
 * - Sidebar navigation button clicks
 */
public class MainController implements Initializable {

    @FXML private StackPane contentArea;   
    @FXML private VBox sidebar;            

    @FXML private Button btnDashboard;
    @FXML private Button btnRooms;
    @FXML private Button btnBookings;
    @FXML private Button btnService;

    private List<Button> navButtons;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        FileHandler.initialize();

        navButtons = Arrays.asList(btnDashboard, btnRooms, btnBookings, btnService);
        loadScreen("Dashboard.fxml", btnDashboard);
    }

    @FXML
    private void showDashboard() {
        loadScreen("Dashboard.fxml", btnDashboard);
    }

    @FXML
    private void showRooms() {
        loadScreen("Rooms.fxml", btnRooms);
    }

    @FXML
    private void showBookings() {
        loadScreen("Booking.fxml", btnBookings);
    }

    @FXML
    private void showService() {
        loadScreen("RoomService.fxml", btnService);
    }

    private void loadScreen(String fxmlFileName, Button activeButton) {
        try {
            URL fxmlUrl = getClass().getResource("/com/hotel/view/" + fxmlFileName);
            if (fxmlUrl == null) {
                System.err.println("Cannot find FXML: " + fxmlFileName);
                return;
            }
            Node screen = FXMLLoader.load(fxmlUrl);
            contentArea.getChildren().setAll(screen);
            setActiveButton(activeButton);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading screen: " + fxmlFileName);
        }
    }

    private void setActiveButton(Button active) {
        for (Button btn : navButtons) {
            btn.getStyleClass().remove("nav-button-active");
            if (!btn.getStyleClass().contains("nav-button")) {
                btn.getStyleClass().add("nav-button");
            }
        }
        if (!active.getStyleClass().contains("nav-button-active")) {
            active.getStyleClass().add("nav-button-active");
        }
    }
}
