package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class CreateFlightPlanServiceTest {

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
    public void ensureFlightPlanIsCreatedSuccessfully() {
        Flight flight = mock(Flight.class);
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flight));
        LocalDateTime date = LocalDateTime.now();

        service.createFlightPlan("TP123", "CONTENT", FlightPlanContent.Type.JSON, date);

        verify(tx).beginTransaction();
        verify(flight).addFlightPlan(date, "CONTENT", FlightPlanContent.Type.JSON);
        verify(tx, never()).rollback();
    }

    @Test(expected = RuntimeException.class)
    public void ensureFlightPlanCreationFailsIfFlightDoesNotExist() {
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.empty());

        service.createFlightPlan("TP123", "CONTENT", FlightPlanContent.Type.JSON, LocalDateTime.now());
    }

    @Test(expected = RuntimeException.class)
    public void ensureRollbackHappensOnException() {
        Flight flight = mock(Flight.class);
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flight));
        doThrow(new IllegalArgumentException("Invalid")).when(flight).addFlightPlan(any(), any(), any());

        service.createFlightPlan("TP123", "CONTENT", FlightPlanContent.Type.JSON, LocalDateTime.now());
    }

    @Test
    public void ensureRollbackIsCalledOnException() {
        Flight flight = mock(Flight.class);
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flight));
        doThrow(new IllegalArgumentException("Invalid")).when(flight).addFlightPlan(any(), any(), any());

        try {
            service.createFlightPlan("TP123", "CONTENT", FlightPlanContent.Type.JSON, LocalDateTime.now());
        } catch (RuntimeException e) {
            verify(tx).rollback();
        }
    }
}