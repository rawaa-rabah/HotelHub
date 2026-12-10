package com.hotelhub.payment;

import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.exception.PaymentFailedException;
import com.hotelhub.model.value.Money;
import com.thirdparty.PayFastClient;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Adapter for the PayFast SDK.
 * The SDK works in cents and answers with an error code; this class turns
 * Money into cents and a bad code into an exception.
 */
public class PayFastAdapter implements PaymentGateway {

    private static final String NAME = "PayFast";
    private static final String CURRENCY = "USD";
    private static final int SUCCESS = 0;

    private static final Map<Integer, String> ERROR_REASONS = Map.of(
            402, "invalid amount",
            451, "amount is over the provider limit");

    private final PayFastClient client;
    private final String merchantKey;

    public PayFastAdapter(PayFastClient client, String merchantKey) {
        this.client = Objects.requireNonNull(client, "PayFast client is required");
        this.merchantKey = Objects.requireNonNull(merchantKey, "merchant key is required");
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public PaymentReceipt charge(Money amount, String reference) {
        int code = client.makeTxn(merchantKey, toCents(amount), CURRENCY);
        if (code != SUCCESS) {
            throw new PaymentDeclinedException(
                    NAME + " declined the payment for " + reference + ": " + reasonFor(code));
        }
        // the SDK gives no transaction id, so we make our own
        String transactionId = "PF-" + UUID.randomUUID();
        return new PaymentReceipt(transactionId, NAME);
    }

    @Override
    public void refund(String transactionId, Money amount) {
        int code = client.reverseTxn(merchantKey, toCents(amount));
        if (code != SUCCESS) {
            throw new PaymentFailedException(
                    NAME + " could not refund " + transactionId + ": " + reasonFor(code));
        }
    }

    private long toCents(Money amount) {
        return amount.rounded().getAmount().movePointRight(2).longValueExact();
    }

    private String reasonFor(int code) {
        return ERROR_REASONS.getOrDefault(code, "unknown error");
    }
}
