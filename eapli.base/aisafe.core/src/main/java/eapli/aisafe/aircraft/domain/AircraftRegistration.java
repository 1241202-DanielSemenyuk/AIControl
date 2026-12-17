package eapli.aisafe.aircraft.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class AircraftRegistration implements ValueObject, Comparable<AircraftRegistration> {

    private static final long serialVersionUID = 1L;

    private final String registrationNumber;

    protected AircraftRegistration() {
        // Empty constructor strictly required for the ORM (JPA)
        this.registrationNumber = null;
    }

    public AircraftRegistration(final String registrationNumber) {
        if (registrationNumber == null || registrationNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Aircraft registration number cannot be null or empty.");
        }

        // Business rule: registration format (e.g., letters/numbers followed by a hyphen and more letters/numbers)
        if (!registrationNumber.matches("^[A-Z0-9]+-[A-Z0-9]+$")) {
            throw new IllegalArgumentException("Invalid aircraft registration format. Expected format: PRE-FIX (e.g., CS-TPA).");
        }

        this.registrationNumber = registrationNumber;
    }

    public String registrationNumber() {
        return this.registrationNumber;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof AircraftRegistration)) return false;
        final AircraftRegistration that = (AircraftRegistration) o;
        return Objects.equals(registrationNumber, that.registrationNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(registrationNumber);
    }

    @Override
    public String toString() {
        return this.registrationNumber;
    }

    @Override
    public int compareTo(final AircraftRegistration other) {
        return this.registrationNumber.compareTo(other.registrationNumber);
    }
}