package com.hotelhub.report;

import com.hotelhub.model.Booking;
import com.hotelhub.model.booking.state.BookingStatus;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.model.value.Money;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Calculates the monthly report. It only counts; printing is the job of a ReportExporter.
 */
public class ReportService {

    /** Only bookings that were paid and not cancelled count as booked and as revenue. */
    private static final Set<BookingStatus> COUNTED_STATUSES = EnumSet.of(
            BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.CHECKED_OUT);

    private static final int RATE_SCALE = 4;
    private static final BigDecimal MINUS_ONE = new BigDecimal("-1");

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public ReportService(BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "booking repository is required");
        this.roomRepository = Objects.requireNonNull(roomRepository, "room repository is required");
    }

    public MonthlyReport generateMonthlyReport(YearMonth month) {
        List<Booking> bookings = bookingRepository.findAll();
        BigDecimal occupancyRate = occupancyRate(bookings, month);
        Money revenue = revenue(bookings, month);
        return new MonthlyReport(month, occupancyRate, revenue);
    }

    /** booked room-nights / (number of rooms x days in the month) */
    private BigDecimal occupancyRate(List<Booking> bookings, YearMonth month) {
        long possibleNights = (long) roomRepository.findAll().size() * month.lengthOfMonth();
        if (possibleNights == 0) {
            return BigDecimal.ZERO.setScale(RATE_SCALE);
        }

        long bookedNights = 0;
        for (Booking booking : bookings) {
            if (COUNTED_STATUSES.contains(booking.getStatus())) {
                bookedNights += nightsInMonth(booking.getDateRange(), month);
            }
        }
        return BigDecimal.valueOf(bookedNights)
                .divide(BigDecimal.valueOf(possibleNights), RATE_SCALE, RoundingMode.HALF_UP);
    }

    /** A booking can cross two months, so only the nights inside this month are counted. */
    private long nightsInMonth(DateRange dateRange, YearMonth month) {
        long nights = 0;
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            if (dateRange.contains(month.atDay(day))) {
                nights++;
            }
        }
        return nights;
    }

    /**
     * Totals of the counted bookings minus the refunds.
     * A booking belongs to the month of its check-in date.
     */
    private Money revenue(List<Booking> bookings, YearMonth month) {
        Money totals = Money.zero();
        Money refunds = Money.zero();
        for (Booking booking : bookings) {
            if (!checksInDuring(booking, month)) {
                continue;
            }
            if (COUNTED_STATUSES.contains(booking.getStatus())) {
                totals = totals.plus(booking.getTotalPrice());
            }
            refunds = refunds.plus(booking.getRefundedAmount());
        }
        return totals.plus(refunds.times(MINUS_ONE)).rounded();
    }

    private boolean checksInDuring(Booking booking, YearMonth month) {
        return YearMonth.from(booking.getDateRange().getCheckIn()).equals(month);
    }
}
