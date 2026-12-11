package com.hotelhub.model.room;

import com.hotelhub.model.value.Money;

/** Single room: 50 per night. */
public class SingleRoom extends Room {

    private static final Money NIGHTLY = Money.of("50");

    SingleRoom(String roomNumber, RoomStatus status) {
        super(roomNumber, status);
    }

    @Override
    protected Money nightlyCharge() {
        return NIGHTLY;
    }
}
