package com.hotelhub.model.booking.state;

import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.model.Booking;

import java.time.LocalDate;

/**
 * Default behaviour of every action = reject. A concrete state overrides ONLY the actions it allows,
 * so there is no switch / if on the status anywhere in the code.
 */
public abstract class AbstractBookingState implements BookingState {

    @Override
    public BookingState pay(Booking booking) {
        return reject("pay");
    }

    @Override
    public BookingState checkIn(Booking booking, LocalDate today) {
        return reject("check in");
    }

    @Override
    public BookingState checkOut(Booking booking) {
        return reject("check out");
    }

    @Override
    public BookingState cancel(Booking booking) {
        return reject("cancel");
    }

    @Override
    public BookingState markNoShow(Booking booking, LocalDate today) {
        return reject("mark as no-show");
    }

    @Override
    public BookingState undoCheckIn(Booking booking) {
        return reject("undo the check-in of");
    }

    @Override
    public BookingState undoCheckOut(Booking booking) {
        return reject("undo the check-out of");
    }

    @Override
    public BookingState undoCancel(Booking booking) {
        return reject("undo the cancellation of");
    }

    protected BookingState reject(String action) {
        throw new InvalidStateTransitionException(
                "Cannot " + action + " a booking that is " + getStatus());
    }
}
