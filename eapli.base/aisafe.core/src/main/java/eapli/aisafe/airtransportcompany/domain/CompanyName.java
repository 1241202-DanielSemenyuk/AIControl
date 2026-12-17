package eapli.aisafe.airtransportcompany.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

@Embeddable
@EqualsAndHashCode
public class CompanyName implements ValueObject {
    private final String name;

    protected CompanyName() {this.name = null;}

    public CompanyName(final String name) {
        if ( name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Company Name cannot be null or empty.");
        }

        if(!name.matches("^[\\p{L} ]+$")){ //regex to accept ponctuation
            throw new IllegalArgumentException("Company Name must contain only letters.");
        }

        String trimmed = name.trim();

        this.name = trimmed.substring(0, 1).toUpperCase() +
                trimmed.substring(1).toLowerCase();
    }
    @Override
    public String toString() {
        return this.name;
    }
}
