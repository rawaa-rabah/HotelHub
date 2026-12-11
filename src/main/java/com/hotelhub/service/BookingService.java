package com.hotelhub.service;

import com.hotelhub.exception.BookingNotFoundException;
import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingBuilder;
import com.hotelhub.model.BookingExtras;
import com.hotelhub.model.Guest;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEvent;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.notification.BookingEventType;
import com.hotelhub.payment.PaymentReceipt;
import com.hotelhub.payment.PaymentService;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundService;
import com.hotelhub.repository.BookingRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * The brain of the booking use cases (Facade + the Receiver of the Command pattern).
 * It only coordinates: pricing, payment, refunds, availability, storage and events are done by
 * the collaborators it receives through the constructor. It never knows the concrete payment
 * provider, pricing policy, notification listener or housekeeping: housekeeping reacts to the
 * events (CHECKED_OUT and UNDONE) published here.
 */
public class BookingService {

    private final BookingRepository bookings;
    private final AvailabilityService availability;
    private final PricingService pricing;
    private final PaymentService payments;
    private final RefundService refunds;
    private final BookingEventPublisher events;
    private final Clock clock;

    public BookingService(BookingRepository bookings,
                          AvailabilityService availability,
                          PricingService pricing,
                          PaymentService payments,
                          RefundService refunds,
                          BookingEventPublisher events,
                          Clock clock) {
        this.bookings = bookings;
        this.availability = availability;
        this.pricing = pricing;
        this.payments = payments;
        this.refunds = refunds;
        this.events = events;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ queries

    public Booking getBooking(String id) {
        return bookings.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + id));
    }

    public List<Booking> listBookings() {
        return bookings.findAll();
    }

    // ------------------------------------------------------------------ normal flow

    /** Validates, builds (Builder), prices with the ACTIVE policy once, saves, publishes CREATED. */
    public Booking createBooking(Guest guest, Room room, DateRange dateRange, BookingExtras extras) {
        room.assertBookable();
        if (!availability.isAvailable(room, dateRange)) {
            throw new RoomNotAvailableException(
                    "Room " + room.getRoomNumber() + " is not available for " + dateRange);
        }
        Booking booking = new BookingBuilder()
                .guest(guest)
                .room(room)
                .dateRange(dateRange)
                .extras(extras)
                .build();
        booking.assignPrice(pricing.calculateTotal(booking));
        bookings.save(booking);
        publish(BookingEventType.CREATED, booking);
        return booking;
    }

    /**
     * Pays the booking (PENDING -> CONFIRMED). The state change is made first, so an invalid
     * action (for example paying twice) is rejected BEFORE any money is charged. If the provider
     * declines the payment, the booking goes back to its previous status (PENDING).
     */
    public void confirmBooking(String id) {
        Booking booking = getBooking(id);
        BookingStatus before = booking.getStatus();
        booking.pay();
        try {
            PaymentReceipt receipt = payments.pay(booking);
            booking.recordPayment(receipt.getTransactionId(), receipt.getProviderName());
        } catch (RuntimeException e) {
            booking.restoreState(before);
            throw e;
        }
        bookings.save(booking);
        publish(BookingEventType.CONFIRMED, booking);
    }

    public void checkIn(String id) {
        Booking booking = getBooking(id);
        booking.getRoom().assertCheckInAllowed();
        booking.checkIn(today());
        booking.getRoom().markOccupied();
        bookings.save(booking);
        publish(BookingEventType.CHECKED_IN, booking);
    }

    /** CHECKED_IN -> CHECKED_OUT; the room becomes DIRTY (housekeeping reacts to the event). */
    public void checkOut(String id) {
        Booking booking = getBooking(id);
        booking.checkOut();
        booking.getRoom().markDirty();
        bookings.save(booking);
        publish(BookingEventType.CHECKED_OUT, booking);
    }

    /**
     * Cancels the booking and returns the refund (zero if the booking was never paid).
     * The refund is paid back through the same provider that took the payment.
     */
    public Money cancelBooking(String id) {
        Booking booking = getBooking(id);
        BookingStatus before = booking.getStatus();
        Money refund = booking.isPaid() ? refunds.calculateRefund(booking) : Money.zero();
        booking.cancel();
        try {
            if (refund.isGreaterThan(Money.zero())) {
                payments.refund(booking, refund);
            }
            booking.recordRefund(refund);
        } catch (RuntimeException e) {
            booking.restoreState(before);
            throw e;
        }
        bookings.save(booking);
        publish(BookingEventType.CANCELLED, booking);
        return refund;
    }

    public void markNoShow(String id) {
        Booking booking = getBooking(id);
        booking.markNoShow(today());
        bookings.save(booking);
        publish(BookingEventType.NO_SHOW, booking);
    }

    // ------------------------------------------------------------------ used by the Commands for undo

    /** Undo of CreateBookingCommand: the booking disappears. */
    public void deleteCreated(String id) {
        Booking booking = getBooking(id);
        bookings.remove(id);
        publishUndone(BookingEventType.CREATED, booking);
    }

    /** Undo of CheckInCommand: back to CONFIRMED, room AVAILABLE. */
    public void revertCheckIn(String id) {
        Booking booking = getBooking(id);
        booking.undoCheckIn();
        booking.getRoom().markAvailable();
        bookings.save(booking);
        publishUndone(BookingEventType.CHECKED_IN, booking);
    }

    /** Undo of CheckOutCommand: back to CHECKED_IN, room OCCUPIED (the UNDONE event removes the cleaning task). */
    public void revertCheckOut(String id) {
        Booking booking = getBooking(id);
        booking.undoCheckOut();
        booking.getRoom().markOccupied();
        bookings.save(booking);
        publishUndone(BookingEventType.CHECKED_OUT, booking);
    }

    /** Undo of CancelBookingCommand. Refused if a refund was already paid. */
    public void revertCancellation(String id) {
        Booking booking = getBooking(id);
        if (booking.getRefundedAmount().isGreaterThan(Money.zero())) {
            throw new UndoNotAllowedException("A cancellation cannot be undone because a refund of "
                    + booking.getRefundedAmount() + " was already paid to the guest");
        }
        booking.undoCancel();
        bookings.save(booking);
        publishUndone(BookingEventType.CANCELLED, booking);
    }

    // ------------------------------------------------------------------ helpers

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private void publish(BookingEventType type, Booking booking) {
        events.publish(BookingEvent.of(type, booking, LocalDateTime.now(clock)));
    }

    private void publishUndone(BookingEventType undoneType, Booking booking) {
        events.publish(BookingEvent.undone(undoneType, booking, LocalDateTime.now(clock)));
    }
}
