package com.hotelhub;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingExtras;
import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.room.DoubleRoom;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.room.RoomStatus;
import com.hotelhub.model.room.SingleRoom;
import com.hotelhub.model.room.Suite;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Email;
import com.hotelhub.model.value.Money;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Builds the objects the tests need.
 * Every "new Guest / new Booking / new Room" of the tests is here, so if a
 * constructor changes, only this file has to change.
 */
public final class TestData {

    private static final ZoneId ZONE = ZoneId.systemDefault();

    private TestData() {
    }

    public static Guest guest(MembershipLevel level) {
        return new Guest("G1", "Test Guest", null, Email.of("guest@mail.com"), level);
    }

    public static Room singleRoom(String number) {
        return new SingleRoom(number, RoomStatus.AVAILABLE);
    }

    public static Room doubleRoom(String number) {
        return new DoubleRoom(number, RoomStatus.AVAILABLE);
    }

    public static Room suite(String number) {
        return new Suite(number, RoomStatus.AVAILABLE);
    }

    public static BookingExtras noExtras() {
        return new BookingExtras(false, false, false, "");
    }

    public static BookingExtras extras(boolean extraBed, boolean airportPickup, boolean lateCheckout) {
        return new BookingExtras(extraBed, airportPickup, lateCheckout, "");
    }

    public static Booking booking(String id, Guest guest, Room room,
                                  LocalDate checkIn, int nights, BookingExtras extras) {
        DateRange dates = new DateRange(checkIn, checkIn.plusDays(nights));
        return new Booking(id, guest, room, dates, extras);
    }

    /** A clock that always says it is the given day. */
    public static Clock clockOn(LocalDate today) {
        return Clock.fixed(today.atStartOfDay(ZONE).toInstant(), ZONE);
    }

    /** Money as text with two decimals, for example "174.00". */
    public static String amount(Money money) {
        return money.rounded().getAmount().toPlainString();
    }
}
