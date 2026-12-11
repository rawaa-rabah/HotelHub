package com.hotelhub.support;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingBuilder;
import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.room.DoubleRoomCreator;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.room.RoomStatus;
import com.hotelhub.model.value.Email;

import java.time.LocalDate;

public final class Fixtures {

    private Fixtures() {
    }

    public static Guest guest(MembershipLevel level, String phone) {
        return new Guest("G-1", "Ahmad", Email.of("ahmad@mail.com"), phone, level);
    }

    public static Room doubleRoom(String number, RoomStatus status) {
        return new DoubleRoomCreator().createRoom(number, status);
    }

    /** Booking of a double room, 10-13 March 2026 (3 nights). */
    public static Booking booking() {
        return new BookingBuilder()
                .guest(guest(MembershipLevel.REGULAR, null))
                .room(doubleRoom("201", RoomStatus.AVAILABLE))
                .dates(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13))
                .build();
    }
}
