package eapli.aisafe.flight.domain;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entity representing a Leg inside a FlightPlan.
 * Minimal fields for now: departure/arrival airport codes and fuel info.
 * Extend later with segments, flight-profile, etc.
 */
@Entity
public class Leg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Airport codes (e.g. "OPO", "MAD")
    @Column(name = "departure_code", nullable = false)
    private String departure;

    @Column(name = "arrival_code", nullable = false)
    private String arrival;

    // Fuel information (simple model for now)
    @Column(name = "fuel_quantity")
    private Double fuelQuantity;

    @Column(name = "fuel_unit")
    private String fuelUnit;

    protected Leg() {
        // JPA
    }

    public Leg(final String departure, final String arrival, final Double fuelQuantity, final String fuelUnit) {
        if (departure == null || departure.isBlank()) throw new IllegalArgumentException("Departure cannot be null/empty");
        if (arrival == null || arrival.isBlank()) throw new IllegalArgumentException("Arrival cannot be null/empty");
        this.departure = departure.trim();
        this.arrival = arrival.trim();
        this.fuelQuantity = fuelQuantity;
        this.fuelUnit = fuelUnit;
    }

    public Long id() {
        return id;
    }

    public String departure() {
        return departure;
    }

    public String arrival() {
        return arrival;
    }

    public Double fuelQuantity() {
        return fuelQuantity;
    }

    public String fuelUnit() {
        return fuelUnit;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof Leg)) return false;
        final Leg that = (Leg) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Leg{" +
                "id=" + id +
                ", departure='" + departure + '\'' +
                ", arrival='" + arrival + '\'' +
                ", fuelQuantity=" + fuelQuantity +
                ", fuelUnit='" + fuelUnit + '\'' +
                '}';
    }
}
