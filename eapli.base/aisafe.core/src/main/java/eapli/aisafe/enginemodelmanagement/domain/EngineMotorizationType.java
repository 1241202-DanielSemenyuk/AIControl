package eapli.aisafe.enginemodelmanagement.domain;

import eapli.aisafe.util.TextNormalizer;

/**
 * Enumeration of supported engine motorization types.
 */
public enum EngineMotorizationType {
    TURBOFAN("TURBOFAN"),
    TURBOPROP("TURBOPROP"),
    TURBOJET("TURBOJET"),
    RAM_JET("RAM JET"),
    ELECTRIC_PROPELLER("ELECTRIC PROPELLER");

    private final String displayName;

    EngineMotorizationType(final String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable display name of the motorization type.
     *
     * @return the display name.
     */
    public String displayName() {
        return displayName;
    }

    /**
     * Factory method to resolve an enum constant from a string value.
     *
     * @param raw the raw string value.
     * @return the corresponding motorization type.
     * @throws IllegalArgumentException if the value is null, empty or unsupported.
     */
    public static EngineMotorizationType from(final String raw) {
        final String normalized = TextNormalizer.trim(raw);
        if (normalized == null || normalized.isEmpty()) {
            throw new IllegalArgumentException("Engine motorization type cannot be null or empty.");
        }
        final String key = normalized.toUpperCase().replace(' ', '_');
        try {
            return EngineMotorizationType.valueOf(key);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported engine motorization type: " + raw);
        }
    }
}
