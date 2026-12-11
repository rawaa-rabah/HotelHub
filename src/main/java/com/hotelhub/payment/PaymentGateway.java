package com.hotelhub.payment;

import com.hotelhub.model.value.Money;

/**
 * Target of the Adapter pattern: the one payment interface the hotel system uses.
 * Each third-party SDK gets an adapter that implements it.
 */
public interface PaymentGateway {

    String getName();

    PaymentReceipt charge(Money amount, String reference);

    void refund(String transactionId, Money amount);
}
