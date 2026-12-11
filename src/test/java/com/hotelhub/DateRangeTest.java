package com.hotelhub.model.value;

import com.hotelhub.exception.InvalidDateRangeException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DateRangeTest {

    private static DateRange range(String in, String out) {
        return new DateRange(LocalDate.parse(in), LocalDate.parse(out));
    }

    @Test
    void nightsAreTheDaysBetween() {
        assertEquals(3, range("2026-03-10", "2026-03-13").getNights());
    }

    @Test
    void checkOutMustBeAfterCheckIn() {
        assertThrows(InvalidDateRangeException.class, () -> range("2026-03-10", "2026-03-10"));
        assertThrows(InvalidDateRangeException.class, () -> range("2026-03-10", "2026-03-09"));
    }

    @Test
    void l1_overlappingRangesOverlap() {
        assertTrue(range("2026-03-10", "2026-03-13").overlaps(range("2026-03-12", "2026-03-14")));
        assertTrue(range("2026-03-12", "2026-03-14").overlaps(range("2026-03-10", "2026-03-13")));
    }

    @Test
    void l2_newBookingMayStartOnTheCheckOutDay() {
        assertFalse(range("2026-03-10", "2026-03-13").overlaps(range("2026-03-13", "2026-03-15")));
        assertFalse(range("2026-03-13", "2026-03-15").overlaps(range("2026-03-10", "2026-03-13")));
    }

    @Test
    void containsMeansTheGuestSleepsThatNight() {
        DateRange r = range("2026-03-10", "2026-03-13");
        assertTrue(r.contains(LocalDate.parse("2026-03-10")));
        assertTrue(r.contains(LocalDate.parse("2026-03-12")));
        assertFalse(r.contains(LocalDate.parse("2026-03-13")));
    }
}
