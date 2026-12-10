package com.hotelhub.exception;

/** The provider refused the payment, for example because it is over the limit. */
public class PaymentDeclinedException extends PaymentFailedException {

    public PaymentDeclinedException(String message) {
        super(message);
    }
}
