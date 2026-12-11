package com.hotelhub.notification;

public class AuditLogObserver implements BookingObserver {
    private final AuditLog log;
    public AuditLogObserver(AuditLog log) { this.log = log; }

    @Override
    public void onBookingEvent(BookingEvent event) {
        log.record("Event: " + event.getType() + " for Booking: " + event.getBooking().getId());
    }
}