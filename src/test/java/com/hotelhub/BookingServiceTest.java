package com.hotelhub.service;

import com.hotelhub.exception.BookingNotFoundException;
import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingExtras;
import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.room.RoomStatus;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Money;
import com.hotelhub.notification.BookingEvent;
import com.hotelhub.notification.BookingEventType;
import com.hotelhub.payment.PaymentReceipt;
import com.hotelhub.payment.PaymentService;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundService;
import com.hotelhub.support.FakeBookingRepository;
import com.hotelhub.support.Fixtures;
import com.hotelhub.support.MutableClock;
import com.hotelhub.support.RecordingPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** BookingService with fake collaborators: it only coordinates, so the fakes show exactly what it asks them. */
class BookingServiceTest {

    private static final LocalDate CHECK_IN = LocalDate.of(2026, 3, 10);
    private static final LocalDate CHECK_OUT = LocalDate.of(2026, 3, 13);

    private final FakeBookingRepository repository = new FakeBookingRepository();
    private final RecordingPublisher publisher = new RecordingPublisher();
    private final MutableClock clock = new MutableClock(LocalDate.of(2026, 3, 1));

    private boolean roomFree = true;
    private RuntimeException paymentFailure;
    private Money refundToGive = Money.zero();
    private final List<Money> refundsPaid = new ArrayList<>();
    private BookingService service;

    private final Guest guest = Fixtures.guest(MembershipLevel.REGULAR, null);
    private final Room room = Fixtures.doubleRoom("201", RoomStatus.AVAILABLE);
    private final DateRange stay = new DateRange(CHECK_IN, CHECK_OUT);

    @BeforeEach
    void setUp() {
        service = new BookingService(
                repository,
                new AvailabilityService() {
                    @Override
                    public boolean isAvailable(Room r, DateRange range) {
                        return roomFree;
                    }
                },
                new PricingService() {
                    @Override
                    public Money calculateTotal(Booking b) {
                        return Money.of("174.00");
                    }
                },
                new PaymentService() {
                    @Override
                    public PaymentReceipt pay(Booking b) {
                        if (paymentFailure != null) {
                            throw paymentFailure;
                        }
                        return new PaymentReceipt("TXN-1", "PayFast");
                    }

                    @Override
                    public void refund(Booking b, Money amount) {
                        refundsPaid.add(amount);
                    }
                },
                new RefundService() {
                    @Override
                    public Money calculateRefund(Booking b) {
                        return refundToGive;
                    }
                },
                publisher,
                clock);
    }

    private Booking newBooking() {
        return service.createBooking(guest, room, stay, BookingExtras.none());
    }

    private List<String> eventNames() {
        return publisher.events.stream()
                .map(e -> e.getType() + (e.getUndoneType() == null ? "" : "(" + e.getUndoneType() + ")"))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ create

    @Test
    void createBookingPricesSavesAndPublishes() {
        Booking b = newBooking();
        assertEquals(BookingStatus.PENDING, b.getStatus());
        assertEquals(Money.of("174.00"), b.getTotalPrice());
        assertSame(b, service.getBooking(b.getId()));
        assertEquals(List.of("CREATED"), eventNames());
    }

    @Test
    void l1_createIsRejectedWhenTheRoomIsNotFree() {
        roomFree = false;
        assertThrows(RoomNotAvailableException.class, this::newBooking);
        assertTrue(service.listBookings().isEmpty());
        assertTrue(publisher.events.isEmpty());
    }

    @Test
    void l3_createIsRejectedForARoomUnderMaintenance() {
        Room maintenance = Fixtures.doubleRoom("302", RoomStatus.MAINTENANCE);
        RoomNotAvailableException e = assertThrows(RoomNotAvailableException.class,
                () -> service.createBooking(guest, maintenance, stay, BookingExtras.none()));
        assertTrue(e.getMessage().contains("302"));
        assertTrue(service.listBookings().isEmpty());
    }

    @Test
    void unknownBookingIdIsReported() {
        assertThrows(BookingNotFoundException.class, () -> service.getBooking("nope"));
    }

    // ------------------------------------------------------------------ payment (Y)

    @Test
    void y1_paymentConfirmsTheBookingAndStoresTheTransaction() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
        assertEquals("TXN-1", b.getTransactionId().orElseThrow());
        assertEquals("PayFast", b.getProviderName().orElseThrow());
        assertEquals(List.of("CREATED", "CONFIRMED"), eventNames());
    }

