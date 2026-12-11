package com.hotelhub.model.room;

import com.hotelhub.model.value.Money;

/** Suite: 150 per night + butler service 30 per night + welcome basket 25 once per booking. */
public class Suite extends Room {

    private static final Money NIGHTLY = Money.of("150").plus(Money.of("30"));
    private static final Money WELCOME_BASKET = Money.of("25");

    Suite(String roomNumber, RoomStatus status) {
        super(roomNumber, status);
    }

    @Override
    protected Money nightlyCharge() {
        return NIGHTLY;
    }

    @Override
    protected Money oneTimeCharge() {
        return WELCOME_BASKET;
    }
}
