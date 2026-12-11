package com.hotelhub.service;

import com.hotelhub.model.Booking;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.RoomRepository;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Answers one question: is this room free for these dates?
 * A room is never double-booked for overlapping dates.
 */
public class AvailabilityService {

    /** Bookings in these states still hold the room. Cancelled, no-show and checked-out do not. */
    private static final Set<BookingStatus> HOLDING_STATUSES = EnumSet.of(
            BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN);

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public AvailabilityService(BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "booking repository is required");
        this.roomRepository = Objects.requireNonNull(roomRepository, "room repository is required");
    }

    /** True when the room belongs to the hotel and no other booking holds it for these dates. */
    public boolean isAvailable(Room room, DateRange dateRange) {
        boolean knownRoom = roomRepository.findByNumber(room.getRoomNumber()).isPresent();
        return knownRoom && !hasConflictingBooking(room, dateRange);
    }

    public boolean hasConflictingBooking(Room room, DateRange dateRange) {
        for (Booking booking : bookingRepository.findByRoom(room.getRoomNumber())) {
            boolean holdsRoom = HOLDING_STATUSES.contains(booking.getStatus());
            if (holdsRoom && booking.getDateRange().overlaps(dateRange)) {
                return true;
            }
        }
        return false;
    }
}
