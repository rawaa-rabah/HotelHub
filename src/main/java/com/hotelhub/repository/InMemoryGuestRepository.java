package com.hotelhub.repository;

import com.hotelhub.model.Guest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps guests in a map in memory, with the guest id as the key.
 */
public class InMemoryGuestRepository implements GuestRepository {

    private final Map<String, Guest> guests = new LinkedHashMap<>();

    @Override
    public void save(Guest guest) {
        guests.put(guest.getId(), guest);
    }

    @Override
    public Optional<Guest> findById(String id) {
        return Optional.ofNullable(guests.get(id));
    }

    @Override
    public List<Guest> findAll() {
        return List.copyOf(guests.values());
    }
}
