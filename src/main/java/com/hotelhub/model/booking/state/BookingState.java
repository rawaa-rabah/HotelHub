package com.hotelhub.model.booking.state;

import com.hotelhub.model.Booking;

import java.time.LocalDate;

/**
 * State pattern: the State. Every action returns the NEXT state or throws
 * InvalidStateTransitionException. The three undo* actions are the reverse transitions used by
 * the Command pattern (undo), so undo obeys exactly the same rules as the normal flow.
 */
public interface BookingState {

    BookingState pay(Booking booking);

    BookingState checkIn(Booking booking, LocalDate today);

    BookingState checkOut(Booking booking);

    BookingState cancel(Booking booking);

    BookingState markNoShow(Booking booking, LocalDate today);

    BookingState undoCheckIn(Booking booking);

    BookingState undoCheckOut(Booking booking);

    BookingState undoCancel(Booking booking);

    BookingStatus getStatus();
}
