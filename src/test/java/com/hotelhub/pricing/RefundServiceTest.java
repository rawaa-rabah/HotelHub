package com.hotelhub.pricing;

import com.hotelhub.TestData;
import com.hotelhub.model.Booking;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.value.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Appendix A, refund scenarios R1 to R4. The injected clock decides what "today" is. */
class RefundServiceTest {

    private static final LocalDate CHECK_IN = LocalDate.of(2026, 3, 10);

    private RefundPolicyResolver resolver;
    private Booking p1;

    @BeforeEach
    void setUp() {
        resolver = new RefundPolicyResolver();
        p1 = TestData.booking("P1", TestData.guest(MembershipLevel.REGULAR),
                TestData.singleRoom("101"), CHECK_IN, 3, TestData.noExtras());
        p1.assignPrice(Money.of("174.00"));
    }

    @Test
    void r1_nineDaysBeforeCheckInGivesFullRefund() {
        assertEquals("174.00", refundOn(LocalDate.of(2026, 3, 1), p1));
    }

    @Test
    void r2_fourDaysBeforeCheckInGivesHalfRefund() {
        assertEquals("87.00", refundOn(LocalDate.of(2026, 3, 6), p1));
    }

    @Test
    void r3_oneDayBeforeCheckInGivesNoRefund() {
        assertEquals("0.00", refundOn(LocalDate.of(2026, 3, 9), p1));
    }

    @Test
    void r4_goldGuestAlwaysGetsFullRefund() {
        Booking p3 = TestData.booking("P3", TestData.guest(MembershipLevel.GOLD),
                TestData.suite("301"), LocalDate.of(2026, 7, 1), 8, TestData.noExtras());
        p3.assignPrice(Money.of("1702.56"));

        assertEquals("1702.56", refundOn(LocalDate.of(2026, 6, 30), p3));
    }

    @Test
    void exactlySevenDaysIsStillFullRefund() {
        assertEquals("174.00", refundOn(LocalDate.of(2026, 3, 3), p1));
    }

    @Test
    void sixDaysAndExactlyTwoDaysAreHalfRefund() {
        assertEquals("87.00", refundOn(LocalDate.of(2026, 3, 4), p1));
        assertEquals("87.00", refundOn(LocalDate.of(2026, 3, 8), p1));
    }

    @Test
    void checkInDayAndLaterGiveNoRefund() {
        assertEquals("0.00", refundOn(CHECK_IN, p1));
        assertEquals("0.00", refundOn(LocalDate.of(2026, 3, 12), p1));
    }

    @Test
    void halfRefundIsRoundedHalfUp() {
        p1.assignPrice(Money.of("55.11"));

        assertEquals("27.56", refundOn(LocalDate.of(2026, 3, 6), p1));
    }

    private String refundOn(LocalDate today, Booking booking) {
        RefundService refundService = new RefundService(resolver, TestData.clockOn(today));
        return TestData.amount(refundService.calculateRefund(booking));
    }
}
