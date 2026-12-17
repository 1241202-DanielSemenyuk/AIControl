package eapli.aisafe.manufacturermanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.aisafe.util.TextNormalizer;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value Object representing a manufacturer's name.
 * <p>
 * Ensures consistency by trimming whitespace. Comparison is case-insensitive.
 */
@Embeddable
public class ManufacturerName implements ValueObject {
    @Column(nullable = false)
    private final String name;

    protected ManufacturerName() {
        this.name = null;
    }

    /**
     * Constructs a new ManufacturerName.
     *
     * @param name the name of the manufacturer.
     * @throws IllegalArgumentException if the name is null or blank.
     */
    public ManufacturerName(final String name) {
        if (TextNormalizer.trim(name) == null || TextNormalizer.trim(name).isEmpty()) {
            throw new IllegalArgumentException("Manufacturer name cannot be null or empty.");
        }
        this.name = TextNormalizer.trim(name);
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ManufacturerName that)) {
            return false;
        }
        return Objects.equals(TextNormalizer.lowerTrim(name), TextNormalizer.lowerTrim(that.name));
    }

    @Override
    public int hashCode() {
        return Objects.hash(TextNormalizer.lowerTrim(name));
    }

    /**
     * Returns the string representation of the manufacturer name.
     *
     * @return the name.
     */
    @Override
    public String toString() {
        return this.name;
    }
}
