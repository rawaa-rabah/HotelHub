package com.hotelhub.model.booking;

import com.hotelhub.exception.InvalidDateRangeException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingBuilder;
import com.hotelhub.model.BookingExtras;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.room.RoomStatus;
import com.hotelhub.support.Fixtures;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingBuilderTest {

    private final LocalDate in = LocalDate.of(2026, 3, 10);
    private final LocalDate out = LocalDate.of(2026, 3, 13);

    private BookingBuilder complete() {
        return new BookingBuilder()
                .guest(Fixtures.guest(MembershipLevel.SILVER, "0599000000"))
                .room(Fixtures.doubleRoom("201", RoomStatus.AVAILABLE))
                .dates(in, out);
    }

    @Test
    void buildsAPendingBookingWithoutExtrasByDefault() {
        Booking b = complete().build();
        assertEquals(BookingStatus.PENDING, b.getStatus());
        assertEquals(3, b.getNights());
        assertFalse(b.getExtras().hasExtraBed());
        assertFalse(b.isPaid());
        assertTrue(b.getTotalPrice().isZero());
        assertTrue(b.getId().startsWith("B-"));
    }

    @Test
    void carriesTheChosenExtras() {
        Booking b = complete().extras(new BookingExtras(true, true, false, "high floor")).build();
        assertTrue(b.getExtras().hasExtraBed());
        assertTrue(b.getExtras().hasAirportPickup());
        assertFalse(b.getExtras().hasLateCheckout());
        assertEquals("high floor", b.getExtras().getSpecialRequests());
    }

    @Test
    void requiredFieldsAreValidated() {
        assertThrows(IllegalStateException.class,
                () -> new BookingBuilder().room(Fixtures.doubleRoom("201", RoomStatus.AVAILABLE)).dates(in, out).build());
        assertThrows(IllegalStateException.class,
                () -> new BookingBuilder().guest(Fixtures.guest(MembershipLevel.REGULAR, null)).dates(in, out).build());
        assertThrows(IllegalStateException.class,
                () -> new BookingBuilder().guest(Fixtures.guest(MembershipLevel.REGULAR, null))
                        .room(Fixtures.doubleRoom("201", RoomStatus.AVAILABLE)).build());
    }

    @Test
    void dateRulesAreValidated() {
        assertThrows(InvalidDateRangeException.class, () -> complete().dates(out, in));
        assertThrows(InvalidDateRangeException.class, () -> complete().dates(in, in));
    }

    @Test
    void everyBookingGetsItsOwnId() {
        assertNotEquals(complete().build().getId(), complete().build().getId());
    }
}
