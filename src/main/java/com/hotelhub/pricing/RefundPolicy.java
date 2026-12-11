package com.hotelhub.pricing;

import com.hotelhub.model.value.Money;

import java.time.LocalDate;

/**
 * Strategy: how much of the paid total goes back to the guest on cancellation.
 */
public interface RefundPolicy {

    Money refundAmount(Money total, LocalDate checkIn, LocalDate today);
}
