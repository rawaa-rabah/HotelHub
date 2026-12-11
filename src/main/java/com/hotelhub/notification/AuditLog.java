package com.hotelhub.notification;
import java.util.List;

public interface AuditLog {
    void record(String action);
    List<AuditEntry> getEntries();
}
