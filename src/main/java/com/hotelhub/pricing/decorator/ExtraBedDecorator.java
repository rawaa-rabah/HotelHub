package com.hotelhub.pricing.decorator;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

import java.math.BigDecimal;

/** Extra bed: charged for every night of the stay. */
public class ExtraBedDecorator extends PriceDecorator {

    private static final Money PRICE_PER_NIGHT = Money.of("15");

    public ExtraBedDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(Booking booking) {
        return PRICE_PER_NIGHT.times(BigDecimal.valueOf(booking.getNights()));
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Extra bed";
    }
}
