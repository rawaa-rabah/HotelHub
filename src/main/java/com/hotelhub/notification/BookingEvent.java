package com.hotelhub.notification;

import com.hotelhub.model.Booking;
import java.time.LocalDateTime;

public class BookingEvent {
    private final BookingEventType type;
    private final BookingEventType undoneType;
    private final Booking booking;
    private final LocalDateTime timestamp;

    public BookingEvent(BookingEventType type, Booking booking) {
        this.type = type;
        this.undoneType = type;
        this.booking = booking;
        this.timestamp = LocalDateTime.now();
    }

    public BookingEvent(BookingEventType type, BookingEventType undoneType, Booking booking) {
        this.type = type;
        this.undoneType = undoneType;
        this.booking = booking;
        this.timestamp = LocalDateTime.now();
    }

    public BookingEventType getType() { return type; }
    public BookingEventType getUndoneType() { return undoneType; }
    public Booking getBooking() { return booking; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
