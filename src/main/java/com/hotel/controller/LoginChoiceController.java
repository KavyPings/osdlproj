package com.hotel.controller;

import com.hotel.utils.AppNavigator;
import javafx.fxml.FXML;

public class LoginChoiceController {

    @FXML
    private void openAdminLogin() {
        AppNavigator.showAdminLogin();
    }

    @FXML
    private void openCustomerLogin() {
        AppNavigator.showCustomerAuth();
    }
}
