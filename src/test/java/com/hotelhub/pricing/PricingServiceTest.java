package com.hotelhub.pricing;

import com.hotelhub.TestData;
import com.hotelhub.model.Booking;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.pricing.decorator.PriceCalculatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Appendix A, pricing scenarios P1 to P5. */
class PricingServiceTest {

    private PricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService(new StandardPricing(), new PriceCalculatorFactory());
    }

    @Test
    void p1_regularGuestSingleRoomThreeNights() {
        Booking booking = TestData.booking("P1", TestData.guest(MembershipLevel.REGULAR),
                TestData.singleRoom("101"), LocalDate.of(2026, 3, 10), 3, TestData.noExtras());

        assertEquals("174.00", TestData.amount(pricingService.calculateTotal(booking)));
    }

    @Test
    void p2_silverGuestDoubleRoomWithExtraBed() {
        Booking booking = bookingP2();

        assertEquals("231.42", TestData.amount(pricingService.calculateTotal(booking)));
    }

    @Test
    void p3_goldGuestSuiteInSummerLongStayWithPickupAndLateCheckout() {
        Booking booking = TestData.booking("P3", TestData.guest(MembershipLevel.GOLD),
                TestData.suite("301"), LocalDate.of(2026, 7, 1), 8,
                TestData.extras(false, true, true));

        assertEquals("1702.56", TestData.amount(pricingService.calculateTotal(booking)));
    }

    @Test
    void p4_ramadanOfferReplacesAllOtherAdjustments() {
        pricingService.setPolicy(new RamadanPricing());
        Booking booking = TestData.booking("P4", TestData.guest(MembershipLevel.REGULAR),
                TestData.doubleRoom("201"), LocalDate.of(2026, 2, 15), 3, TestData.noExtras());

        assertEquals("266.22", TestData.amount(pricingService.calculateTotal(booking)));
    }

    @Test
    void p5_existingBookingKeepsItsPriceAfterPolicySwitch() {
        Booking booking = bookingP2();
        booking.assignPrice(pricingService.calculateTotal(booking));

        pricingService.setPolicy(new RamadanPricing());

        assertEquals("231.42", TestData.amount(booking.getTotalPrice()));
    }

    @Test
    void summerRuleAppliesToAugustButNotToSeptember() {
        Booking august = TestData.booking("A", TestData.guest(MembershipLevel.REGULAR),
                TestData.singleRoom("101"), LocalDate.of(2026, 8, 31), 1, TestData.noExtras());
        Booking september = TestData.booking("S", TestData.guest(MembershipLevel.REGULAR),
                TestData.singleRoom("101"), LocalDate.of(2026, 9, 1), 1, TestData.noExtras());

        assertEquals("69.60", TestData.amount(pricingService.calculateTotal(august)));
        assertEquals("58.00", TestData.amount(pricingService.calculateTotal(september)));
    }

    @Test
    void longStayDiscountStartsAtSevenNights() {
        Booking sixNights = TestData.booking("B6", TestData.guest(MembershipLevel.REGULAR),
                TestData.singleRoom("101"), LocalDate.of(2026, 3, 1), 6, TestData.noExtras());
        Booking sevenNights = TestData.booking("B7", TestData.guest(MembershipLevel.REGULAR),
                TestData.singleRoom("101"), LocalDate.of(2026, 3, 1), 7, TestData.noExtras());

        assertEquals("348.00", TestData.amount(pricingService.calculateTotal(sixNights)));
        assertEquals("365.40", TestData.amount(pricingService.calculateTotal(sevenNights)));
    }

    private Booking bookingP2() {
        return TestData.booking("P2", TestData.guest(MembershipLevel.SILVER),
                TestData.doubleRoom("201"), LocalDate.of(2026, 11, 5), 2,
                TestData.extras(true, false, false));
    }
}
