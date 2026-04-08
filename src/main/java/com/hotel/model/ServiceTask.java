package com.hotel.model;

public class ServiceTask {

    private String requestId;
    private String customerUsername;
    private String roomNumber;
    private String taskType;
    private String status;
    private String requestedAt;
    private String stage;
    private String createdBy;
    private long durationSeconds;
    private String startedAt;
    private String estimatedCompletionAt;
    private String completedAt;

    public ServiceTask() {}

    public ServiceTask(String requestId, String customerUsername, String roomNumber, String taskType, String status,
                       String requestedAt, String stage, String createdBy, long durationSeconds, String startedAt,
                       String estimatedCompletionAt, String completedAt) {
        this.requestId = requestId;
        this.customerUsername = customerUsername;
        this.roomNumber = roomNumber;
        this.taskType = taskType;
        this.status = status;
        this.requestedAt = requestedAt;
        this.stage = stage;
        this.createdBy = createdBy;
        this.durationSeconds = durationSeconds;
        this.startedAt = startedAt;
        this.estimatedCompletionAt = estimatedCompletionAt;
        this.completedAt = completedAt;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRequestedAt() { return requestedAt; }
    public void setRequestedAt(String requestedAt) { this.requestedAt = requestedAt; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }
    public String getStartedAt() { return startedAt; }
    public void setStartedAt(String startedAt) { this.startedAt = startedAt; }
    public String getEstimatedCompletionAt() { return estimatedCompletionAt; }
    public void setEstimatedCompletionAt(String estimatedCompletionAt) { this.estimatedCompletionAt = estimatedCompletionAt; }
    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }

    public String toCSV() {
        return requestId + "," + customerUsername + "," + roomNumber + "," + taskType + "," + status + "," + requestedAt
            + "," + stage + "," + createdBy + "," + durationSeconds + "," + startedAt + "," + estimatedCompletionAt + "," + completedAt;
    }

    public static ServiceTask fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 12) {
            return new ServiceTask(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim(),
                parts[6].trim(),
                parts[7].trim(),
                Long.parseLong(parts[8].trim()),
                parts[9].trim(),
                parts[10].trim(),
                parts[11].trim()
            );
        }
        if (parts.length >= 6) {
            return new ServiceTask(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim(),
                parts[4].trim(),
                "customer",
                20L,
                "",
                "",
                ""
            );
        }
        return null;
    }
}
