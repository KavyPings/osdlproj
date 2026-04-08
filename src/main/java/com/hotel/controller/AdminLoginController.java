package com.hotel.controller;

import com.hotel.model.UserSession;
import com.hotel.utils.AppNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AdminLoginController {

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblStatus;

    @FXML
    private void login() {
        String username = tfUsername.getText() == null ? "" : tfUsername.getText().trim();
        String password = pfPassword.getText() == null ? "" : pfPassword.getText().trim();

        if ("Kavy".equals(username) && "password".equals(password)) {
            UserSession.getInstance().loginAsAdmin();
            AppNavigator.showMainShell();
            return;
        }

        lblStatus.setText("Invalid admin credentials.");
    }

    @FXML
    private void back() {
        AppNavigator.showLoginChoice();
    }
}
