package com.hotelhub.notification;

public class SmsObserver implements BookingObserver {
    private final SmsSender sender;
    public SmsObserver(SmsSender sender) { this.sender = sender; }

    @Override
    public void onBookingEvent(BookingEvent event) {
        if (event.getBooking().getGuest().hasPhoneNumber()) {
            sender.send(event.getBooking().getGuest().getPhoneNumber().get(), "Status: " + event.getType());
        }
    }
}