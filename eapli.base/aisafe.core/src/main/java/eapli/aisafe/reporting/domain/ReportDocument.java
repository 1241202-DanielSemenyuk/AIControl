package eapli.aisafe.reporting.domain;

import java.util.List;
import java.util.Objects;

public record ReportDocument(String title, String period, List<ReportSection> sections) {

    public ReportDocument {
        Objects.requireNonNull(title, "Report title cannot be null.");
        Objects.requireNonNull(period, "Report period cannot be null.");
        Objects.requireNonNull(sections, "Report sections cannot be null.");
        if (title.isBlank()) {
            throw new IllegalArgumentException("Report title cannot be blank.");
        }
        if (period.isBlank()) {
            throw new IllegalArgumentException("Report period cannot be blank.");
        }
        sections = List.copyOf(sections);
    }
}
