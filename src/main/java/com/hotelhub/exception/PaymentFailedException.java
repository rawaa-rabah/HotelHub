package com.hotelhub.exception;

/** Any problem while taking or returning a payment. */
public class PaymentFailedException extends HotelException {

    public PaymentFailedException(String message) {
        super(message);
    }
}
