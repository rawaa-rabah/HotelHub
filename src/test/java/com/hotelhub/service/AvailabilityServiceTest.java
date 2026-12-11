package com.hotelhub.service;

import com.hotelhub.TestData;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.InMemoryBookingRepository;
import com.hotelhub.repository.InMemoryRoomRepository;
import com.hotelhub.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Appendix A, scenarios L1 and L2: room 201 is booked 10 to 13 March. */
class AvailabilityServiceTest {

    private Room room201;
    private Room room202;
    private AvailabilityService availabilityService;

    @BeforeEach
    void setUp() {
        RoomRepository rooms = new InMemoryRoomRepository();
        BookingRepository bookings = new InMemoryBookingRepository();
        room201 = TestData.doubleRoom("201");
        room202 = TestData.doubleRoom("202");
        rooms.save(room201);
        rooms.save(room202);
        bookings.save(TestData.booking("B1", TestData.guest(MembershipLevel.REGULAR),
                room201, LocalDate.of(2026, 3, 10), 3, TestData.noExtras()));
        availabilityService = new AvailabilityService(bookings, rooms);
    }

    @Test
    void l1_overlappingDatesAreNotAvailable() {
        assertFalse(availabilityService.isAvailable(room201, march(12, 14)));
    }

    @Test
    void l2_newBookingMayStartOnTheCheckOutDay() {
        assertTrue(availabilityService.isAvailable(room201, march(13, 15)));
    }

    @Test
    void newBookingMayEndOnTheCheckInDay() {
        assertTrue(availabilityService.isAvailable(room201, march(8, 10)));
    }

    @Test
    void anotherRoomIsFreeOnTheSameDates() {
        assertTrue(availabilityService.isAvailable(room202, march(10, 13)));
    }

    @Test
    void roomThatIsNotInTheHotelIsNotAvailable() {
        assertFalse(availabilityService.isAvailable(TestData.singleRoom("999"), march(10, 13)));
    }

    private DateRange march(int from, int to) {
        return new DateRange(LocalDate.of(2026, 3, from), LocalDate.of(2026, 3, to));
    }
}
