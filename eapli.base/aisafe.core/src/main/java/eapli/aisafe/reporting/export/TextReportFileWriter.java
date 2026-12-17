package eapli.aisafe.reporting.export;

import eapli.aisafe.reporting.domain.ReportDocument;
import eapli.aisafe.reporting.domain.ReportSection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

public class TextReportFileWriter implements ReportFileWriter {

    private static final String SEPARATOR =
            "===============================================================================";
    private static final DateTimeFormatter DISPLAY_TIMESTAMP =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    private final Path outputDirectory;
    private final Clock clock;

    public TextReportFileWriter() {
        this(Paths.get("montlyReports"), Clock.systemDefaultZone());
    }

    public TextReportFileWriter(final Path outputDirectory, final Clock clock) {
        this.outputDirectory = Objects.requireNonNull(
                outputDirectory, "Output directory cannot be null.");
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null.");
    }

    @Override
    public String write(final ReportDocument report, final String fileNamePrefix) {
        Objects.requireNonNull(report, "Report cannot be null.");
        validateFileNamePrefix(fileNamePrefix);

        final LocalDateTime generatedAt = LocalDateTime.now(clock);
        final String fileName = fileNamePrefix + ".txt";
        final Path outputPath = outputDirectory.resolve(fileName);

        try {
            Files.createDirectories(outputDirectory);
            Files.writeString(outputPath, buildContent(report, generatedAt),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (final IOException e) {
            throw new IllegalStateException("Failed to write report file: " + fileName, e);
        }

        return outputPath.toString();
    }

    private void validateFileNamePrefix(final String fileNamePrefix) {
        if (fileNamePrefix == null || !fileNamePrefix.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException(
                    "File name prefix must contain only letters, numbers, underscores, or hyphens.");
        }
    }

    private String buildContent(final ReportDocument report, final LocalDateTime generatedAt) {
        final StringBuilder content = new StringBuilder();
        content.append(SEPARATOR).append(System.lineSeparator());
        content.append(center(report.title().toUpperCase(Locale.ROOT)))
                .append(System.lineSeparator());
        content.append(SEPARATOR).append(System.lineSeparator());
        content.append("Period: ").append(report.period()).append(System.lineSeparator());
        content.append("Generated at: ").append(generatedAt.format(DISPLAY_TIMESTAMP))
                .append(System.lineSeparator());

        for (final ReportSection section : report.sections()) {
            content.append(System.lineSeparator());
            content.append('[').append(section.title().toUpperCase(Locale.ROOT)).append(']')
                    .append(System.lineSeparator());
            for (final String line : section.lines()) {
                content.append(line).append(System.lineSeparator());
            }
        }

        content.append(System.lineSeparator()).append(SEPARATOR)
                .append(System.lineSeparator());
        return content.toString();
    }

    private String center(final String text) {
        final int padding = Math.max(0, (SEPARATOR.length() - text.length()) / 2);
        return " ".repeat(padding) + text;
    }
}
