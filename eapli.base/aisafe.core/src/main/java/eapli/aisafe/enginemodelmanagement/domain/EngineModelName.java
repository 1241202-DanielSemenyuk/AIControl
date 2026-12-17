package eapli.aisafe.enginemodelmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.aisafe.util.TextNormalizer;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value Object representing an engine model's name.
 * <p>
 * Ensures consistency by trimming whitespace. Comparison is case-insensitive.
 */
@Embeddable
public class EngineModelName implements ValueObject {
    @Column(nullable = false)
    private final String name;

    protected EngineModelName() {
        this.name = null;
    }

    /**
     * Constructs a new EngineModelName.
     *
     * @param name the name of the engine model.
     * @throws IllegalArgumentException if the name is null or blank.
     */
    public EngineModelName(final String name) {
        if (TextNormalizer.trim(name) == null || TextNormalizer.trim(name).isEmpty()) {
            throw new IllegalArgumentException("Engine model name cannot be null or empty.");
        }
        this.name = TextNormalizer.trim(name);
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof EngineModelName that)) {
            return false;
        }
        return Objects.equals(TextNormalizer.lowerTrim(name), TextNormalizer.lowerTrim(that.name));
    }

    @Override
    public int hashCode() {
        return Objects.hash(TextNormalizer.lowerTrim(name));
    }

    /**
     * Returns the string representation of the engine model name.
     *
     * @return the name.
     */
    @Override
    public String toString() {
        return this.name;
    }
}
