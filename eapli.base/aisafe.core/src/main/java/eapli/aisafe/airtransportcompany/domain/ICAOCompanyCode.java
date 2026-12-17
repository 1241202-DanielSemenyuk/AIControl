package eapli.aisafe.airtransportcompany.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Embeddable
@EqualsAndHashCode
@Getter
public class ICAOCompanyCode implements ValueObject {
    private final String code;

    protected ICAOCompanyCode() {this.code = null;}

    public ICAOCompanyCode(final String code) {
        // 1. Empty & null
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("ICAO code cannot be null or empty.");
        }

        // 2. ICAO Company Code can either be 2 or 3 characters long
        if (code.length() <= 1 || code.length() > 3 ) {
            throw new IllegalArgumentException("ICAO code must have between 2 to 3 characters.");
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
