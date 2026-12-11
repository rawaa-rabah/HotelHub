package com.hotelhub.payment;

import com.hotelhub.exception.PaymentFailedException;

import java.util.HashMap;
import java.util.Map;

/**
 * Knows every payment provider by name and which one is active right now.
 */
public class PaymentGatewayRegistry {

    private final Map<String, PaymentGateway> gateways = new HashMap<>();
    private String activeName;

    public void register(PaymentGateway gateway) {
        gateways.put(gateway.getName(), gateway);
    }

    public void setActive(String name) {
        get(name);
        this.activeName = name;
    }

    public PaymentGateway getActive() {
        if (activeName == null) {
            throw new PaymentFailedException("No payment provider is active");
        }
        return get(activeName);
    }

    public PaymentGateway get(String name) {
        PaymentGateway gateway = gateways.get(name);
        if (gateway == null) {
            throw new PaymentFailedException("Unknown payment provider: " + name);
        }
        return gateway;
    }
}
