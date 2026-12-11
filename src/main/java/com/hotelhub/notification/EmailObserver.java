package com.hotelhub.notification;

public class EmailObserver implements BookingObserver {
    private final EmailSender sender;
    public EmailObserver(EmailSender sender) { this.sender = sender; }

    @Override
    public void onBookingEvent(BookingEvent event) {
        sender.send(event.getBooking().getGuest().getEmail(), "Booking Update", "Status: " + event.getType());
    }
}