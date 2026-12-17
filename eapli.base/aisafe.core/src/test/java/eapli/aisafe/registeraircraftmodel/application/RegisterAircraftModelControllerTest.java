package eapli.aisafe.registeraircraftmodel.application;

import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.registeraircraftmodel.DTO.EngineModelDTO;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import eapli.aisafe.registeraircraftmodel.DTO.PhysicsDTO;
import eapli.aisafe.registeraircraftmodel.DTO.WeightCharacteristicsDTO;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RegisterAircraftModelControllerTest {

    private AuthorizationService authz;
    private EngineModelRepository emRepo;
    private ManufacturerRepository mRepo;
    private AirCraftModelRepository amRepo;
    private TransactionalContext tx;
    private RegisterAircraftModelController subject;

    @Before
    public void setUp() {
        authz = mock(AuthorizationService.class);
        emRepo = mock(EngineModelRepository.class);
        mRepo = mock(ManufacturerRepository.class);
        amRepo = mock(AirCraftModelRepository.class);
        tx = mock(TransactionalContext.class);

        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.engineModels(tx)).thenReturn(emRepo);
        when(repoFactory.manufacturers(tx)).thenReturn(mRepo);
        when(repoFactory.aircraftModels(tx)).thenReturn(amRepo);

        subject = new RegisterAircraftModelController(authz, repoFactory);
    }

    @Test
    public void ensureCannotCreateIfModelNameAndManufacturerPairAlreadyExists() {
        // Arrange
        final ManufacturerDTO manufacturerDTO = new ManufacturerDTO(1L, "Airbus", "33");
        when(amRepo.isUniqueCombination("A320neo", "Airbus")).thenReturn(false);

        // Act & Assert
        try {
            subject.createAircraftModel(List.of(new EngineModelDTO(10L, 1L, "LEAP-1A", "TURBOFAN")), manufacturerDTO,
                    validPhysics(), validWeight(), "A320neo", "Commercial");
            fail("Should throw IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            verify(tx, never()).beginTransaction();
            verify(amRepo, never()).save(any(AircraftModel.class));
        }
    }

//    @Test
//    public void ensureCannotRegisterWithoutAtLeastOneCertifiedEngine() {
//        // Arrange
//        final ManufacturerDTO manufacturerDTO = new ManufacturerDTO(1L, "Airbus", "33");
//        when(amRepo.isUniqueCombination("A320neo", "Airbus")).thenReturn(true);
//        when(mRepo.ofIdentity(1L)).thenReturn(Optional.of(mock(Manufacturer.class)));
//
//        // Act & Assert
//        try {
//            subject.createAircraftModel(List.of(), manufacturerDTO, validPhysics(), validWeight(), "A320neo", "Commercial");
//            fail("Should throw IllegalArgumentException");
//        } catch (final IllegalArgumentException e) {
//            verify(tx).beginTransaction();
//            verify(tx).rollback();
//            verify(tx).close();
//            verify(amRepo, never()).save(any(AircraftModel.class));
//        }
//    }

    @Test
    public void ensureControllerHandlesDomainValidationErrors() {
        // Arrange
        final ManufacturerDTO manufacturerDTO = new ManufacturerDTO(1L, "Airbus", "33");
        final EngineModelDTO engineModelDTO = new EngineModelDTO(10L, 1L, "LEAP-1A", "TURBOFAN");

        when(amRepo.isUniqueCombination("A320neo", "Airbus")).thenReturn(true);
        when(mRepo.ofIdentity(1L)).thenReturn(Optional.of(mock(Manufacturer.class)));
        when(emRepo.ofIdentity(10L)).thenReturn(Optional.of(mock(EngineModel.class)));

        // Act & Assert
        try {
            subject.createAircraftModel(List.of(engineModelDTO), manufacturerDTO,
                    new PhysicsDTO(-1, 79000, 62000, 23800, 200), validWeight(), "A320neo", "Commercial");
            fail("Should throw IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            verify(tx).beginTransaction();
            verify(tx).rollback();
            verify(tx).close();
            verify(amRepo, never()).save(any(AircraftModel.class));
        }
    }

    @Test
    public void ensureAircraftModelIsSavedSuccessfully() {
        // Arrange
        final ManufacturerDTO manufacturerDTO = new ManufacturerDTO(1L, "Airbus", "33");
        final EngineModelDTO engineModelDTO = new EngineModelDTO(10L, 1L, "LEAP-1A", "TURBOFAN");

        when(amRepo.isUniqueCombination("A320neo", "Airbus")).thenReturn(true);
        when(mRepo.ofIdentity(1L)).thenReturn(Optional.of(mock(Manufacturer.class)));
        when(emRepo.ofIdentity(10L)).thenReturn(Optional.of(mock(EngineModel.class)));
        when(amRepo.save(any(AircraftModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final boolean result = subject.createAircraftModel(List.of(engineModelDTO), manufacturerDTO,
                validPhysics(), validWeight(), "A320neo", "Commercial");

        // Assert
        assertTrue(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(any(), any());
        verify(tx).beginTransaction();
        verify(amRepo).save(any(AircraftModel.class));
        verify(tx).commit();
        verify(tx).close();
    }

    private PhysicsDTO validPhysics() {
        return new PhysicsDTO(41000, 79000, 62000, 23800, 200);
    }

    private WeightCharacteristicsDTO validWeight() {
        return new WeightCharacteristicsDTO(0.03, 1.2, 120, 9.5, 12000, 820, "TurboFan");
    }
}

