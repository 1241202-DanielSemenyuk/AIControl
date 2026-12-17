package eapli.aisafe.reporting.export;

import eapli.aisafe.reporting.domain.ReportDocument;
import eapli.aisafe.reporting.domain.ReportSection;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class TextReportFileWriterTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-06-11T14:30:15Z"), ZoneOffset.UTC);

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void ensureReportUsesStandardStructure() throws Exception {
        final Path outputDirectory = temporaryFolder.newFolder("reports").toPath();
        final TextReportFileWriter writer =
                new TextReportFileWriter(outputDirectory, FIXED_CLOCK);
        final ReportDocument report = new ReportDocument(
                "Monthly Statistics Report",
                "June 2026",
                List.of(new ReportSection("Overview", List.of("Flights performed: 4"))));

        final String filePath = writer.write(report, "monthly-statistics-2026-06");
        final String content = Files.readString(Path.of(filePath));

        assertTrue(filePath.endsWith("monthly-statistics-2026-06.txt"));
        assertTrue(content.contains("MONTHLY STATISTICS REPORT"));
        assertTrue(content.contains("Period: June 2026"));
        assertTrue(content.contains("Generated at: 2026-06-11 14:30:15"));
        assertTrue(content.contains("[OVERVIEW]"));
        assertTrue(content.contains("Flights performed: 4"));
    }

    @Test
    public void ensureUnsafeFileNamePrefixIsRejected() {
        final TextReportFileWriter writer =
                new TextReportFileWriter(temporaryFolder.getRoot().toPath(), FIXED_CLOCK);
        final ReportDocument report =
                new ReportDocument("Title", "June 2026", List.of());

        assertThrows(IllegalArgumentException.class,
                () -> writer.write(report, "../outside"));
    }

    @Test
    public void ensureExistingReportForTheSamePeriodIsReplaced() throws Exception {
        final Path outputDirectory = temporaryFolder.newFolder("collision").toPath();
        final TextReportFileWriter writer =
                new TextReportFileWriter(outputDirectory, FIXED_CLOCK);
        final ReportDocument original =
                new ReportDocument("Original", "June 2026", List.of());
        final ReportDocument replacement =
                new ReportDocument("Replacement", "June 2026", List.of());

        writer.write(original, "monthly-report");
        final String filePath = writer.write(replacement, "monthly-report");

        final String content = Files.readString(Path.of(filePath));
        assertTrue(filePath.endsWith("monthly-report.txt"));
        assertTrue(content.contains("REPLACEMENT"));
    }

    @Test
    public void ensureFileSystemFailuresAreReported() throws Exception {
        final Path regularFile = temporaryFolder.newFile("not-a-directory").toPath();
        final TextReportFileWriter writer =
                new TextReportFileWriter(regularFile, FIXED_CLOCK);
        final ReportDocument report =
                new ReportDocument("Title", "June 2026", List.of());

        assertThrows(IllegalStateException.class,
                () -> writer.write(report, "monthly-report"));
    }
}
