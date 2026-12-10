package com.hotelhub.pricing.decorator;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

/**
 * Concrete component: the base price, before any extras.
 * The room knows its own charges, so we only ask it.
 */
public class RoomChargeCalculator implements PriceCalculator {

    @Override
    public Money calculate(Booking booking) {
        return booking.getRoom().calculateRoomCharge(booking.getNights());
    }

    @Override
    public String getDescription() {
        return "Room charge";
    }
}
