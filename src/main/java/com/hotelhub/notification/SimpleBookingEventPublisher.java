package com.hotelhub.notification;

import java.util.ArrayList;
import java.util.List;

public class SimpleBookingEventPublisher implements BookingEventPublisher {
    private final List<BookingObserver> observers = new ArrayList<>();

    @Override
    public void subscribe(BookingObserver observer) { observers.add(observer); }

    @Override
    public void publish(BookingEvent event) {
        for (BookingObserver observer : observers) {
            observer.onBookingEvent(event);
        }
    }
}