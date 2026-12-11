package com.hotelhub.model;

import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Builder pattern. A booking has many optional extras, so it is assembled step by step.
 * build() validates the required fields; the date rules (check-out after check-in) are validated
 * by DateRange itself, which throws InvalidDateRangeException.
 */
public class BookingBuilder {

    private Guest guest;
    private Room room;
    private DateRange dateRange;
    private BookingExtras extras = BookingExtras.none();

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder dateRange(DateRange dateRange) {
        this.dateRange = dateRange;
        return this;
    }

    /** Convenience: builds the DateRange (throws InvalidDateRangeException if check-out is not after check-in). */
    public BookingBuilder dates(LocalDate checkIn, LocalDate checkOut) {
        this.dateRange = new DateRange(checkIn, checkOut);
        return this;
    }

    public BookingBuilder extras(BookingExtras extras) {
        this.extras = extras == null ? BookingExtras.none() : extras;
        return this;
    }

    public Booking build() {
        if (guest == null) {
            throw new IllegalStateException("A booking requires a guest");
        }
        if (room == null) {
            throw new IllegalStateException("A booking requires a room");
        }
        if (dateRange == null) {
            throw new IllegalStateException("A booking requires check-in and check-out dates");
        }
        return new Booking(newId(), guest, room, dateRange, extras);
    }

    private static String newId() {
        return "B-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
