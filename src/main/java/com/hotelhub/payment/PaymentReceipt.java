package com.hotelhub.payment;

import java.util.Objects;

/**
 * Proof of a successful payment: which provider took it and under which transaction id.
 * Immutable value object.
 */
public final class PaymentReceipt {

    private final String transactionId;
    private final String providerName;

    public PaymentReceipt(String transactionId, String providerName) {
        this.transactionId = Objects.requireNonNull(transactionId, "transaction id is required");
        this.providerName = Objects.requireNonNull(providerName, "provider name is required");
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getProviderName() {
        return providerName;
    }
}
