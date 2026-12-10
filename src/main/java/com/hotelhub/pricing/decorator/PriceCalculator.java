package com.hotelhub.pricing.decorator;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

/**
 * Component of the Decorator pattern.
 * Anything that can work out a price for a booking implements this.
 */
public interface PriceCalculator {

    Money calculate(Booking booking);

    String getDescription();
}
