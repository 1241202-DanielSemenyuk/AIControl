package eapli.aisafe.aircraft.domain.services;

import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.aircraft.domain.service.AircraftRegistrationService;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AircraftRegistrationServiceTest {

    private AircraftRepository repo;
    private AircraftRegistrationService service;

    @BeforeEach
    void setUp() {
        this.repo = mock(AircraftRepository.class);
        this.service = new AircraftRegistrationService(repo);
    }

    @Test
    void ensureServiceRejectsDuplicateRegistration() {
        // Arrange: Simulamos que a matrícula "CS-TPA" já existe na base de dados
        String registrationStr = "CS-TPA";
        AircraftRegistration registrationVO = new AircraftRegistration(registrationStr);

        // Uso de eq() para garantir correspondência do Value Object no Mock
        when(repo.containsOfIdentity(eq(registrationVO))).thenReturn(true);

        // Act & Assert: O serviço deve impedir o registo lançando exceção (AC3)
        // Passamos 9 parâmetros (incluindo os 3 inteiros para as classes de cabine)
        assertThrows(IllegalArgumentException.class, () -> {
            service.registerAircraft(registrationStr, null, null, null, null, 0, 0, 0, null);
        });
    }
}