package com.hotelhub.report;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Turns a report into lines of text. Both exporters use it, so the layout is written once.
 */
final class ReportFormatter {

    private ReportFormatter() {
    }

    static List<String> toLines(MonthlyReport report) {
        BigDecimal occupancyPercent = report.getOccupancyRate()
                .movePointRight(2)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal revenue = report.getRevenue().rounded().getAmount();

        return List.of(
                "MONTHLY REPORT " + report.getMonth(),
                "Occupancy rate: " + occupancyPercent.toPlainString() + "%",
                "Revenue: " + revenue.toPlainString());
    }
}
