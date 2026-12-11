package com.hotelhub.report;

import com.hotelhub.TestData;
import com.hotelhub.model.Booking;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.Money;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.InMemoryBookingRepository;
import com.hotelhub.repository.InMemoryRoomRepository;
import com.hotelhub.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A hotel with 8 rooms. March has 31 days, so 248 room-nights are possible. */
class ReportServiceTest {

    private static final YearMonth MARCH = YearMonth.of(2026, 3);

    private BookingRepository bookings;
    private Room room101;
    private Room room201;
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        RoomRepository rooms = new InMemoryRoomRepository();
        bookings = new InMemoryBookingRepository();
        room101 = TestData.singleRoom("101");
        room201 = TestData.doubleRoom("201");
        rooms.save(room101);
        rooms.save(TestData.singleRoom("102"));
        rooms.save(TestData.singleRoom("103"));
        rooms.save(room201);
        rooms.save(TestData.doubleRoom("202"));
        rooms.save(TestData.doubleRoom("203"));
        rooms.save(TestData.suite("301"));
        rooms.save(TestData.suite("302"));
        reportService = new ReportService(bookings, rooms);
    }

    @Test
    void monthWithoutBookingsIsZero() {
        MonthlyReport report = reportService.generateMonthlyReport(MARCH);

        assertEquals(new BigDecimal("0.0000"), report.getOccupancyRate());
        assertEquals("0.00", TestData.amount(report.getRevenue()));
    }

    @Test
    void occupancyCountsOnlyTheNightsInsideTheMonth() {
        save("A", room101, LocalDate.of(2026, 3, 10), 3, BookingStatus.CONFIRMED, "174.00");
        save("B", room201, LocalDate.of(2026, 3, 30), 3, BookingStatus.CHECKED_OUT, "231.42");

        MonthlyReport march = reportService.generateMonthlyReport(MARCH);
        MonthlyReport april = reportService.generateMonthlyReport(YearMonth.of(2026, 4));

        assertEquals(new BigDecimal("0.0202"), march.getOccupancyRate());
        assertEquals(new BigDecimal("0.0042"), april.getOccupancyRate());
    }

    @Test
    void revenueAddsPaidBookingsAndSubtractsRefunds() {
        save("A", room101, LocalDate.of(2026, 3, 10), 3, BookingStatus.CONFIRMED, "174.00");
        save("B", room201, LocalDate.of(2026, 3, 30), 3, BookingStatus.CHECKED_OUT, "231.42");
        Booking cancelled = save("C", room101, LocalDate.of(2026, 3, 20), 3,
                BookingStatus.CANCELLED, "174.00");
        cancelled.recordRefund(Money.of("87.00"));

        MonthlyReport report = reportService.generateMonthlyReport(MARCH);

        assertEquals("318.42", TestData.amount(report.getRevenue()));
    }

    @Test
    void pendingAndNoShowBookingsAreNotCounted() {
        save("D", room101, LocalDate.of(2026, 3, 10), 2, BookingStatus.PENDING, "116.00");
        save("E", room201, LocalDate.of(2026, 3, 10), 1, BookingStatus.NO_SHOW, "90.00");

        MonthlyReport report = reportService.generateMonthlyReport(MARCH);

        assertEquals(new BigDecimal("0.0000"), report.getOccupancyRate());
        assertEquals("0.00", TestData.amount(report.getRevenue()));
    }

    private Booking save(String id, Room room, LocalDate checkIn, int nights,
                         BookingStatus status, String total) {
        Booking booking = TestData.booking(id, TestData.guest(MembershipLevel.REGULAR),
                room, checkIn, nights, TestData.noExtras());
        booking.assignPrice(Money.of(total));
        booking.restoreState(status);
        bookings.save(booking);
        return booking;
    }
}
