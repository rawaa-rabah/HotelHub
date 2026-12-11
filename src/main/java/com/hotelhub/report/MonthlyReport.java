package com.hotelhub.report;

import com.hotelhub.model.value.Money;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

/**
 * The numbers of one month. Immutable value object: it holds data and does no printing.
 * The occupancy rate is a fraction between 0 and 1, for example 0.0202 means 2.02%.
 */
public final class MonthlyReport {

    private final YearMonth month;
    private final BigDecimal occupancyRate;
    private final Money revenue;

    public MonthlyReport(YearMonth month, BigDecimal occupancyRate, Money revenue) {
        this.month = Objects.requireNonNull(month, "month is required");
        this.occupancyRate = Objects.requireNonNull(occupancyRate, "occupancy rate is required");
        this.revenue = Objects.requireNonNull(revenue, "revenue is required");
    }

    public YearMonth getMonth() {
        return month;
    }

    public BigDecimal getOccupancyRate() {
        return occupancyRate;
    }

    public Money getRevenue() {
        return revenue;
    }
}
