package com.hotelhub.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryAuditLog implements AuditLog {
    private final List<AuditEntry> entries = new ArrayList<>();

    @Override public void record(String action) {
        entries.add(new AuditEntry(action));
    }
    @Override public List<AuditEntry> getEntries() { return Collections.unmodifiableList(entries); }
}
