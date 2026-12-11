package com.hotelhub.report;

/**
 * Prints the report on the console.
 */
public class ConsoleReportExporter implements ReportExporter {

    @Override
    public void export(MonthlyReport report) {
        for (String line : ReportFormatter.toLines(report)) {
            System.out.println(line);
        }
    }
}
