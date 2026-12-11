package com.hotelhub.model.booking.state;

import com.hotelhub.model.Booking;

/** The guest is in the room. Allowed: check out -> CHECKED_OUT. Undo of the check-in -> CONFIRMED. */
public class CheckedInState extends AbstractBookingState {

    @Override
    public BookingState checkOut(Booking booking) {
        return BookingStateFactory.of(BookingStatus.CHECKED_OUT);
    }

    @Override
    public BookingState undoCheckIn(Booking booking) {
        return BookingStateFactory.of(BookingStatus.CONFIRMED);
    }

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_IN;
    }
}
