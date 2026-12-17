package eapli.aisafe.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import jakarta.persistence.Embeddable;

@Embeddable
@EqualsAndHashCode
public class IATAAirportCode implements ValueObject {
    private final String code;

    // Required by ORM for persistence.
    protected IATAAirportCode() {
        this.code = null;
    }

    public IATAAirportCode(final String code) {
        // Ensure the input is neither null nor blank.
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("IATA code cannot be null or empty.");
        }

        // IATA standards strictly require a 3-letter format.
        if (code.length() != 3) {
            throw new IllegalArgumentException("IATA code must have exactly 3 characters.");
        }

        // Validate that the input contains only alphabetic characters.
        if (!code.matches("^[a-zA-Z]+$")) {
            throw new IllegalArgumentException("IATA code must contain only letters.");
        }

        // Normalize to uppercase by convention for domain consistency.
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