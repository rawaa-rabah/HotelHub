package com.hotelhub.command;

import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.model.Money;
import com.hotelhub.service.BookingService;

public class CancelBookingCommand implements Command {
    private final BookingService service;
    private final String bookingId;
    private Money refundPaid = null;

    public CancelBookingCommand(BookingService service, String bookingId) { this.service = service; this.bookingId = bookingId; }
    @Override public void execute() {
        refundPaid = service.cancelBooking(bookingId);
    }
    @Override public void undo() {
        if (refundPaid != null && refundPaid.getAmount().doubleValue() > 0)
            throw new UndoNotAllowedException("Refund already paid for booking " + bookingId);
        service.revertCancellation(bookingId);
    }
    @Override public String describe() { return "Cancel Booking (" + bookingId + ")"; }
}