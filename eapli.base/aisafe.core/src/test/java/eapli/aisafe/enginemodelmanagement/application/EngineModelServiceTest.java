package eapli.aisafe.enginemodelmanagement.application;

import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineModelName;
import eapli.aisafe.enginemodelmanagement.domain.EngineMotorizationType;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EngineModelServiceTest {

    private EngineModelRepository engineModelRepository;
    private ManufacturerRepository manufacturerRepository;
    private TransactionalContext tx;
    private EngineModelService service;

    @Before
    public void setUp() {
        // Arrange
        engineModelRepository = mock(EngineModelRepository.class);
        manufacturerRepository = mock(ManufacturerRepository.class);
        tx = mock(TransactionalContext.class);
        service = new EngineModelService(engineModelRepository, manufacturerRepository, tx);
    }

    @Test
    public void ensureEngineModelIsCreated() {
        // Arrange
        final Manufacturer manufacturer = mock(Manufacturer.class);
        when(manufacturer.identity()).thenReturn(1L);
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.of(manufacturer));
        when(engineModelRepository.findByNameAndManufacturer(any(EngineModelName.class), any())).thenReturn(Optional.empty());
        when(engineModelRepository.save(any(EngineModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final EngineModel subject = service.createEngineModel("Trent XWB", manufacturer(), EngineMotorizationType.TURBOFAN,
                430000, "JET A-1", 0.78);

        // Assert
        assertNotNull(subject);
        assertEquals("Trent XWB", subject.name().toString());
        assertEquals(manufacturer, subject.manufacturer());
        assertEquals("JET A-1", subject.fuelSpecification().name());
        verify(tx).beginTransaction();
        verify(tx).commit();
        verify(tx).close();
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEngineModelRejectsUnknownManufacturer() {
        // Arrange
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.empty());

        // Act
        try {
            service.createEngineModel("Trent XWB", manufacturer(), EngineMotorizationType.TURBOFAN, 430000, "JET A-1", 0.78);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx).close();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEngineModelRejectsUnknownFuel() {
        // Arrange
        final Manufacturer manufacturer = mock(Manufacturer.class);
        when(manufacturer.identity()).thenReturn(1L);
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.of(manufacturer));

        // Act
        try {
            service.createEngineModel("Trent XWB", manufacturer(), EngineMotorizationType.TURBOFAN, 430000, "UNKNOWN", 0.78);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx).close();
        }
    }

    @Test(expected = IllegalStateException.class)
    public void ensureEngineModelRejectsDuplicateBusinessIdentity() {
        // Arrange
        final Manufacturer manufacturer = mock(Manufacturer.class);
        final EngineModel existing = mock(EngineModel.class);
        when(manufacturer.identity()).thenReturn(1L);
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.of(manufacturer));
        when(engineModelRepository.findByNameAndManufacturer(any(EngineModelName.class), any())).thenReturn(Optional.of(existing));

        // Act
        try {
            service.createEngineModel("Trent XWB", manufacturer(), EngineMotorizationType.TURBOFAN, 430000, "JET A-1", 0.78);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
        }
    }

    @Test(expected = RuntimeException.class)
    public void ensureEngineModelRollsBackWhenSaveFails() {
        // Arrange
        final Manufacturer manufacturer = mock(Manufacturer.class);
        when(manufacturer.identity()).thenReturn(1L);
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.of(manufacturer));
        when(engineModelRepository.findByNameAndManufacturer(any(EngineModelName.class), any())).thenReturn(Optional.empty());
        when(engineModelRepository.save(any(EngineModel.class))).thenThrow(new RuntimeException("Simulated concurrent save failure"));

        // Act
        try {
            service.createEngineModel("Trent XWB", manufacturer(), EngineMotorizationType.TURBOFAN, 430000, "JET A-1", 0.78);
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
        }
    }

    private static ManufacturerName manufacturerName() {
        return new ManufacturerName("Rolls-Royce");
    }

    private static String manufacturer(){
        return "Rolls-Royce";
    }
}
