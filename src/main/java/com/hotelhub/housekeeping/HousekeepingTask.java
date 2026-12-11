package com.hotelhub.housekeeping;

import java.time.LocalDateTime;
import java.util.UUID;

public class HousekeepingTask {
    private final String id;
    private final String roomNumber;
    private TaskStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public HousekeepingTask(String roomNumber) {
        this.id = UUID.randomUUID().toString();
        this.roomNumber = roomNumber;
        this.status = TaskStatus.OPEN;
        this.createdAt = LocalDateTime.now();
    }
    public String getId() { return id; }
    public String getRoomNumber() { return roomNumber; }
    public TaskStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public void complete(LocalDateTime now) {
        this.status = TaskStatus.DONE;
        this.completedAt = now;
    }
}