package com.hotel.model;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class FeedbackEntry {

    private String feedbackId;
    private String customerUsername;
    private String customerName;
    private String roomNumber;
    private String type;
    private String message;
    private String submittedAt;
    private String status;
    private String adminReply;
    private String repliedAt;

    public FeedbackEntry() {}

    public FeedbackEntry(String feedbackId, String customerUsername, String customerName, String roomNumber, String type,
                         String message, String submittedAt, String status, String adminReply, String repliedAt) {
        this.feedbackId = feedbackId;
        this.customerUsername = customerUsername;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.type = type;
        this.message = message;
        this.submittedAt = submittedAt;
        this.status = status;
        this.adminReply = adminReply;
        this.repliedAt = repliedAt;
    }

    public String getFeedbackId() { return feedbackId; }
    public void setFeedbackId(String feedbackId) { this.feedbackId = feedbackId; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAdminReply() { return adminReply; }
    public void setAdminReply(String adminReply) { this.adminReply = adminReply; }
    public String getRepliedAt() { return repliedAt; }
    public void setRepliedAt(String repliedAt) { this.repliedAt = repliedAt; }

    public String getReplyPreview() {
        return adminReply == null || adminReply.isBlank() ? "Awaiting admin reply" : adminReply;
    }

    public String toCSV() {
        return feedbackId + "," + customerUsername + "," + customerName + "," + roomNumber + "," + type + ","
            + encode(message) + "," + submittedAt + "," + status + "," + encode(adminReply) + "," + repliedAt;
    }

    public static FeedbackEntry fromCSV(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 10) {
            return null;
        }
        return new FeedbackEntry(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            parts[4].trim(),
            decode(parts[5].trim()),
            parts[6].trim(),
            parts[7].trim(),
            decode(parts[8].trim()),
            parts[9].trim()
        );
    }

    private static String encode(String value) {
        String safeValue = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safeValue.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            return value;
        }
    }
}
