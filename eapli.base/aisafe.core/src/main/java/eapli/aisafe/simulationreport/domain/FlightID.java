package eapli.aisafe.simulationreport.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class FlightID implements ValueObject, Comparable<FlightID> {

    @Column(name = "flight_id")
    private final Long id;

    protected FlightID() {
        this.id = null;
    }

    public FlightID(final Long id) {
        Preconditions.nonNull(id, "Flight ID cannot be null.");
        Preconditions.ensure(id > 0, "Flight ID must be a positive number.");
        this.id = id;
    }

    public static FlightID valueOf(final Long id) {
        return new FlightID(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FlightID)) return false;
        FlightID flightID = (FlightID) o;
        return Objects.equals(id, flightID.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }

    @Override
    public int compareTo(FlightID o) {
        return this.id.compareTo(o.id);
    }

    public Long flightID() {
        return id;
    }
}