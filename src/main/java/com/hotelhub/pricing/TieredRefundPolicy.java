package com.hotelhub.pricing;

import com.hotelhub.model.value.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Refund depends on how many days are left until check-in:
 * 7 or more days = 100%, 2 to 6 days = 50%, fewer than 2 days = nothing.
 */
public class TieredRefundPolicy implements RefundPolicy {

    private static final long FULL_REFUND_DAYS = 7;
    private static final long HALF_REFUND_DAYS = 2;
    private static final BigDecimal HALF = new BigDecimal("0.50");

    @Override
    public Money refundAmount(Money total, LocalDate checkIn, LocalDate today) {
        long daysBeforeCheckIn = ChronoUnit.DAYS.between(today, checkIn);

        if (daysBeforeCheckIn >= FULL_REFUND_DAYS) {
            return total;
        }
        if (daysBeforeCheckIn >= HALF_REFUND_DAYS) {
            return total.times(HALF);
        }
        return Money.zero();
    }
}
