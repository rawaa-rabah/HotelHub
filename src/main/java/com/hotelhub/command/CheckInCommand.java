package com.hotelhub.command;

import com.hotelhub.service.BookingService;

public class CheckInCommand implements Command {
    private final BookingService service;
    private final String bookingId;
    public CheckInCommand(BookingService service, String bookingId) { this.service = service; this.bookingId = bookingId; }

    @Override public void execute() { service.checkIn(bookingId); }
    @Override public void undo() { service.revertCheckIn(bookingId); }
    @Override public String describe() { return "Check In (" + bookingId + ")"; }
}