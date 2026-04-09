package com.hotel.controller;

import com.hotel.model.Customer;
import com.hotel.model.FeedbackEntry;
import com.hotel.model.UserSession;
import com.hotel.utils.FileHandler;
import com.hotel.utils.HotelService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

public class FeedbackController implements Initializable {

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;
    @FXML private VBox submitCard;
    @FXML private ComboBox<String> cbFeedbackType;
    @FXML private TextArea taFeedbackMessage;
    @FXML private VBox adminActionCard;
    @FXML private Label lblSelectedFeedback;
    @FXML private TextArea taAdminReply;
    @FXML private Button btnMarkRegarded;
    @FXML private Button btnSaveReply;
    @FXML private Label lblStatus;
    @FXML private TableView<FeedbackEntry> feedbackTable;
    @FXML private TableColumn<FeedbackEntry, String> colFeedbackId;
    @FXML private TableColumn<FeedbackEntry, String> colCustomer;
    @FXML private TableColumn<FeedbackEntry, String> colRoom;
    @FXML private TableColumn<FeedbackEntry, String> colType;
    @FXML private TableColumn<FeedbackEntry, String> colMessage;
    @FXML private TableColumn<FeedbackEntry, String> colStatus;
    @FXML private TableColumn<FeedbackEntry, String> colReply;
    @FXML private TableColumn<FeedbackEntry, String> colSubmittedAt;

