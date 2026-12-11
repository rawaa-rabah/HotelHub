package com.hotelhub.model.booking.state;

import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.model.Booking;

import java.time.LocalDate;

/**
 * Paid. Allowed: check in (only ON the check-in date), cancel (refund rules apply),
 * mark no-show (on or after the check-in date).
 */
public class ConfirmedState extends AbstractBookingState {

    @Override
    public BookingState checkIn(Booking booking, LocalDate today) {
        LocalDate checkInDate = booking.getDateRange().getCheckIn();
        if (!today.equals(checkInDate)) {
            throw new InvalidStateTransitionException(
                    "Check-in is only possible on the check-in date (" + checkInDate + "), today is " + today);
        }
        return BookingStateFactory.of(BookingStatus.CHECKED_IN);
    }

    @Override
    public BookingState cancel(Booking booking) {
        return BookingStateFactory.of(BookingStatus.CANCELLED);
    }

    @Override
    public BookingState markNoShow(Booking booking, LocalDate today) {
        LocalDate checkInDate = booking.getDateRange().getCheckIn();
        if (today.isBefore(checkInDate)) {
            throw new InvalidStateTransitionException(
                    "A booking can be marked as no-show only on or after its check-in date ("
                            + checkInDate + "), today is " + today);
        }
        return BookingStateFactory.of(BookingStatus.NO_SHOW);
    }

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CONFIRMED;
    }
}
