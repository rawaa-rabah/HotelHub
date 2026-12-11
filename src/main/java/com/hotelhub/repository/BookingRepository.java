package com.hotelhub.repository;

import com.hotelhub.model.Booking;

import java.util.List;
import java.util.Optional;

/** Storage of bookings. Implementations return unmodifiable collections. */
public interface BookingRepository {

    void save(Booking booking);

    Optional<Booking> findById(String id);

    List<Booking> findAll();

    List<Booking> findByRoom(String roomNumber);

    void remove(String id);
}
