package com.hotelhub.model;

import com.hotelhub.model.value.Email;

import java.util.Objects;
import java.util.Optional;

/** A hotel guest. Immutable; the phone number is optional (SMS is sent only if it exists). */
public final class Guest {

    private final String id;
    private final String name;
    private final Email email;
    private final String phoneNumber;
    private final MembershipLevel membershipLevel;

    public Guest(String id, String name, Email email, String phoneNumber, MembershipLevel membershipLevel) {
        this.id = Objects.requireNonNull(id, "id");
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name is required");
        }
        this.name = name.trim();
        this.email = Objects.requireNonNull(email, "email");
        this.phoneNumber = (phoneNumber == null || phoneNumber.trim().isEmpty()) ? null : phoneNumber.trim();
        this.membershipLevel = Objects.requireNonNull(membershipLevel, "membershipLevel");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public Optional<String> getPhoneNumber() {
        return Optional.ofNullable(phoneNumber);
    }

    public boolean hasPhoneNumber() {
        return phoneNumber != null;
    }

    public MembershipLevel getMembershipLevel() {
        return membershipLevel;
    }

    @Override
    public String toString() {
        return name + " (" + membershipLevel + ")";
    }
}
