package com.hotelhub.notification;

import com.hotelhub.housekeeping.HousekeepingService;

public class HousekeepingObserver implements BookingObserver {
    private final HousekeepingService service;
    public HousekeepingObserver(HousekeepingService service) { this.service = service; }

    @Override
    public void onBookingEvent(BookingEvent event) {
        if (event.getType() == BookingEventType.CHECKED_OUT) {
            service.createTaskFor(event.getBooking().getRoom());
        } else if (event.getType() == BookingEventType.UNDONE && event.getUndoneType() == BookingEventType.CHECKED_OUT) {
            service.removeTaskFor(event.getBooking().getRoom());
        }
    }
}