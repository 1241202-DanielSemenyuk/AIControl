package eapli.aisafe.userprofilemanagement.domain.valueobjects;

import java.time.LocalDate;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

/**
 * Value object representing a user's security clearance expiration date.
 */
@Embeddable
public class SecurityClearanceDate implements ValueObject {

    private static final long serialVersionUID = 1L;

    private LocalDate expiresOn;

    protected SecurityClearanceDate() {
        // for ORM
    }

    public SecurityClearanceDate(final LocalDate expiresOn) {
        // Keep the business rule local to this value object.
        if (expiresOn == null) {
            throw new IllegalArgumentException("Security clearance date cannot be null");
        }
        if (expiresOn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Security clearance date cannot be in the past");
        }

        this.expiresOn = expiresOn;
    }

    public LocalDate value() {
        return this.expiresOn;
    }

    @Override
    public String toString() {
        return this.expiresOn.toString();
    }
}
