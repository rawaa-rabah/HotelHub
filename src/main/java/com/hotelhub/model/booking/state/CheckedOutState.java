package com.hotelhub.model.booking.state;

import com.hotelhub.model.Booking;

/** Final state of a normal stay. The only thing allowed is undoing the check-out (-> CHECKED_IN). */
public class CheckedOutState extends AbstractBookingState {

    @Override
    public BookingState undoCheckOut(Booking booking) {
        return BookingStateFactory.of(BookingStatus.CHECKED_IN);
    }

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_OUT;
    }
}
