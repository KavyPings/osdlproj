package com.hotel.model;

public class FoodOrder {

    private String orderId;
    private String customerUsername;
    private String roomNumber;
    private String itemName;
    private int quantity;
    private double price;
    private double totalPrice;
    private String status;
    private String timestamp;
    private String stage;
    private long durationSeconds;
    private String startedAt;
    private String estimatedCompletionAt;
    private String completedAt;

    public FoodOrder() {}

    public FoodOrder(String orderId, String customerUsername, String roomNumber, String itemName, int quantity,
                     double price, double totalPrice, String status, String timestamp, String stage,
                     long durationSeconds, String startedAt, String estimatedCompletionAt, String completedAt) {
        this.orderId = orderId;
        this.customerUsername = customerUsername;
        this.roomNumber = roomNumber;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
        this.totalPrice = totalPrice;
        this.status = status;
        this.timestamp = timestamp;
        this.stage = stage;
        this.durationSeconds = durationSeconds;
        this.startedAt = startedAt;
        this.estimatedCompletionAt = estimatedCompletionAt;
        this.completedAt = completedAt;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }
    public String getStartedAt() { return startedAt; }
    public void setStartedAt(String startedAt) { this.startedAt = startedAt; }
    public String getEstimatedCompletionAt() { return estimatedCompletionAt; }
    public void setEstimatedCompletionAt(String estimatedCompletionAt) { this.estimatedCompletionAt = estimatedCompletionAt; }
    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }

    public String toCSV() {
        return orderId + "," + customerUsername + "," + roomNumber + "," + itemName + "," + quantity + "," + price + ","
            + totalPrice + "," + status + "," + timestamp + "," + stage + "," + durationSeconds + "," + startedAt + ","
            + estimatedCompletionAt + "," + completedAt;
    }

    public static FoodOrder fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 14) {
            return new FoodOrder(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                Integer.parseInt(parts[4].trim()),
                Double.parseDouble(parts[5].trim()),
                Double.parseDouble(parts[6].trim()),
                parts[7].trim(),
                parts[8].trim(),
                parts[9].trim(),
                Long.parseLong(parts[10].trim()),
                parts[11].trim(),
                parts[12].trim(),
                parts[13].trim()
            );
        }
        if (parts.length >= 9) {
            return new FoodOrder(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                Integer.parseInt(parts[4].trim()),
                Double.parseDouble(parts[5].trim()),
                Double.parseDouble(parts[6].trim()),
                parts[7].trim(),
                parts[8].trim(),
                parts[7].trim(),
                18L,
                "",
                "",
                ""
            );
        }
        return null;
    }

    @Override
    public String toString() {
        return itemName + " x" + quantity + " - Rs " + totalPrice;
    }
}
