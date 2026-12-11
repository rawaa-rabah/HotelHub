package com.hotelhub.model;

import com.hotelhub.model.booking.state.BookingState;
import com.hotelhub.model.booking.state.BookingStateFactory;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Money;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * A reservation. It is the Context of the State pattern: every lifecycle action is delegated to the
 * current state, which returns the next state (or throws). There is no setState() and no status field:
 * the status is always state.getStatus().
 * The constructor is package-private: bookings are created only through {@link BookingBuilder}.
 */
public class Booking {

    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange dateRange;
    private final BookingExtras extras;

    private BookingState state = BookingStateFactory.of(BookingStatus.PENDING);
    private Money totalPrice = Money.zero();
    private boolean priceAssigned;
    private Money refundedAmount = Money.zero();
    private String transactionId;
    private String providerName;

    Booking(String id, Guest guest, Room room, DateRange dateRange, BookingExtras extras) {
        this.id = Objects.requireNonNull(id, "id");
        this.guest = Objects.requireNonNull(guest, "guest");
        this.room = Objects.requireNonNull(room, "room");
        this.dateRange = Objects.requireNonNull(dateRange, "dateRange");
        this.extras = Objects.requireNonNull(extras, "extras");
    }

    // ---- data ----

    public String getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public DateRange getDateRange() {
        return dateRange;
    }

    public long getNights() {
        return dateRange.getNights();
    }

    public BookingExtras getExtras() {
        return extras;
    }

    public BookingStatus getStatus() {
        return state.getStatus();
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public Money getRefundedAmount() {
        return refundedAmount;
    }

    public Optional<String> getTransactionId() {
        return Optional.ofNullable(transactionId);
    }

    /** Name of the provider that took the payment (a refund must go back through the same one). */
    public Optional<String> getProviderName() {
        return Optional.ofNullable(providerName);
    }

    public boolean isPaid() {
        return transactionId != null;
    }

    // ---- lifecycle (delegated to the current state) ----

    public void pay() {
        state = state.pay(this);
    }

    public void checkIn(LocalDate today) {
        state = state.checkIn(this, today);
    }

    public void checkOut() {
        state = state.checkOut(this);
    }

    public void cancel() {
        state = state.cancel(this);
    }

    public void markNoShow(LocalDate today) {
        state = state.markNoShow(this, today);
    }

    public void undoCheckIn() {
        state = state.undoCheckIn(this);
    }

    public void undoCheckOut() {
        state = state.undoCheckOut(this);
    }

    public void undoCancel() {
        state = state.undoCancel(this);
    }

    /** Puts the booking back in a known status. Used only to roll back a failed operation. */
    public void restoreState(BookingStatus status) {
        state = BookingStateFactory.of(status);
    }

    // ---- money / payment bookkeeping ----

    /**
     * Stores the total calculated by PricingService. It can be assigned only once, so changing the
     * pricing policy later never changes an existing booking.
     */
    public void assignPrice(Money total) {
        if (priceAssigned) {
            throw new IllegalStateException("The price of booking " + id + " was already assigned");
        }
        this.totalPrice = Objects.requireNonNull(total, "total");
        this.priceAssigned = true;
    }

    public void recordPayment(String transactionId, String providerName) {
        this.transactionId = Objects.requireNonNull(transactionId, "transactionId");
        this.providerName = Objects.requireNonNull(providerName, "providerName");
    }

    public void recordRefund(Money amount) {
        this.refundedAmount = refundedAmount.plus(amount);
    }

    @Override
    public String toString() {
        return "Booking " + id + " [" + getStatus() + ", room " + room.getRoomNumber()
                + ", " + dateRange + ", total " + totalPrice + "]";
    }
}
