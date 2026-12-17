package eapli.aisafe.reporting.domain;

import java.util.List;
import java.util.Objects;

public record ReportSection(String title, List<String> lines) {

    public ReportSection {
        Objects.requireNonNull(title, "Section title cannot be null.");
        Objects.requireNonNull(lines, "Section lines cannot be null.");
        if (title.isBlank()) {
            throw new IllegalArgumentException("Section title cannot be blank.");
        }
        lines = List.copyOf(lines);
    }
}
