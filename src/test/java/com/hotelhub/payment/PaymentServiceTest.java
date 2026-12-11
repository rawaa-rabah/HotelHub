package com.hotelhub.payment;

import com.hotelhub.TestData;
import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.value.Money;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Appendix A, payment scenarios Y1 to Y3, run against the real SDK classes. */
class PaymentServiceTest {

    private PaymentGatewayRegistry registry;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        registry = new PaymentGatewayRegistry();
        registry.register(new PayFastAdapter(new PayFastClient(), "test-key"));
        registry.register(new GlobalPayAdapter(new GlobalPayGateway(), "test-token"));
        paymentService = new PaymentService(registry);
    }

    @Test
    void y1_payFastTakesThePayment() {
        registry.setActive("PayFast");
        Booking booking = bookingWithTotal("P1", "174.00");

        PaymentReceipt receipt = paymentService.pay(booking);

        assertEquals("PayFast", receipt.getProviderName());
        assertEquals("PayFast", booking.getProviderName());
        assertEquals(receipt.getTransactionId(), booking.getTransactionId());
    }

    @Test
    void y2_globalPayDeclinesAmountOverItsLimit() {
        registry.setActive("GlobalPay");
        Booking booking = bookingWithTotal("Y2", "3784.50");

        PaymentDeclinedException error =
                assertThrows(PaymentDeclinedException.class, () -> paymentService.pay(booking));

        assertTrue(error.getMessage().contains("GlobalPay declined"));
        assertNull(booking.getTransactionId());
    }

    @Test
    void y3_sameBookingSucceedsAfterSwitchingToPayFast() {
        registry.setActive("GlobalPay");
        Booking booking = bookingWithTotal("Y2", "3784.50");
        assertThrows(PaymentDeclinedException.class, () -> paymentService.pay(booking));

        registry.setActive("PayFast");
        PaymentReceipt receipt = paymentService.pay(booking);

        assertEquals("PayFast", receipt.getProviderName());
    }

    @Test
    void refundGoesToTheProviderThatTookThePayment() {
        registry.setActive("GlobalPay");
        Booking booking = bookingWithTotal("B1", "231.42");
        paymentService.pay(booking);

        registry.setActive("PayFast");
        paymentService.refund(booking, Money.of("115.71"));

        assertEquals("GlobalPay", booking.getProviderName());
        assertEquals("115.71", TestData.amount(booking.getRefundedAmount()));
    }

    @Test
    void payFastDeclinesAmountOverItsLimit() {
        registry.setActive("PayFast");
        Booking booking = bookingWithTotal("B2", "5000.01");

        assertThrows(PaymentDeclinedException.class, () -> paymentService.pay(booking));
    }

    private Booking bookingWithTotal(String id, String total) {
        Booking booking = TestData.booking(id, TestData.guest(MembershipLevel.REGULAR),
                TestData.singleRoom("101"), LocalDate.of(2026, 3, 10), 3, TestData.noExtras());
        booking.assignPrice(Money.of(total));
        return booking;
    }
}
