package com.hotelhub.model;

/**
 * Optional extras chosen by the guest. Immutable value object.
 * The prices of the extras are NOT here: the pricing.decorator package owns them.
 */
public final class BookingExtras {

    private static final BookingExtras NONE = new BookingExtras(false, false, false, "");

    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;

    public BookingExtras(boolean extraBed, boolean airportPickup, boolean lateCheckout, String specialRequests) {
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests == null ? "" : specialRequests.trim();
    }

    public static BookingExtras none() {
        return NONE;
    }

    public boolean hasExtraBed() {
        return extraBed;
    }

    public boolean hasAirportPickup() {
        return airportPickup;
    }

    public boolean hasLateCheckout() {
        return lateCheckout;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }
}
