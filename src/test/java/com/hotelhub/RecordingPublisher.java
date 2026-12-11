package com.hotelhub.support;

import com.hotelhub.notification.BookingEvent;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.notification.BookingObserver;

import java.util.ArrayList;
import java.util.List;

/** Publisher that just remembers the events, so tests can check them. */
public class RecordingPublisher implements BookingEventPublisher {

    public final List<BookingEvent> events = new ArrayList<>();

    @Override
    public void subscribe(BookingObserver observer) {
    }

    @Override
    public void publish(BookingEvent event) {
        events.add(event);
    }
}
