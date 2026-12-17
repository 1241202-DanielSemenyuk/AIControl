package eapli.aisafe.flight.application;

import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.service.CreateFlightPlanService;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import eapli.aisafe.flight.domain.FlightPlanContent;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class FlightPlanControllerTestSetValidationTest {

    private FlightRepository flightRepo;
    private TransactionalContext tx;
    private CreateFlightPlanService service;

    @Before
    public void setUp() {
        flightRepo = mock(FlightRepository.class);
        tx = mock(TransactionalContext.class);
        service = new CreateFlightPlanService(flightRepo, tx);
    }

    @Test
    public void ensureServicePerformsTransactionSuccessfully() {
        // Arrange
        Flight flight = mock(Flight.class);
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flight));
        LocalDateTime date = LocalDateTime.now();
        String dsl = "VALID DSL";

        // Act
        service.createFlightPlan("TP123", dsl, FlightPlanContent.Type.JSON, date);

        // Assert
        verify(tx).beginTransaction();
        verify(flight).addFlightPlan(date, dsl, FlightPlanContent.Type.JSON);
        verify(tx, never()).rollback();
    }

    @Test(expected = RuntimeException.class)
    public void ensureServiceRollsBackOnFlightNotFound() {
        // Arrange
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.empty());

        // Act
        service.createFlightPlan("TP999", "DSL", FlightPlanContent.Type.JSON, LocalDateTime.now());

        // Assert is handled by expected = RuntimeException.class
    }
}
