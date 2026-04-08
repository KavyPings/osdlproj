package com.hotel.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class AppNavigator {

    private static final double APP_WIDTH = 1200;
    private static final double APP_HEIGHT = 750;

    private static Stage primaryStage;
    private static String stylesheet;

    private AppNavigator() {}

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
        URL cssUrl = AppNavigator.class.getResource("/com/hotel/styles/styles.css");
        stylesheet = cssUrl == null ? null : cssUrl.toExternalForm();
    }

    public static void showLoginChoice() {
        show("/com/hotel/view/LoginChoice.fxml", "Malibu Hotel");
    }

    public static void showAdminLogin() {
        show("/com/hotel/view/AdminLogin.fxml", "Malibu Hotel - Admin Login");
    }

    public static void showCustomerAuth() {
        show("/com/hotel/view/CustomerAuth.fxml", "Malibu Hotel - Customer Login");
    }

    public static void showMainShell() {
        show("/com/hotel/view/Main.fxml", "Malibu Hotel");
    }

    public static void show(String fxmlPath, String title) {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary stage is not initialized.");
        }

        try {
            URL fxmlUrl = AppNavigator.class.getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("Cannot find FXML: " + fxmlPath);
            }

            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = new Scene(root, APP_WIDTH, APP_HEIGHT);
            if (stylesheet != null) {
                scene.getStylesheets().add(stylesheet);
            }

            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(650);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to navigate to " + fxmlPath + ": " + e.getMessage());
        }
    }
}
