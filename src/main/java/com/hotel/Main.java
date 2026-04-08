package com.hotel;

import com.hotel.utils.AppNavigator;
import com.hotel.utils.FileHandler;
import com.hotel.utils.ServiceSyncManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        FileHandler.initialize();
        ServiceSyncManager.getInstance().initialize();
        AppNavigator.setPrimaryStage(primaryStage);
        AppNavigator.showLoginChoice();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
