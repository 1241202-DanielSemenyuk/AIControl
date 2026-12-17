package eapli.aisafe.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import jakarta.persistence.Embeddable;

@Embeddable
@EqualsAndHashCode
@Getter
public class AirportName implements ValueObject {
    private final String name;

    // Empty constructor required by JPA ORM
    protected AirportName() {
        this.name = null;
    }
    public AirportName(final String name) {
        // 1. Validate if the name is null or empty
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Airport name cannot be null or empty.");
        }

        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
