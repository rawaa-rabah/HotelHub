package com.hotelhub.model.booking;

import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.value.Money;
import com.hotelhub.support.Fixtures;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingStateTest {

    private static final LocalDate CHECK_IN = LocalDate.of(2026, 3, 10);

    private Booking confirmed() {
        Booking b = Fixtures.booking();
        b.pay();
        b.recordPayment("TXN-1", "PayFast");
        return b;
    }

    private Booking checkedIn() {
        Booking b = confirmed();
        b.checkIn(CHECK_IN);
        return b;
    }

    @Test
    void normalLifecycle() {
        Booking b = Fixtures.booking();
        assertEquals(BookingStatus.PENDING, b.getStatus());
        b.pay();
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
        b.checkIn(CHECK_IN);
        assertEquals(BookingStatus.CHECKED_IN, b.getStatus());
        b.checkOut();
        assertEquals(BookingStatus.CHECKED_OUT, b.getStatus());
    }

    @Test
    void l4_cannotCheckInAPendingBooking() {
        InvalidStateTransitionException e = assertThrows(InvalidStateTransitionException.class,
                () -> Fixtures.booking().checkIn(CHECK_IN));
        assertTrue(e.getMessage().contains("PENDING"));
    }

    @Test
    void checkInIsOnlyPossibleOnTheCheckInDate() {
        assertThrows(InvalidStateTransitionException.class, () -> confirmed().checkIn(CHECK_IN.minusDays(1)));
        assertThrows(InvalidStateTransitionException.class, () -> confirmed().checkIn(CHECK_IN.plusDays(1)));
        assertDoesNotThrow(() -> confirmed().checkIn(CHECK_IN));
    }

    @Test
    void cannotPayTwice() {
        assertThrows(InvalidStateTransitionException.class, () -> confirmed().pay());
    }

    @Test
    void cancelWhilePendingOrConfirmed() {
        Booking pending = Fixtures.booking();
        pending.cancel();
        assertEquals(BookingStatus.CANCELLED, pending.getStatus());

        Booking paid = confirmed();
        paid.cancel();
        assertEquals(BookingStatus.CANCELLED, paid.getStatus());
    }

    @Test
    void cannotCancelAfterCheckIn() {
        assertThrows(InvalidStateTransitionException.class, () -> checkedIn().cancel());
    }

    @Test
    void noShowOnOrAfterTheCheckInDateOnly() {
        assertThrows(InvalidStateTransitionException.class, () -> confirmed().markNoShow(CHECK_IN.minusDays(1)));
        Booking onDay = confirmed();
        onDay.markNoShow(CHECK_IN);
        assertEquals(BookingStatus.NO_SHOW, onDay.getStatus());
        Booking later = confirmed();
        later.markNoShow(CHECK_IN.plusDays(2));
        assertEquals(BookingStatus.NO_SHOW, later.getStatus());
    }

    @Test
    void noShowNeedsAConfirmedBooking() {
        assertThrows(InvalidStateTransitionException.class, () -> Fixtures.booking().markNoShow(CHECK_IN));
    }

    @Test
    void finalStatesRejectEverything() {
        Booking out = checkedIn();
        out.checkOut();
        assertThrows(InvalidStateTransitionException.class, out::pay);
        assertThrows(InvalidStateTransitionException.class, out::cancel);
        assertThrows(InvalidStateTransitionException.class, () -> out.checkIn(CHECK_IN));

        Booking cancelled = Fixtures.booking();
        cancelled.cancel();
        assertThrows(InvalidStateTransitionException.class, cancelled::pay);

        Booking noShow = confirmed();
        noShow.markNoShow(CHECK_IN);
        assertThrows(InvalidStateTransitionException.class, noShow::cancel);
    }

    @Test
    void undoCheckIn() {
        Booking b = checkedIn();
        b.undoCheckIn();
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
    }

    @Test
    void undoCheckOut() {
        Booking b = checkedIn();
        b.checkOut();
        b.undoCheckOut();
        assertEquals(BookingStatus.CHECKED_IN, b.getStatus());
    }

    @Test
    void undoCancelGoesBackToConfirmedIfPaidOtherwisePending() {
        Booking paid = confirmed();
        paid.cancel();
        paid.undoCancel();
        assertEquals(BookingStatus.CONFIRMED, paid.getStatus());

        Booking unpaid = Fixtures.booking();
        unpaid.cancel();
        unpaid.undoCancel();
        assertEquals(BookingStatus.PENDING, unpaid.getStatus());
    }

    @Test
    void undoFromTheWrongStatusIsRejected() {
        assertThrows(InvalidStateTransitionException.class, () -> Fixtures.booking().undoCheckIn());
        assertThrows(InvalidStateTransitionException.class, () -> confirmed().undoCheckOut());
        assertThrows(InvalidStateTransitionException.class, () -> checkedIn().undoCancel());
    }

    @Test
    void priceCanBeAssignedOnlyOnce() {
        Booking b = Fixtures.booking();
        b.assignPrice(Money.of("231.42"));
        assertEquals(Money.of("231.42"), b.getTotalPrice());
        assertThrows(IllegalStateException.class, () -> b.assignPrice(Money.of("266.22")));
    }

    @Test
    void paymentAndRefundBookkeeping() {
        Booking b = confirmed();
        assertTrue(b.isPaid());
        assertEquals("TXN-1", b.getTransactionId().orElseThrow());
        assertEquals("PayFast", b.getProviderName().orElseThrow());
        b.recordRefund(Money.of("87.00"));
        assertEquals(Money.of("87"), b.getRefundedAmount());
    }

    @Test
    void restoreStateRollsBackToAKnownStatus() {
        Booking b = confirmed();
        b.restoreState(BookingStatus.PENDING);
        assertEquals(BookingStatus.PENDING, b.getStatus());
    }
}
