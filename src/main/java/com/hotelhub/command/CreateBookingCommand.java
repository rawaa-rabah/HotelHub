package com.hotelhub.command;

import com.hotelhub.model.*;
import com.hotelhub.service.BookingService;

public class CreateBookingCommand implements Command {
    private final BookingService service;
    private final Guest guest; private final Room room; private final DateRange dateRange; private final BookingExtras extras;
    private String createdBookingId;

    public CreateBookingCommand(BookingService service, Guest guest, Room room, DateRange dateRange, BookingExtras extras) {
        this.service = service; this.guest = guest; this.room = room; this.dateRange = dateRange; this.extras = extras;
    }

    @Override public void execute() {
        Booking b = service.createBooking(guest, room, dateRange, extras);
        createdBookingId = b.getId();
    }
    @Override public void undo() { service.deleteCreated(createdBookingId); }
    @Override public String describe() { return "Create Booking for " + guest.getName(); }
}