    @Test
    void y2_aDeclinedPaymentLeavesTheBookingPending() {
        Booking b = newBooking();
        paymentFailure = new PaymentDeclinedException("Amount is over the provider limit");
        assertThrows(PaymentDeclinedException.class, () -> service.confirmBooking(b.getId()));
        assertEquals(BookingStatus.PENDING, b.getStatus());
        assertFalse(b.isPaid());
        assertEquals(List.of("CREATED"), eventNames());   // nobody is notified of a confirmation

        paymentFailure = null;                            // Y3: another provider works
        service.confirmBooking(b.getId());
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
    }

    @Test
    void payingTwiceIsRejectedBeforeAnyMoneyMoves() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        paymentFailure = new IllegalStateException("must not be charged again");
        assertThrows(InvalidStateTransitionException.class, () -> service.confirmBooking(b.getId()));
    }

    // ------------------------------------------------------------------ lifecycle (L)

    @Test
    void l4_checkInOfAPendingBookingIsRejected() {
        Booking b = newBooking();
        clock.setDate(CHECK_IN);
        assertThrows(InvalidStateTransitionException.class, () -> service.checkIn(b.getId()));
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
    }

    @Test
    void l5_fullFlowEndsCheckedOutWithADirtyRoom() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        clock.setDate(CHECK_IN);
        service.checkIn(b.getId());
        assertEquals(RoomStatus.OCCUPIED, room.getStatus());
        clock.setDate(CHECK_OUT);
        service.checkOut(b.getId());

        assertEquals(BookingStatus.CHECKED_OUT, b.getStatus());
        assertEquals(RoomStatus.DIRTY, room.getStatus());
        assertEquals(List.of("CREATED", "CONFIRMED", "CHECKED_IN", "CHECKED_OUT"), eventNames());
    }

    @Test
    void checkInBeforeTheCheckInDateIsRejectedAndTheRoomStaysAvailable() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());            // clock is still 1 March
        assertThrows(InvalidStateTransitionException.class, () -> service.checkIn(b.getId()));
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
    }

    @Test
    void aDirtyRoomCannotBeCheckedInto() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        clock.setDate(CHECK_IN);
        room.markDirty();
        assertThrows(RoomNotAvailableException.class, () -> service.checkIn(b.getId()));
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
        room.markAvailable();
        assertDoesNotThrow(() -> service.checkIn(b.getId()));
    }

    @Test
    void noShowIsAllowedOnTheCheckInDateAndPublished() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        assertThrows(InvalidStateTransitionException.class, () -> service.markNoShow(b.getId()));
        clock.setDate(CHECK_IN);
        service.markNoShow(b.getId());
        assertEquals(BookingStatus.NO_SHOW, b.getStatus());
        assertEquals("NO_SHOW", eventNames().get(eventNames().size() - 1));
    }

    // ------------------------------------------------------------------ cancellation (R, U3)

    @Test
    void r2_cancellingAPaidBookingRefundsThroughThePaymentService() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        refundToGive = Money.of("87.00");

        Money refund = service.cancelBooking(b.getId());

        assertEquals(Money.of("87.00"), refund);
        assertEquals(List.of(Money.of("87.00")), refundsPaid);
        assertEquals(Money.of("87.00"), b.getRefundedAmount());
        assertEquals(BookingStatus.CANCELLED, b.getStatus());
        assertEquals("CANCELLED", eventNames().get(eventNames().size() - 1));
    }

    @Test
    void r3_aZeroRefundPaysNothing() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        refundToGive = Money.zero();
        assertEquals(Money.zero(), service.cancelBooking(b.getId()));
        assertTrue(refundsPaid.isEmpty());
    }

    @Test
    void r5_cancellingAPendingBookingNeedsNoRefund() {
        Booking b = newBooking();
        refundToGive = Money.of("999");              // must be ignored: nothing was paid
        assertEquals(Money.zero(), service.cancelBooking(b.getId()));
        assertTrue(refundsPaid.isEmpty());
        assertEquals(BookingStatus.CANCELLED, b.getStatus());
    }

    @Test
    void cancellingACheckedInBookingIsRejectedWithoutPayingAnything() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        clock.setDate(CHECK_IN);
        service.checkIn(b.getId());
        refundToGive = Money.of("174.00");
        assertThrows(InvalidStateTransitionException.class, () -> service.cancelBooking(b.getId()));
        assertTrue(refundsPaid.isEmpty());
        assertEquals(BookingStatus.CHECKED_IN, b.getStatus());
    }

    @Test
    void aFailedRefundRollsTheCancellationBack() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        refundToGive = Money.of("50");
        PaymentService failing = new PaymentService() {
            @Override
            public void refund(Booking booking, Money amount) {
                throw new IllegalStateException("provider is down");
            }
        };
        BookingService s = new BookingService(repository, new AvailabilityService(), new PricingService(),
                failing, new RefundService() {
                    @Override
                    public Money calculateRefund(Booking booking) {
                        return Money.of("50");
                    }
                }, publisher, clock);
        assertThrows(IllegalStateException.class, () -> s.cancelBooking(b.getId()));
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
        assertTrue(b.getRefundedAmount().isZero());
    }

    @Test
    void u3_aCancellationWithAPaidRefundCannotBeUndone() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        refundToGive = Money.of("174.00");
        service.cancelBooking(b.getId());

        UndoNotAllowedException e =
                assertThrows(UndoNotAllowedException.class, () -> service.revertCancellation(b.getId()));
        assertTrue(e.getMessage().contains("174.00"));
        assertTrue(e.getMessage().contains("refund"));
        assertEquals(BookingStatus.CANCELLED, b.getStatus());
    }

    @Test
    void aCancellationWithoutRefundCanBeUndone() {
        Booking paid = newBooking();
        service.confirmBooking(paid.getId());
        refundToGive = Money.zero();
        service.cancelBooking(paid.getId());
        service.revertCancellation(paid.getId());
        assertEquals(BookingStatus.CONFIRMED, paid.getStatus());

        Booking unpaid = newBooking();
        service.cancelBooking(unpaid.getId());
        service.revertCancellation(unpaid.getId());
        assertEquals(BookingStatus.PENDING, unpaid.getStatus());
        assertEquals("UNDONE(CANCELLED)", eventNames().get(eventNames().size() - 1));
    }

    // ------------------------------------------------------------------ undo (U1, U2)

    @Test
    void u1_undoingACheckOutReturnsToCheckedInAndOccupiedAndPublishesUndone() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        clock.setDate(CHECK_IN);
        service.checkIn(b.getId());
        service.checkOut(b.getId());
        assertEquals(RoomStatus.DIRTY, room.getStatus());

        service.revertCheckOut(b.getId());

        assertEquals(BookingStatus.CHECKED_IN, b.getStatus());
        assertEquals(RoomStatus.OCCUPIED, room.getStatus());
        BookingEvent last = publisher.events.get(publisher.events.size() - 1);
        assertEquals(BookingEventType.UNDONE, last.getType());
        assertEquals(BookingEventType.CHECKED_OUT, last.getUndoneType());
    }

    @Test
    void u2_redoingTheCheckOutMakesTheRoomDirtyAgain() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        clock.setDate(CHECK_IN);
        service.checkIn(b.getId());
        service.checkOut(b.getId());
        service.revertCheckOut(b.getId());

        service.checkOut(b.getId());

        assertEquals(BookingStatus.CHECKED_OUT, b.getStatus());
        assertEquals(RoomStatus.DIRTY, room.getStatus());
    }

    @Test
    void undoingACheckInReturnsToConfirmedAndAvailable() {
        Booking b = newBooking();
        service.confirmBooking(b.getId());
        clock.setDate(CHECK_IN);
        service.checkIn(b.getId());
        service.revertCheckIn(b.getId());
        assertEquals(BookingStatus.CONFIRMED, b.getStatus());
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
    }

    @Test
    void undoingACreationDeletesTheBooking() {
        Booking b = newBooking();
        service.deleteCreated(b.getId());
        assertThrows(BookingNotFoundException.class, () -> service.getBooking(b.getId()));
        assertEquals("UNDONE(CREATED)", eventNames().get(eventNames().size() - 1));
    }

    @Test
    void undoOfAnActionThatNeverHappenedIsRejected() {
        Booking b = newBooking();
        assertThrows(InvalidStateTransitionException.class, () -> service.revertCheckOut(b.getId()));
        assertThrows(InvalidStateTransitionException.class, () -> service.revertCheckIn(b.getId()));
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
    }
}
