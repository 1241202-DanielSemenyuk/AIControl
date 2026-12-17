package eapli.aisafe.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Represents the town/location of an airport, including its country code context.
 */
@EqualsAndHashCode
@Getter
@Embeddable
public class Town implements ValueObject{
    private final String name;
    @Column(name = "country_id", nullable = false)
    private final Long countryId;

    // Empty constructor required by JPA ORM
    protected Town() {
        this.name = null;
        this.countryId = null;
    }

    public Town(final String name, final Long countryId) {
        // 1. Validate if the name is null or empty
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Town name cannot be null or empty.");
        }

        if (countryId == null) {
            throw new IllegalArgumentException("Town country id cannot be null.");
        }

        this.name = name;
        this.countryId = countryId;
    }

    public String name() {
        return this.name;
    }

    public Long countryId() {
        return this.countryId;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
