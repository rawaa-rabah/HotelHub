package com.hotelhub.model.room;

import com.hotelhub.model.value.Money;

/** Double room: 80 per night + breakfast for two, 10 per night. */
public class DoubleRoom extends Room {

    private static final Money NIGHTLY = Money.of("80").plus(Money.of("10"));

    DoubleRoom(String roomNumber, RoomStatus status) {
        super(roomNumber, status);
    }

    @Override
    protected Money nightlyCharge() {
        return NIGHTLY;
    }
}
