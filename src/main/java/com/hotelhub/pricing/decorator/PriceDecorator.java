package com.hotelhub.pricing.decorator;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

import java.util.Objects;

/**
 * Base class for every extra (extra bed, airport pickup, late checkout).
 * It wraps another calculator and adds its own charge on top.
 */
public abstract class PriceDecorator implements PriceCalculator {

    protected final PriceCalculator wrapped;

    protected PriceDecorator(PriceCalculator wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped calculator is required");
    }

    @Override
    public Money calculate(Booking booking) {
        return wrapped.calculate(booking).plus(extraCharge(booking));
    }

    /** The amount this extra adds for the given booking. */
    protected abstract Money extraCharge(Booking booking);
}
