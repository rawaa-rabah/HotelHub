package com.hotelhub.support;

import com.hotelhub.model.Booking;
import com.hotelhub.repository.BookingRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Minimal in-memory repository for tests (the real one belongs to Person 2). */
public class FakeBookingRepository implements BookingRepository {

    private final Map<String, Booking> store = new LinkedHashMap<>();

    @Override
    public void save(Booking booking) {
        store.put(booking.getId(), booking);
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    @Override
    public List<Booking> findByRoom(String roomNumber) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : store.values()) {
            if (b.getRoom().getRoomNumber().equals(roomNumber)) {
                result.add(b);
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public void remove(String id) {
        store.remove(id);
    }
}
