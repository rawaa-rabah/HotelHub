package com.hotelhub.ui;

import java.time.*;

public class AdjustableClock extends Clock {
    private LocalDate currentDate;
    private ZoneId zone;

    public AdjustableClock(LocalDate startDate, ZoneId zone) {
        this.currentDate = startDate;
        this.zone = zone;
    }
    public void setDate(LocalDate newDate) { this.currentDate = newDate; }

    @Override public ZoneId getZone() { return zone; }
    @Override public Clock withZone(ZoneId zone) { return new AdjustableClock(currentDate, zone); }
    @Override public Instant instant() { return currentDate.atStartOfDay(zone).toInstant(); }
}