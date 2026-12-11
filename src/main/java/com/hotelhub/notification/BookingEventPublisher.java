package com.hotelhub.notification;

public interface BookingEventPublisher {
    void subscribe(BookingObserver observer);
    void publish(BookingEvent event);
}
