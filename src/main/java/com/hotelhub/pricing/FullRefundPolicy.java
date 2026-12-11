package com.hotelhub.pricing;

import com.hotelhub.model.value.Money;

import java.time.LocalDate;

/** Always gives back the full amount. Used for GOLD members. */
public class FullRefundPolicy implements RefundPolicy {

    @Override
    public Money refundAmount(Money total, LocalDate checkIn, LocalDate today) {
        return total;
    }
}
