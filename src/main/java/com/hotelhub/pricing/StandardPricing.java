package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.model.value.Money;

import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Normal pricing. Three adjustments, each one multiplying the running amount,
 * in this order: summer season, long stay, membership discount.
 */
public class StandardPricing implements PricingPolicy {

    private static final Set<Month> SUMMER_MONTHS = EnumSet.of(Month.JULY, Month.AUGUST);
    private static final BigDecimal SUMMER_RATE = new BigDecimal("1.20");
    private static final long LONG_STAY_NIGHTS = 7;
    private static final BigDecimal LONG_STAY_RATE = new BigDecimal("0.90");

    private final Map<MembershipLevel, BigDecimal> membershipRates = new EnumMap<>(MembershipLevel.class);

    public StandardPricing() {
        membershipRates.put(MembershipLevel.REGULAR, BigDecimal.ONE);
        membershipRates.put(MembershipLevel.SILVER, new BigDecimal("0.95"));
        membershipRates.put(MembershipLevel.GOLD, new BigDecimal("0.90"));
    }

    @Override
    public Money applyAdjustments(Money subtotal, Booking booking) {
        Money amount = subtotal;

        Month checkInMonth = booking.getDateRange().getCheckIn().getMonth();
        if (SUMMER_MONTHS.contains(checkInMonth)) {
            amount = amount.times(SUMMER_RATE);
        }
        if (booking.getNights() >= LONG_STAY_NIGHTS) {
            amount = amount.times(LONG_STAY_RATE);
        }
        MembershipLevel level = booking.getGuest().getMembershipLevel();
        return amount.times(membershipRates.get(level));
    }

    @Override
    public String getName() {
        return "Standard";
    }
}
