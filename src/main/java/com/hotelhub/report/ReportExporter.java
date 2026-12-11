package com.hotelhub.report;

/**
 * Strategy for where a report goes: the console, a text file, or something new later.
 */
public interface ReportExporter {

    void export(MonthlyReport report);
}
