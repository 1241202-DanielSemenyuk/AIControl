package eapli.aisafe.manufacturermanagement.domain;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.CountryName;
import eapli.aisafe.countrymanagement.domain.ITUCode;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Manufacturer aggregate root.
 * <p>
 * Tests follow the AAA (Arrange-Act-Assert) pattern and validate:
 * - Correct instantiation of Manufacturer entities
 * - Validation of required fields
 * - Proper identity and equality semantics
 */
public class ManufacturerTest {

    private static final String VALID_MANUFACTURER_NAME = "Rolls-Royce";

    @Test
    public void ensureManufacturerCanBeCreated() {
        // Arrange
        final Country country = createCountryWithIdentity(1L);

        // Act
        final Manufacturer subject = Manufacturer.create(VALID_MANUFACTURER_NAME, country);

        // Assert
        assertNotNull(subject);
        assertEquals(VALID_MANUFACTURER_NAME, subject.name().toString());
        assertEquals(country, subject.country());
        assertNull(subject.identity());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureManufacturerRejectsNullNameObject() {
        // Arrange
        final Country country = createCountryWithIdentity(1L);

        // Act
        Manufacturer.create(null, country);
    }

    @Test(expected = NullPointerException.class)
    public void ensureManufacturerRejectsNullCountry() {
        // Arrange & Act
        Manufacturer.create(VALID_MANUFACTURER_NAME, null);
    }

    @Test
    public void ensureManufacturerSameAsSelf() {
        // Arrange
        final Country country = createCountryWithIdentity(1L);
        final Manufacturer subject = Manufacturer.create(VALID_MANUFACTURER_NAME, country);

        // Act & Assert
        assertTrue(subject.sameAs(subject));
    }

    @Test
    public void ensureTransientManufacturersAreNotSameAsDifferentObject() {
        // Arrange
        final Country country = createCountryWithIdentity(1L);
        final Manufacturer first = Manufacturer.create(VALID_MANUFACTURER_NAME, country);
        final Manufacturer second = Manufacturer.create(VALID_MANUFACTURER_NAME, country);

        // Act & Assert
        assertFalse(first.sameAs(second));
    }

    @Test
    public void ensureTransientManufacturerDoesNotHaveIdentity() {
        // Arrange
        final Country country = createCountryWithIdentity(1L);
        final Manufacturer subject = Manufacturer.create(VALID_MANUFACTURER_NAME, country);

        // Act & Assert
        assertNull(subject.identity());
    }

    @Test
    public void ensureManufacturerWithPersistedIdentityIsSameAsAnotherWithSameIdentity() {
        // Arrange
        final Country country = createCountryWithIdentity(1L);
        final Manufacturer first = createManufacturerWithIdentity(1L, country);
        final Manufacturer second = createManufacturerWithIdentity(1L, country);

        // Act & Assert
        assertTrue(first.sameAs(second));
    }

    @Test
    public void ensureManufacturerWithDifferentPersistedIdentitiesAreNotSame() {
        // Arrange
        final Country country = createCountryWithIdentity(1L);
        final Manufacturer first = createManufacturerWithIdentity(1L, country);
        final Manufacturer second = createManufacturerWithIdentity(2L, country);

        // Act & Assert
        assertFalse(first.sameAs(second));
    }

    /**
     * Helper method to create a Country with a persisted identity.
     * Uses reflection to simulate database persistence.
     *
     * @param pk the identity to assign
     * @return Country instance with the specified identity
     */
    private Country createCountryWithIdentity(final Long pk) {
        try {
            final Country country = Country.create(new ITUCode("PT"), "Portugal");
            final Field pkField = Country.class.getDeclaredField("pk");
            pkField.setAccessible(true);
            pkField.set(country, pk);
            return country;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Helper method to create a Manufacturer with a persisted identity.
     * Uses reflection to simulate database persistence.
     *
     * @param id the identity to assign
     * @param country the country to associate
     * @return Manufacturer instance with the specified identity
     */
    private Manufacturer createManufacturerWithIdentity(final Long id, final Country country) {
        try {
            final Manufacturer manufacturer = Manufacturer.create(VALID_MANUFACTURER_NAME, country);
            final Field idField = Manufacturer.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(manufacturer, id);
            return manufacturer;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}


