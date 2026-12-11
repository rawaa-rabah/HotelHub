package com.hotelhub.payment;

import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.exception.PaymentFailedException;
import com.hotelhub.model.value.Money;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;

import java.util.Objects;

/**
 * Adapter for the GlobalPay SDK.
 * The SDK throws its own checked exception; this class catches it and
 * throws one of the hotel's payment exceptions instead.
 */
public class GlobalPayAdapter implements PaymentGateway {

    private static final String NAME = "GlobalPay";
    private static final String CURRENCY = "USD";

    private final GlobalPayGateway gateway;
    private final String apiToken;

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken) {
        this.gateway = Objects.requireNonNull(gateway, "GlobalPay gateway is required");
        this.apiToken = Objects.requireNonNull(apiToken, "api token is required");
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public PaymentReceipt charge(Money amount, String reference) {
        try {
            String transactionId = gateway.charge(
                    apiToken, amount.rounded().getAmount(), CURRENCY, reference);
            return new PaymentReceipt(transactionId, NAME);
        } catch (GlobalPayException e) {
            throw new PaymentDeclinedException(
                    NAME + " declined the payment for " + reference + ": " + e.getMessage());
        }
    }

    @Override
    public void refund(String transactionId, Money amount) {
        try {
            gateway.refund(apiToken, transactionId, amount.rounded().getAmount());
        } catch (GlobalPayException e) {
            throw new PaymentFailedException(
                    NAME + " could not refund " + transactionId + ": " + e.getMessage());
        }
    }
}
