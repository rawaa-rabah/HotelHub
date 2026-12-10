package com.hotelhub.pricing.decorator;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

/** Late checkout: charged once per booking. */
public class LateCheckoutDecorator extends PriceDecorator {

    private static final Money PRICE = Money.of("25");

    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(Booking booking) {
        return PRICE;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Late checkout";
    }
}
