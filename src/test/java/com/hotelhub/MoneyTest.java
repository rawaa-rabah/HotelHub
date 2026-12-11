package com.hotelhub.model.value;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void roundsHalfUpOnlyAtTheEnd() {
        // Worked example P3 from the project PDF: 1510 x1.20 x0.90 x0.90 x1.16 = 1702.5552 -> 1702.56
        Money total = Money.of("1510")
                .times(new BigDecimal("1.20"))
                .times(new BigDecimal("0.90"))
                .times(new BigDecimal("0.90"))
                .times(new BigDecimal("1.16"));
        assertEquals(Money.of("1702.5552"), total);   // nothing was rounded on the way
        assertEquals(new BigDecimal("1702.56"), total.rounded().getAmount());
    }

    @Test
    void halfUpRoundsFiveUp() {
        assertEquals(new BigDecimal("0.13"), Money.of("0.125").rounded().getAmount());
        assertEquals(new BigDecimal("0.12"), Money.of("0.124").rounded().getAmount());
    }

    @Test
    void equalityIgnoresScale() {
        assertEquals(Money.of("174"), Money.of("174.00"));
        assertEquals(Money.of("174").hashCode(), Money.of("174.00").hashCode());
        assertNotEquals(Money.of("174"), Money.of("174.01"));
    }

    @Test
    void plusMinusAndComparison() {
        assertEquals(Money.of("30"), Money.of("10").plus(Money.of("20")));
        assertEquals(Money.of("-5"), Money.of("5").minus(Money.of("10")));
        assertTrue(Money.of("2").isGreaterThan(Money.of("1")));
        assertFalse(Money.zero().isGreaterThan(Money.zero()));
        assertTrue(Money.zero().isZero());
    }

    @Test
    void toStringHasTwoDecimals() {
        assertEquals("174.00", Money.of("174").toString());
    }
}
