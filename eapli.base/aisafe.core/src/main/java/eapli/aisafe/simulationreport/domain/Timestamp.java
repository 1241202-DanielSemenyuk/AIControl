package eapli.aisafe.simulationreport.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Embeddable
public class Timestamp implements ValueObject, Comparable<Timestamp> {

    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile("^\\(t=(\\d+)\\) @ (\\d{2}:\\d{2})$");

    @Column(name = "simulation_timestamp")
    private final String value;

    protected Timestamp() {
        this.value = null;
    }

    public Timestamp(final String timestamp) {
        Preconditions.nonNull(timestamp, "Timestamp string cannot be null.");

        Matcher matcher = TIMESTAMP_PATTERN.matcher(timestamp.trim());
        Preconditions.ensure(matcher.matches(),
                "Invalid timestamp format. Expected format: (t=X) @ HH:MM");

        this.value = timestamp.trim();
    }

    public static Timestamp valueOf(final String timestamp) {
        return new Timestamp(timestamp);
    }

    public Long elapsedSeconds() {
        Matcher matcher = TIMESTAMP_PATTERN.matcher(this.value);
        if (matcher.find()) {
            return Long.parseLong(matcher.group(1));
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Timestamp)) return false;
        Timestamp that = (Timestamp) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public int compareTo(Timestamp o) {
        return this.elapsedSeconds().compareTo(o.elapsedSeconds());
    }

    public String value() {
        return this.value;
    }
}