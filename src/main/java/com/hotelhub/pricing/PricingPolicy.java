package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

/**
 * Strategy: how the subtotal is adjusted before VAT.
 * The manager can switch the active policy at runtime.
 */
public interface PricingPolicy {

    Money applyAdjustments(Money subtotal, Booking booking);

    String getName();
}
