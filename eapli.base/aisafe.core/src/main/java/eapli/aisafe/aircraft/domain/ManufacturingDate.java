package eapli.aisafe.aircraft.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class ManufacturingDate implements ValueObject, Comparable<ManufacturingDate> {

    private static final long serialVersionUID = 1L;

    private final LocalDate date;

    protected ManufacturingDate() {
        // Empty constructor strictly required for the ORM (JPA)
        this.date = null;
    }

    public ManufacturingDate(final LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Manufacturing date cannot be null.");
        }
        // Business rule (AC7): the date cannot be in the future
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Manufacturing date cannot be in the future.");
        }

        this.date = date;
    }

    public LocalDate date() {
        return this.date;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof ManufacturingDate)) return false;
        final ManufacturingDate that = (ManufacturingDate) o;
        return Objects.equals(this.date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }

    @Override
    public String toString() {
        return this.date.toString();
    }

    @Override
    public int compareTo(final ManufacturingDate other) {
        return this.date.compareTo(other.date);
    }
}