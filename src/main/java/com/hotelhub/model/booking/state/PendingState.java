package com.hotelhub.model.booking.state;

import com.hotelhub.model.Booking;

/** Created, not paid yet. Allowed: pay -> CONFIRMED, cancel -> CANCELLED (nothing to refund). */
public class PendingState extends AbstractBookingState {

    @Override
    public BookingState pay(Booking booking) {
        return BookingStateFactory.of(BookingStatus.CONFIRMED);
    }

    @Override
    public BookingState cancel(Booking booking) {
        return BookingStateFactory.of(BookingStatus.CANCELLED);
    }

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.PENDING;
    }
}
