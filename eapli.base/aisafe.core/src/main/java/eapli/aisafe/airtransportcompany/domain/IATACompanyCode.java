package eapli.aisafe.airtransportcompany.domain;

import eapli.aisafe.airportmanagement.domain.IATAAirportCode;
import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Embeddable
@EqualsAndHashCode
@Getter
public class IATACompanyCode implements ValueObject {
    private final String code;

    protected IATACompanyCode(){ this.code = null; }

    public IATACompanyCode(final String code) {
        // Ensure the input is neither null nor blank.
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("IATA code cannot be null or empty.");
        }

        // IATA standards strictly require a 2-letter format.
        if (code.length() != 2) {
            throw new IllegalArgumentException("IATA code must have exactly 2 characters.");
        }

        // Validate that the input contains only alphabetic characters.
        if (!code.matches("^[a-zA-Z]+$")) {
            throw new IllegalArgumentException("IATA code must contain only letters.");
        }

        // Normalize to uppercase by convention for domain consistency.
        this.code = code.toUpperCase();
    }

    public String code() {return this.code;}

    @Override
    public String toString() {return this.code;}
}
