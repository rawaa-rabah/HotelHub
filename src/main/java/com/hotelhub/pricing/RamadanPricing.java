package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

import java.math.BigDecimal;

/**
 * Ramadan Offer: one flat discount that replaces all the standard adjustments.
 */
public class RamadanPricing implements PricingPolicy {

    private static final BigDecimal OFFER_RATE = new BigDecimal("0.85");

    @Override
    public Money applyAdjustments(Money subtotal, Booking booking) {
        return subtotal.times(OFFER_RATE);
    }

    @Override
    public String getName() {
        return "Ramadan Offer";
    }
}
