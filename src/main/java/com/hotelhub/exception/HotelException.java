package com.hotelhub.exception;

/** Base class of every business error in HotelHub (unchecked, so callers are not forced to catch). */
public class HotelException extends RuntimeException {

    public HotelException(String message) {
        super(message);
    }

    public HotelException(String message, Throwable cause) {
        super(message, cause);
    }
}
