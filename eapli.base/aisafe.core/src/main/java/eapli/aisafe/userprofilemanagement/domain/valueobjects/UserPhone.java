package eapli.aisafe.userprofilemanagement.domain.valueobjects;

import java.util.regex.Pattern;

import eapli.aisafe.util.TextNormalizer;
import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

/**
 * Value object responsible for keeping user phone validation close to the model.
 */
@Embeddable
public class UserPhone implements ValueObject {

    private static final long serialVersionUID = 1L;
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{7,15}$");

    private String phoneNumber;

    protected UserPhone() {
        // for ORM
    }

    public UserPhone(final String phoneNumber) {
        // Validate here so every profile is always created with valid phone semantics.
        final String normalizedPhone = TextNormalizer.trim(phoneNumber);
        if (normalizedPhone == null || normalizedPhone.isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty");
        }
        if (!PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            throw new IllegalArgumentException("Phone number must contain 7 to 15 digits and optional '+' prefix");
        }

        this.phoneNumber = normalizedPhone;
    }

    public String value() {
        return this.phoneNumber;
    }

    @Override
    public String toString() {
        return this.phoneNumber;
    }
}
