package eapli.aisafe.registeraircraftmodel.domain;

import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

public class AircraftModelTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureAircraftModelCannotBeCreatedWithoutManufacturer() {
        // Arrange
        final ModelName modelName = new ModelName("A320neo");
        final ModelType modelType = new ModelType("Commercial");
        final ACMPhysics physics = new ACMPhysics(41000, 79000, 62000, 23800, 200);
        final WeightCharacteristics weight = new WeightCharacteristics(0.03, 1.2, 120, 9.5, 12000, 820, "TurboFan");

        // Act
        new AircraftModel(modelName, null, modelType, 2, physics, weight, List.of(mock(EngineModel.class)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAircraftModelCannotBeCreatedWithoutAtLeastOneEngine() {
        // Arrange
        final ModelName modelName = new ModelName("A320neo");
        final Manufacturer manufacturer = mock(Manufacturer.class);
        final ModelType modelType = new ModelType("Commercial");
        final ACMPhysics physics = new ACMPhysics(41000, 79000, 62000, 23800, 200);
        final WeightCharacteristics weight = new WeightCharacteristics(0.03, 1.2, 120, 9.5, 12000, 820, "TurboFan");

        // Act
        new AircraftModel(modelName, manufacturer, modelType, 2, physics, weight, new ArrayList<>());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAircraftModelCannotBeCreatedWithNonPositiveEngineCount() {
        // Arrange
        final ModelName modelName = new ModelName("A320neo");
        final Manufacturer manufacturer = mock(Manufacturer.class);
        final ModelType modelType = new ModelType("Commercial");
        final ACMPhysics physics = new ACMPhysics(41000, 79000, 62000, 23800, 200);
        final WeightCharacteristics weight = new WeightCharacteristics(0.03, 1.2, 120, 9.5, 12000, 820, "TurboFan");

        // Act
        new AircraftModel(modelName, manufacturer, modelType, 0, physics, weight, List.of(mock(EngineModel.class)));
    }

    @Test
    public void ensureValidAircraftModelIsInstantiated() {
        // Arrange
        final ModelName modelName = new ModelName("A320neo");
        final Manufacturer manufacturer = mock(Manufacturer.class);
        final ModelType modelType = new ModelType("Commercial");
        final ACMPhysics physics = new ACMPhysics(41000, 79000, 62000, 23800, 200);
        final WeightCharacteristics weight = new WeightCharacteristics(0.03, 1.2, 120, 9.5, 12000, 820, "TurboFan");

        // Act
        final AircraftModel subject = new AircraftModel(modelName, manufacturer, modelType, 2, physics, weight,
                List.of(mock(EngineModel.class)));

        // Assert
        assertNotNull(subject);
        assertEquals(modelName, subject.modelName());
        assertEquals(manufacturer, subject.manufacturer());
        assertEquals(modelType, subject.modelType());
        assertEquals(2, subject.numEngines());
        assertEquals(1, subject.engineModelList().size());
        assertEquals(200, subject.maxPassengerCapacity());
    }
}

