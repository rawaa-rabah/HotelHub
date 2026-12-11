package com.hotelhub.service;

import com.hotelhub.exception.HotelException;
import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.value.Email;
import com.hotelhub.repository.GuestRepository;

import java.util.Objects;

/**
 * Registers guests and finds them again.
 */
public class GuestService {

    private final GuestRepository guestRepository;
    private int nextNumber = 1;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = Objects.requireNonNull(guestRepository, "guest repository is required");
    }

    /** The phone number is optional: null or blank means the guest has none. */
    public Guest register(String name, Email email, String phone, MembershipLevel level) {
        String id = "G" + nextNumber;
        nextNumber++;

        String phoneNumber = null;
        if (phone != null && !phone.isBlank()) {
            phoneNumber = phone.trim();
        }

        Guest guest = new Guest(id, name, phoneNumber, email, level);
        guestRepository.save(guest);
        return guest;
    }

    public Guest findById(String id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new HotelException("Guest not found: " + id));
    }
}
