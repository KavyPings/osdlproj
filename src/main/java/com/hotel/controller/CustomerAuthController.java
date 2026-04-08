package com.hotel.controller;

import com.hotel.model.Customer;
import com.hotel.model.UserSession;
import com.hotel.utils.AppNavigator;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import com.hotel.utils.Validator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class CustomerAuthController {

    @FXML private TextField tfNewFullName;
    @FXML private TextField tfNewContact;
    @FXML private TextField tfNewUsername;
    @FXML private PasswordField pfNewPassword;
    @FXML private Label lblRegisterStatus;

    @FXML private TextField tfOldUsername;
    @FXML private PasswordField pfOldPassword;
    @FXML private Label lblLoginStatus;

    @FXML
    private void registerCustomer() {
        String fullName = read(tfNewFullName);
        String contact = read(tfNewContact);
        String username = read(tfNewUsername);
        String password = read(pfNewPassword);

        if (!Validator.isValidName(fullName)) {
            lblRegisterStatus.setText("Enter a valid full name.");
            return;
        }
        if (!Validator.isValidContact(contact)) {
            lblRegisterStatus.setText("Mobile number must be 10 digits.");
            return;
        }
        if (!Validator.isNonEmpty(username) || username.contains(",")) {
            lblRegisterStatus.setText("Enter a valid username.");
            return;
        }
        if (!Validator.isNonEmpty(password) || password.contains(",")) {
            lblRegisterStatus.setText("Enter a valid password.");
            return;
        }
        if (HotelService.findCustomer(username) != null) {
            lblRegisterStatus.setText("That username already exists.");
            return;
        }

        Customer customer = new Customer(fullName, username, password, contact, "", false);
        HotelService.upsertCustomer(customer);
        UserSession.getInstance().loginAsCustomer(username, fullName, contact, "");
        AppNavigator.showMainShell();
    }

    @FXML
    private void loginCustomer() {
        String username = read(tfOldUsername);
        String password = read(pfOldPassword);

        Customer customer = HotelService.findCustomer(username);
        if (customer == null || !password.equals(customer.getPassword())) {
            lblLoginStatus.setText("Invalid customer username or password.");
            return;
        }

        UserSession.getInstance().loginAsCustomer(
            customer.getUsername(),
            customer.getFullName(),
            customer.getContactNumber(),
            customer.getRoomNumber()
        );
        AppNavigator.showMainShell();
    }

    @FXML
    private void back() {
        AppNavigator.showLoginChoice();
    }

    private String read(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }
}
