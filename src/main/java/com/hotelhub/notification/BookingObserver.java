package com.hotelhub.notification;

public interface BookingObserver {
    void onBookingEvent(BookingEvent event);

}
