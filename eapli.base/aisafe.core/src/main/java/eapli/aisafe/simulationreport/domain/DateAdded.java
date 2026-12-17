package eapli.aisafe.simulationreport.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class DateAdded implements ValueObject, Comparable<DateAdded> {

    private final LocalDate date;

    protected DateAdded() {

        this.date = null;
    }

    public DateAdded(final LocalDate date) {

        Preconditions.nonNull(date, "Register Date cannot be null.");


        if (!date.equals(LocalDate.now())) {
            throw new IllegalArgumentException("Sim report can only be created for today's date.");
        }

        this.date = date;
    }

    public static DateAdded now() {
        return new DateAdded(LocalDate.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DateAdded that = (DateAdded) o;
        return Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }

    @Override
    public String toString() {
        return date.toString();
    }

    public LocalDate date() {
        return this.date;
    }

    @Override
    public int compareTo(DateAdded o) {
        return this.date.compareTo(o.date);
    }
}