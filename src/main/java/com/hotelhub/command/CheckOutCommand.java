package com.hotelhub.command;

import com.hotelhub.service.BookingService;

public class CheckOutCommand implements Command {
    private final BookingService service;
    private final String bookingId;
    public CheckOutCommand(BookingService service, String bookingId) { this.service = service; this.bookingId = bookingId; }
    @Override public void execute() { service.checkOut(bookingId); }
    @Override public void undo() { service.revertCheckOut(bookingId); }
    @Override public String describe() { return "Check Out (" + bookingId + ")"; }
}