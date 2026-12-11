package com.hotelhub.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Test clock whose date can be changed (like the AdjustableClock the UI will use). */
public class MutableClock extends Clock {

    private Instant instant;

    public MutableClock(LocalDate date) {
        setDate(date);
    }

    public void setDate(LocalDate date) {
        this.instant = date.atTime(9, 0).toInstant(ZoneOffset.UTC);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
