package com.hotelhub.model.booking.state;

/** Final state: the guest did not arrive. Every action is rejected (inherited default). */
public class NoShowState extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.NO_SHOW;
    }
}
