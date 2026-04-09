package com.hotel.controller;

import com.hotel.model.Bill;
import com.hotel.utils.HotelService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.util.ResourceBundle;

public class BillsController implements Initializable {

    @FXML private TableView<Bill> billsTable;
    @FXML private TableColumn<Bill, String> colBillId;
    @FXML private TableColumn<Bill, String> colBookingId;
    @FXML private TableColumn<Bill, String> colCustomer;
    @FXML private TableColumn<Bill, String> colRoom;
    @FXML private TableColumn<Bill, String> colStay;
    @FXML private TableColumn<Bill, String> colRoomCharges;
    @FXML private TableColumn<Bill, String> colFoodCharges;
    @FXML private TableColumn<Bill, String> colTotal;
    @FXML private TableColumn<Bill, Void> colAction;
    @FXML private Label lblStatus;

    private final ObservableList<Bill> bills = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colBillId.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getBillId()));
        colBookingId.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getBookingId()));
        colCustomer.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCustomerName()));
        colRoom.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getRoomNumber()));
        colStay.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCheckInDate() + " to " + item.getValue().getCheckOutDate()));
        colRoomCharges.setCellValueFactory(item -> new ReadOnlyStringWrapper(currency(item.getValue().getRoomCharges())));
        colFoodCharges.setCellValueFactory(item -> new ReadOnlyStringWrapper(currency(item.getValue().getFoodCharges())));
        colTotal.setCellValueFactory(item -> new ReadOnlyStringWrapper(currency(item.getValue().getTotalAmount())));
        setupActionColumn();
        billsTable.setItems(bills);
        billsTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Bill selected = billsTable.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    HotelService.showBillDialog(selected, "Bill Details", selected.getCustomerName() + " - Room " + selected.getRoomNumber());
                }
            }
        });
        loadBills();
    }

    private void setupActionColumn() {
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btnView = new Button("View Bill");

            {
                btnView.getStyleClass().add("btn-secondary");
                btnView.setOnAction(event -> {
                    Bill bill = getTableView().getItems().get(getIndex());
                    HotelService.showBillDialog(bill, "Bill Details", bill.getCustomerName() + " - Room " + bill.getRoomNumber());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnView);
            }
        });
    }

    private void loadBills() {
        bills.setAll(HotelService.getBillsSorted());
        lblStatus.setText(bills.isEmpty() ? "No completed bills yet." : "");
    }

    private String currency(double value) {
        return "Rs " + String.format("%.2f", value);
    }
}
