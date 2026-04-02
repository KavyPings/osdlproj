package com.hotel.model;

public class ServiceTask {

    private String roomNumber;
    private String taskType;
    private String status;

    public ServiceTask(String roomNumber, String taskType, String status) {
        this.roomNumber = roomNumber;
        this.taskType = taskType;
        this.status = status;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
