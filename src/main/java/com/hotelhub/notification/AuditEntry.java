package com.hotelhub.notification;

import java.time.LocalDateTime;

public class AuditEntry {
    private final String action;
    private final LocalDateTime timestamp;
    public AuditEntry(String action) {
        this.action = action;
        this.timestamp = LocalDateTime.now();
    }
    public String getAction() { return action; }
    public LocalDateTime getTimestamp() { return timestamp; }
}