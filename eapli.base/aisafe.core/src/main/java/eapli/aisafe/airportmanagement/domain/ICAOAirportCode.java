package eapli.aisafe.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import jakarta.persistence.Embeddable;

@Embeddable
@EqualsAndHashCode
@Getter
public class ICAOAirportCode implements ValueObject{
    private final String code;

    protected ICAOAirportCode() {
        this.code = null;
    }
    public ICAOAirportCode(final String code) {
        // 1. Empty & null
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("ICAO code cannot be null or empty.");
        }

        // 2. exact 4-letter size
        if (code.length() != 4) {
            throw new IllegalArgumentException("ICAO code must have exactly 4 characters.");
        }

        // 3. content check
        if (!code.matches("^[a-zA-Z]+$")) {
            throw new IllegalArgumentException("ICAO code must contain only letters.");
        }

        // Normalize to uppercase for consistency.
        this.code = code.toUpperCase();
    }

    public String code() {
        return this.code;
    }

    @Override
    public String toString() {
        return this.code;
    }
}
