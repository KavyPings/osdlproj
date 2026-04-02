package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Main entry point of the Hotel Management System.
 * Loads the main FXML layout containing the sidebar + content area.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the root layout (sidebar + content pane)
            URL fxmlUrl = getClass().getResource("/com/hotel/view/Main.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find Main.fxml");
            }
            Parent root = FXMLLoader.load(fxmlUrl);

            // Apply CSS stylesheet
            Scene scene = new Scene(root, 1200, 750);
            URL cssUrl = getClass().getResource("/com/hotel/styles/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setTitle("🏨 Hotel Management System");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(650);
            primaryStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load application: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
