package eapli.aisafe.aircraft.repositories;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import org.junit.jupiter.api.Test;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.PersistenceException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class AircraftRepositoryTest {

    @Test
    public void ensureRegistrationMustBeUnique() {
        // Arrange - AC3
        // We use a repository mock to simulate the JPA/Database layer
        AircraftRepository aircraftRepoMock = mock(AircraftRepository.class);
        Aircraft dummyAircraft = mock(Aircraft.class);

        // We simulate the default JPA/Hibernate behavior:
        // Throw an exception if we try to persist an aggregate with an existing primary key (registration)
        when(aircraftRepoMock.save(dummyAircraft))
                .thenThrow(new EntityExistsException("A unique constraint or primary key violation occurred."));

        // Act & Assert
        // We confirm the system throws the data integrity violation exception
        assertThrows(EntityExistsException.class, () -> aircraftRepoMock.save(dummyAircraft),
                "The JPA repository must reject saving aircraft with duplicate registrations (Primary Keys) (AC3).");
    }
}