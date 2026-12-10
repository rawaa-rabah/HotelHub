package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;
import com.hotelhub.pricing.decorator.PriceCalculatorFactory;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Calculates the final price of a booking:
 * subtotal, then policy adjustments, then VAT, then one rounding at the end.
 */
public class PricingService {

    private static final BigDecimal VAT = new BigDecimal("1.16");

    private final PriceCalculatorFactory calculatorFactory;
    private PricingPolicy policy;

    public PricingService(PricingPolicy policy, PriceCalculatorFactory calculatorFactory) {
        this.policy = Objects.requireNonNull(policy, "pricing policy is required");
        this.calculatorFactory = Objects.requireNonNull(calculatorFactory, "calculator factory is required");
    }

    public void setPolicy(PricingPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "pricing policy is required");
    }

    public PricingPolicy getPolicy() {
        return policy;
    }

    public Money calculateTotal(Booking booking) {
        Money subtotal = calculatorFactory.forBooking(booking).calculate(booking);
        Money adjusted = policy.applyAdjustments(subtotal, booking);
        return adjusted.times(VAT).rounded();
    }
}