    private final ObservableList<FeedbackEntry> feedbackEntries = FXCollections.observableArrayList();
    private final UserSession session = UserSession.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colFeedbackId.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getFeedbackId()));
        colCustomer.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getCustomerName()));
        colRoom.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getRoomNumber()));
        colType.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getType()));
        colMessage.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getMessage()));
        colStatus.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getStatus()));
        colReply.setCellValueFactory(item -> new ReadOnlyStringWrapper(item.getValue().getReplyPreview()));
        colSubmittedAt.setCellValueFactory(item -> new ReadOnlyStringWrapper(HotelService.formatTimestamp(item.getValue().getSubmittedAt())));
        feedbackTable.setItems(feedbackEntries);

        cbFeedbackType.setItems(FXCollections.observableArrayList("Review", "Concern"));
        feedbackTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> loadSelection(newValue));

        configureForRole();
        loadFeedback();
        startAutoRefresh();
    }

    @FXML
    private void submitFeedback() {
        String feedbackType = cbFeedbackType.getValue();
        String message = read(taFeedbackMessage);

        if (!session.isCustomer() || session.getRoomNumber() == null || session.getRoomNumber().isBlank()) {
            showStatus("Only checked-in customers can send a review or concern.", false);
            return;
        }
        if (feedbackType == null || feedbackType.isBlank()) {
            showStatus("Choose whether you are submitting a review or a concern.", false);
            return;
        }
        if (message.isBlank()) {
            showStatus("Write a short message before submitting.", false);
            return;
        }

        Customer customer = HotelService.findCustomer(session.getUsername());
        String customerName = customer != null && customer.getFullName() != null && !customer.getFullName().isBlank()
            ? customer.getFullName()
            : session.getFullName();

        FeedbackEntry feedbackEntry = new FeedbackEntry(
            "FB" + System.currentTimeMillis(),
            session.getUsername(),
            customerName,
            session.getRoomNumber(),
            feedbackType,
            message,
            LocalDateTime.now().toString(),
            "Open",
            "",
            ""
        );

        List<FeedbackEntry> allFeedback = FileHandler.loadFeedbackEntries();
        allFeedback.add(feedbackEntry);
        FileHandler.saveFeedbackEntries(allFeedback);

        cbFeedbackType.setValue(null);
        taFeedbackMessage.clear();
        loadFeedback();
        showStatus("Your " + feedbackType.toLowerCase() + " has been shared with the admin team.", true);
    }

    @FXML
    private void markSelectedRegarded() {
        FeedbackEntry selected = feedbackTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showStatus("Select a review or concern first.", false);
            return;
        }

        List<FeedbackEntry> allFeedback = FileHandler.loadFeedbackEntries();
        for (FeedbackEntry feedbackEntry : allFeedback) {
            if (feedbackEntry.getFeedbackId().equals(selected.getFeedbackId())) {
                feedbackEntry.setStatus("Regarded");
            }
        }
        FileHandler.saveFeedbackEntries(allFeedback);
        loadFeedback();
        showStatus("Marked " + selected.getFeedbackId() + " as regarded.", true);
    }

    @FXML
    private void saveReply() {
        FeedbackEntry selected = feedbackTable.getSelectionModel().getSelectedItem();
        String reply = read(taAdminReply);

        if (selected == null) {
            showStatus("Select a review or concern before replying.", false);
            return;
        }
        if (reply.isBlank()) {
            showStatus("Write a reply before saving it.", false);
            return;
        }

        List<FeedbackEntry> allFeedback = FileHandler.loadFeedbackEntries();
        for (FeedbackEntry feedbackEntry : allFeedback) {
            if (feedbackEntry.getFeedbackId().equals(selected.getFeedbackId())) {
                feedbackEntry.setAdminReply(reply);
                feedbackEntry.setRepliedAt(LocalDateTime.now().toString());
            }
        }
        FileHandler.saveFeedbackEntries(allFeedback);
        loadFeedback();
        showStatus("Reply saved for " + selected.getFeedbackId() + ".", true);
    }

    private void configureForRole() {
        boolean adminMode = session.isAdmin();

        submitCard.setManaged(!adminMode);
        submitCard.setVisible(!adminMode);
        adminActionCard.setManaged(adminMode);
        adminActionCard.setVisible(adminMode);
        colCustomer.setVisible(adminMode);
        colRoom.setVisible(adminMode);

        if (adminMode) {
            lblPageTitle.setText("Guest Reviews & Concerns");
            lblPageSubtitle.setText("Read customer feedback, mark it regarded and send replies from the admin portal");
            lblSelectedFeedback.setText("Select a row to mark it regarded or send a reply.");
        } else {
            lblPageTitle.setText("Reviews & Concerns");
            lblPageSubtitle.setText("Share feedback about your stay directly with the hotel team");
        }

        setAdminControlsDisabled(true);
    }

    private void loadFeedback() {
        if (session.isAdmin() && taAdminReply.isFocused()) {
            return;
        }

        List<FeedbackEntry> loaded = session.isAdmin()
            ? HotelService.getFeedbackSorted()
            : HotelService.getFeedbackForCustomer(session.getUsername());

        FeedbackEntry selected = feedbackTable.getSelectionModel().getSelectedItem();
        String selectedId = selected == null ? null : selected.getFeedbackId();

        feedbackEntries.setAll(loaded);
        feedbackTable.refresh();

        if (selectedId != null) {
            for (FeedbackEntry feedbackEntry : loaded) {
                if (feedbackEntry.getFeedbackId().equals(selectedId)) {
                    feedbackTable.getSelectionModel().select(feedbackEntry);
                    return;
                }
            }
        }

        if (session.isAdmin() && loaded.isEmpty()) {
            loadSelection(null);
        }
    }

    private void loadSelection(FeedbackEntry feedbackEntry) {
        if (!session.isAdmin()) {
            return;
        }

        if (feedbackEntry == null) {
            lblSelectedFeedback.setText("Select a row to mark it regarded or send a reply.");
            taAdminReply.clear();
            setAdminControlsDisabled(true);
            return;
        }

        lblSelectedFeedback.setText(
            feedbackEntry.getType() + " from " + feedbackEntry.getCustomerName()
                + " in room " + feedbackEntry.getRoomNumber()
                + " (" + feedbackEntry.getStatus() + ")"
        );
        taAdminReply.setText(feedbackEntry.getAdminReply() == null ? "" : feedbackEntry.getAdminReply());
        setAdminControlsDisabled(false);
    }

    private void setAdminControlsDisabled(boolean disabled) {
        btnMarkRegarded.setDisable(disabled);
        btnSaveReply.setDisable(disabled);
        taAdminReply.setDisable(disabled);
    }

    private void startAutoRefresh() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> loadFeedback()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private String read(TextArea area) {
        return area.getText() == null ? "" : area.getText().trim();
    }

    private void showStatus(String message, boolean success) {
        lblStatus.setText(message);
        lblStatus.setStyle(success ? "-fx-text-fill: #1f8b4c;" : "-fx-text-fill: #c0392b;");
    }
}
