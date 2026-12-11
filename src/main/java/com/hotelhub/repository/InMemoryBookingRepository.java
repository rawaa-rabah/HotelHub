package com.hotelhub.repository;

import com.hotelhub.model.Booking;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps bookings in a map in memory. Nothing is written to a file or database.
 */
public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    @Override
    public void save(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }

    @Override
    public List<Booking> findByRoom(String roomNumber) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.getRoom().getRoomNumber().equals(roomNumber)) {
                result.add(booking);
            }
        }
        return List.copyOf(result);
    }

    @Override
    public void remove(String id) {
        bookings.remove(id);
    }
}
