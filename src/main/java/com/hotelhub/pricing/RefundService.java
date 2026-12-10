package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Works out the refund for a cancelled booking.
 * The clock is injected so the rule can be shown on any date.
 */
public class RefundService {

    private final RefundPolicyResolver resolver;
    private final Clock clock;

    public RefundService(RefundPolicyResolver resolver, Clock clock) {
        this.resolver = Objects.requireNonNull(resolver, "refund policy resolver is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    public Money calculateRefund(Booking booking) {
        LocalDate today = LocalDate.now(clock);
        LocalDate checkIn = booking.getDateRange().getCheckIn();
        RefundPolicy policy = resolver.forGuest(booking.getGuest());
        return policy.refundAmount(booking.getTotalPrice(), checkIn, today).rounded();
    }
}
