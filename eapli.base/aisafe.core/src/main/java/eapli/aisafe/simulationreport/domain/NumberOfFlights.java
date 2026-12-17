package eapli.aisafe.simulationreport.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class NumberOfFlights implements ValueObject, Comparable<NumberOfFlights> {

    @Column(name = "number_of_flights")
    private final Integer value;

    protected NumberOfFlights() {
        this.value = null;
    }

    public NumberOfFlights(final Integer value) {
        Preconditions.nonNull(value, "Number of flights cannot be null.");
        Preconditions.ensure(value >= 0, "Number of flights cannot be negative.");
        this.value = value;
    }

    public static NumberOfFlights valueOf(final Integer value) {
        return new NumberOfFlights(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NumberOfFlights)) return false;
        NumberOfFlights that = (NumberOfFlights) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    public Integer toInt() {
        return value;
    }

    @Override
    public int compareTo(NumberOfFlights o) {
        return this.value.compareTo(o.value);
    }

    public Integer value() {
        return this.value;
    }

    @Override
    public String toString() {
        return this.value.toString();
    }
}