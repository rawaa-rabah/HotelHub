package com.hotelhub.pricing.decorator;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

/** Airport pickup: charged once per booking. */
public class AirportPickupDecorator extends PriceDecorator {

    private static final Money PRICE = Money.of("20");

    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(Booking booking) {
        return PRICE;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Airport pickup";
    }
}
