package com.hotelhub.report;

import com.hotelhub.exception.HotelException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Writes the report to a text file. An older file with the same name is replaced.
 */
public class TextFileReportExporter implements ReportExporter {

    private final Path file;

    public TextFileReportExporter(Path file) {
        this.file = Objects.requireNonNull(file, "report file is required");
    }

    @Override
    public void export(MonthlyReport report) {
        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.write(file, ReportFormatter.toLines(report));
        } catch (IOException e) {
            throw new HotelException("Could not write the report to " + file);
        }
    }
}
