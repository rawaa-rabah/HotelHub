package com.hotelhub.model.booking.state;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Gives the (stateless, shared) state object for a status. Used by the states to name their next
 * state and by Booking to restore a state after a failed operation.
 */
public final class BookingStateFactory {

    private static final Map<BookingStatus, BookingState> STATES;

    static {
        Map<BookingStatus, BookingState> map = new EnumMap<>(BookingStatus.class);
        map.put(BookingStatus.PENDING, new PendingState());
        map.put(BookingStatus.CONFIRMED, new ConfirmedState());
        map.put(BookingStatus.CHECKED_IN, new CheckedInState());
        map.put(BookingStatus.CHECKED_OUT, new CheckedOutState());
        map.put(BookingStatus.CANCELLED, new CancelledState());
        map.put(BookingStatus.NO_SHOW, new NoShowState());
        STATES = Collections.unmodifiableMap(map);
    }

    private BookingStateFactory() {
    }

    public static BookingState of(BookingStatus status) {
        return STATES.get(status);
    }
}
