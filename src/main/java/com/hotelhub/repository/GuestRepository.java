package com.hotelhub.repository;

import com.hotelhub.model.Guest;

import java.util.List;
import java.util.Optional;

public interface GuestRepository {

    void save(Guest guest);

    Optional<Guest> findById(String id);

    List<Guest> findAll();
}
