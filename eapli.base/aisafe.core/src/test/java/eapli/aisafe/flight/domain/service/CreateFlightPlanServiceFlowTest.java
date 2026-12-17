/* package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.domain.ArrivalInfo;
import eapli.aisafe.flight.domain.DepartureInfo;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlan;
import eapli.aisafe.flight.domain.FlightPlanState;
import eapli.aisafe.flight.domain.Load;
import eapli.aisafe.flight.repositories.FlightRepository;
import output.FlightParser;
import org.junit.Before;
import org.junit.Test;

import java.time.ZonedDateTime;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CreateFlightPlanServiceFlowTest {

    private static final String VALID_DSL = """
            {
              "ID": "TP1234",
              "Type": "regular",
              "Route": "AA123",
              "DepartureTime": "09:00",
              "Departure": { "Airport": "OPO", "Date": 2026-05-14 09:00 },
              "Arrival": { "Airport": "MAD", "Date": 2026-05-14 10:00 },
              "Leg": [{
                "Departure": { "Airport": "OPO", "Date": 2026-05-14 09:00 },
                "Arrival": { "Airport": "MAD", "Date": 2026-05-14 10:00 },
                "Fuel": { "Quantity": 4200, "Unit": "kg" },
                "Flight Profile": {
                  "Climb": [{ "Altitude": { "Value": 0, "Unit": "m" }, "Width": 100, "Speed": { "Value": 210, "Unit": "Knots" }, "RateClimb": { "Value": 12, "Unit": "m/s" } }],
                  "Descend": [{ "Altitude": { "Value": 0, "Unit": "m" }, "Width": 100, "Speed": { "Value": 140, "Unit": "Knots" }, "RateDescent": { "Value": -5, "Unit": "m/s" } }],
                  "Cruise": { "Speed": { "Value": 460, "Unit": "Knots" } }
                },
                "Segments": [
                  {
                    "Mode": "climb",
                    "Start": { "Latitude": 41.262891, "Longitude": -8.68522, "Altitude": { "Quantity": 69, "Unit": "m" } },
                    "End": { "Latitude": 42, "Longitude": -8.01, "Altitude": { "Quantity": 9249, "Unit": "m" } },
                    "Wind": { "Speed": 10, "Direction": 90 }
                  }
                ]
              }]
            }
            """;

    private FlightRepository repo;
    private CreateFlightPlanService service;

    @Before
    public void setUp() {
        repo = mock(FlightRepository.class);
        service = new CreateFlightPlanService(repo);
    }

    @Test
    public void ensureFlightPlanIsCreatedWithLegsFromValidatedContext() {
        final FlightParser.ProgContext prog = service.parseAndValidateString(VALID_DSL);
        final FlightParser.FlightContext flightCtx = prog.flight(0);

        final FlightPlan flightPlan = service.createFlightPlanFromValidatedContext(flightCtx);

        assertNotNull(flightPlan);
        assertEquals(FlightPlanState.State.DRAFT, flightPlan.state().stateEnum());
        assertEquals(1, flightPlan.legs().size());
        assertEquals("OPO", flightPlan.legs().getFirst().departure());
        assertEquals("MAD", flightPlan.legs().getFirst().arrival());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRepeatedFlightPlansAreRejected() {
        final FlightParser.ProgContext prog = service.parseAndValidateString(VALID_DSL);
        final FlightParser.FlightContext flightCtx = prog.flight(0);
        final FlightPlan flightPlan = service.createFlightPlanFromValidatedContext(flightCtx);

        when(repo.findRepeatedFlightPlans(any(FlightPlan.class))).thenReturn(true);

        service.createOrMergeFlightWithPlan(flightCtx, flightPlan);
    }

    @Test
    public void ensureExistingFlightReceivesNewFlightPlan() {
        final FlightParser.ProgContext prog = service.parseAndValidateString(VALID_DSL);
        final FlightParser.FlightContext flightCtx = prog.flight(0);
        final FlightPlan newPlan = service.createFlightPlanFromValidatedContext(flightCtx);

        final FlightPlan existingPlan = new FlightPlan(new FlightPlanState(FlightPlanState.State.DRAFT));
        final Flight existingFlight = new Flight(
                new FlightDesignator("TP1234"),
                Flight.FlightType.REGULAR,
                new DepartureInfo("OPO", ZonedDateTime.parse("2026-05-13T08:00:00Z")),
                new ArrivalInfo("MAD", ZonedDateTime.parse("2026-05-13T10:00:00Z")),
                existingPlan,
                null,
                new Load(0, 0.0)
        );

        when(repo.findRepeatedFlightPlans(any(FlightPlan.class))).thenReturn(false);
        when(repo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(existingFlight));

        final Flight merged = service.createOrMergeFlightWithPlan(flightCtx, newPlan);

        assertSame(existingFlight, merged);
        assertEquals(2, merged.flightPlans().size());
        assertTrue(merged.flightPlans().contains(newPlan));
    }
}


*/