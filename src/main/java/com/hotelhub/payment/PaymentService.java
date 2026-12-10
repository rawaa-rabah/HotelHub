package com.hotelhub.payment;

import com.hotelhub.model.Booking;
import com.hotelhub.model.value.Money;

import java.util.Objects;

/**
 * Takes and returns payments for bookings.
 * It only talks to PaymentGateway, so it does not know which SDK is behind it.
 */
public class PaymentService {

    private final PaymentGatewayRegistry registry;

    public PaymentService(PaymentGatewayRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "payment gateway registry is required");
    }

    /**
     * Charges the booking total through the active provider.
     * If the provider declines, the exception goes up and nothing is stored on the booking.
     */
    public PaymentReceipt pay(Booking booking) {
        PaymentGateway gateway = registry.getActive();
        PaymentReceipt receipt = gateway.charge(booking.getTotalPrice(), booking.getId());
        booking.recordPayment(receipt.getTransactionId(), receipt.getProviderName());
        return receipt;
    }

    /**
     * Returns money through the same provider that took the payment,
     * even if the manager changed the active provider since then.
     */
    public void refund(Booking booking, Money amount) {
        if (amount.getAmount().signum() <= 0) {
            return;
        }
        PaymentGateway gateway = registry.get(booking.getProviderName());
        gateway.refund(booking.getTransactionId(), amount);
        booking.recordRefund(amount);
    }
}
