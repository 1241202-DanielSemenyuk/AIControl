package eapli.aisafe.enginemodelmanagement.domain;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.ITUCode;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the EngineModel aggregate root.
 * <p>
 * Tests follow the AAA (Arrange-Act-Assert) pattern and validate:
 * - Correct instantiation of EngineModel entities
 * - Validation of required fields
 * - Proper identity and equality semantics
 * - Reference integrity with Manufacturer aggregate
 */
public class EngineModelTest {

    private static final String VALID_ENGINE_MODEL_NAME = "Trent XWB";
    private static final EngineMotorizationType VALID_MOTORIZATION_TYPE = EngineMotorizationType.TURBOFAN;
    private static final double VALID_POWER = 430000;
    private static final double VALID_EFFICIENCY = 0.78;
    private static final FuelSpecification VALID_FUEL = new FuelSpecification("JET A-1", 0.804, 43.15);

    @Test
    public void ensureEngineModelCanBeCreated() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);

        // Act
        final EngineModel subject = EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer,
                VALID_MOTORIZATION_TYPE, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);

        // Assert
        assertNotNull(subject);
        assertEquals(VALID_ENGINE_MODEL_NAME, subject.name().toString());
        assertEquals(manufacturer, subject.manufacturer());
        assertEquals("TURBOFAN", subject.motorization().toString());
        assertEquals(VALID_FUEL, subject.fuelSpecification());
        assertEquals("430000.0", subject.power().toString());
        assertEquals("0.78", subject.efficiency().toString());
    }

    @Test(expected = NullPointerException.class)
    public void ensureEngineModelRejectsNullManufacturer() {
        // Arrange & Act
        EngineModel.create(VALID_ENGINE_MODEL_NAME, null, VALID_MOTORIZATION_TYPE, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEngineModelRejectsNullMotorizationType() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);

        // Act
        EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer, null, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);
    }

    @Test(expected = NullPointerException.class)
    public void ensureEngineModelRejectsNullFuel() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);

        // Act
        EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer, VALID_MOTORIZATION_TYPE, VALID_POWER, null, VALID_EFFICIENCY);
    }

    @Test
    public void ensureEngineModelSameAsSelf() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);
        final EngineModel subject = EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer,
                VALID_MOTORIZATION_TYPE, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);

        // Act & Assert
        assertTrue(subject.sameAs(subject));
    }

    @Test
    public void ensureTransientEngineModelsAreNotSameAsDifferentObject() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);
        final EngineModel first = EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer,
                VALID_MOTORIZATION_TYPE, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);
        final EngineModel second = EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer,
                VALID_MOTORIZATION_TYPE, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);

        // Act & Assert
        assertFalse(first.sameAs(second));
    }

    @Test
    public void ensureTransientEngineModelDoesNotHaveIdentity() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);
        final EngineModel subject = EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer,
                VALID_MOTORIZATION_TYPE, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);

        // Act & Assert
        assertNull(subject.identity());
    }

    @Test
    public void ensureEngineModelWithPersistedIdentityIsSameAsAnotherWithSameIdentity() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);
        final EngineModel first = createEngineModelWithIdentity(1L, manufacturer);
        final EngineModel second = createEngineModelWithIdentity(1L, manufacturer);

        // Act & Assert
        assertTrue(first.sameAs(second));
    }

    @Test
    public void ensureEngineModelWithDifferentPersistedIdentitiesAreNotSame() {
        // Arrange
        final Manufacturer manufacturer = createManufacturerWithIdentity(1L);
        final EngineModel first = createEngineModelWithIdentity(1L, manufacturer);
        final EngineModel second = createEngineModelWithIdentity(2L, manufacturer);

        // Act & Assert
        assertFalse(first.sameAs(second));
    }

    /**
     * Helper method to create a Manufacturer with a persisted identity.
     * Uses reflection to simulate database persistence.
     *
     * @param id the identity to assign
     * @return Manufacturer instance with the specified identity
     */
    private Manufacturer createManufacturerWithIdentity(final Long id) {
        try {
            final Country country = Country.create(new ITUCode("PT"), "Portugal");
            final Field countryPkField = Country.class.getDeclaredField("pk");
            countryPkField.setAccessible(true);
            countryPkField.set(country, 1L);

            final Manufacturer manufacturer = Manufacturer.create("Rolls-Royce", country);
            final Field idField = Manufacturer.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(manufacturer, id);
            return manufacturer;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Helper method to create an EngineModel with a persisted identity.
     * Uses reflection to simulate database persistence.
     *
     * @param id the identity to assign
     * @param manufacturer the manufacturer to associate
     * @return EngineModel instance with the specified identity
     */
    private EngineModel createEngineModelWithIdentity(final Long id, final Manufacturer manufacturer) {
        try {
            final EngineModel engineModel = EngineModel.create(VALID_ENGINE_MODEL_NAME, manufacturer,
                    VALID_MOTORIZATION_TYPE, VALID_POWER, VALID_FUEL, VALID_EFFICIENCY);
            final Field idField = EngineModel.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(engineModel, id);
            return engineModel;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
