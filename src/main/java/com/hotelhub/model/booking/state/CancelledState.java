package com.hotelhub.model.booking.state;

import com.hotelhub.model.Booking;

/**
 * Cancelled. The only thing allowed is undoing the cancellation: back to CONFIRMED if the booking
 * was paid, otherwise back to PENDING. (Whether the undo is allowed at all when a refund was paid
 * is a business rule checked by BookingService.)
 */
public class CancelledState extends AbstractBookingState {

    @Override
    public BookingState undoCancel(Booking booking) {
        return BookingStateFactory.of(booking.isPaid() ? BookingStatus.CONFIRMED : BookingStatus.PENDING);
    }

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CANCELLED;
    }
}
