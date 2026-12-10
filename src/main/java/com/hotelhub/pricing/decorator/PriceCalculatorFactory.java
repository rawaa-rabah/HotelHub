package com.hotelhub.pricing.decorator;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingExtras;

/**
 * Builds the calculator chain for one booking.
 * Starts from the room charge and wraps it only with the extras the guest chose.
 */
public class PriceCalculatorFactory {

    public PriceCalculator forBooking(Booking booking) {
        BookingExtras extras = booking.getExtras();
        PriceCalculator calculator = new RoomChargeCalculator();

        if (extras.hasExtraBed()) {
            calculator = new ExtraBedDecorator(calculator);
        }
        if (extras.hasAirportPickup()) {
            calculator = new AirportPickupDecorator(calculator);
        }
        if (extras.hasLateCheckout()) {
            calculator = new LateCheckoutDecorator(calculator);
        }
        return calculator;
    }
}
