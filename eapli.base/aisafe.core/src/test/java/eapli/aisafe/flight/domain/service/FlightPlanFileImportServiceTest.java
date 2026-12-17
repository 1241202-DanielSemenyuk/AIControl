package eapli.aisafe.flight.domain.service;

import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import eapli.aisafe.flight.domain.Flight;
import java.util.Optional;
import java.nio.file.Files;
import java.nio.file.Path;

public class FlightPlanFileImportServiceTest {

    private FlightRepository flightRepo;
    private FlightRouteRepository routeRepo;
    private AircraftRepository aircraftRepo;
    private PilotRepository pilotRepo;
    private TransactionalContext tx;
    private FlightPlanFileImportService service;

    @BeforeEach
    void setUp() {
        flightRepo = mock(FlightRepository.class);
        routeRepo = mock(FlightRouteRepository.class);
        aircraftRepo = mock(AircraftRepository.class);
        pilotRepo = mock(PilotRepository.class);
        tx = mock(TransactionalContext.class);

        service = new FlightPlanFileImportService(flightRepo, routeRepo, aircraftRepo, pilotRepo, tx);
    }

    @Test
    void shouldThrowWhenXmlIsSyntacticallyInvalid() {
        assertThrows(RuntimeException.class, () -> 
            service.importFlightPlan("content", FlightPlanContent.Type.XML, "CS-TKA", "pilot@aisafe.com")
        );
    }

    @Test
    void shouldThrowWhenJsonIsSyntacticallyInvalid() {
        String invalidJson = "{ \"Type\": regular ";
        
        assertThrows(RuntimeException.class, () -> 
            service.importFlightPlan(invalidJson, FlightPlanContent.Type.JSON, "CS-TKA", "pilot@aisafe.com")
        );
    }

    @Test
    void shouldThrowWhenJsonIsSemanticallyInvalid() {
        // Missing segments, negative fuel, etc.
        String semanticallyInvalidJson = """
                {
                  "FlightDesignator": "TP1234",
                  "Type": "regular",
                  "Route": {
                    "RouteCode": "TP123",
                    "Departure": { "Airport": "OPO", "Time": { "Date": 2026-05-14 09:00, "TimeZone": "UTC", "TimezoneOffset": "+1" } },
                    "Arrival": { "Airport": "MAD", "Time": { "Date": 2026-05-14 10:15, "TimeZone": "UTC", "TimezoneOffset": "+2" } }
                  },
                  "Leg": [
                    {
                      "Departure": { "Airport": "OPO", "Time": { "Date": 2026-05-14 09:00, "TimeZone": "UTC", "TimezoneOffset": "+1" } },
                      "Arrival": { "Airport": "MAD", "Time": { "Date": 2026-05-14 10:15, "TimeZone": "UTC", "TimezoneOffset": "+2" } },
                      "Fuel": { "Quantity": -4200, "Unit": "kg" },
                      "Segments": []
                    }
                  ]
                }
                """;

        assertThrows(RuntimeException.class, () -> 
            service.importFlightPlan(semanticallyInvalidJson, FlightPlanContent.Type.JSON, "CS-TKA", "pilot@aisafe.com")
        );
    }

    @Test
    void shouldImportValidJsonFlightPlan() throws Exception {
        // Arrange
        String content = Files.readString(Path.of("DSL/demo/valid_plan.flight"));
        Flight flightMock = mock(Flight.class);
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.of(flightMock));
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flightMock));

        // Act & Assert
        assertDoesNotThrow(() -> 
            service.importFlightPlan(content, FlightPlanContent.Type.JSON, "CS-TKA", "pilot@aisafe.com")
        );
    }

    @Test
    void shouldImportValidXmlFlightPlan() throws Exception {
        // Arrange
        String content = Files.readString(Path.of("DSL/demo/valid_plan.xml"));
        Flight flightMock = mock(Flight.class);
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.of(flightMock));
        when(flightRepo.findByDesignator(any(FlightDesignator.class))).thenReturn(Optional.of(flightMock));

        // Act & Assert
        assertDoesNotThrow(() -> 
            service.importFlightPlan(content, FlightPlanContent.Type.XML, "CS-TKA", "pilot@aisafe.com")
        );
    }

    @Test
    void shouldThrowWhenXmlIsSemanticallyInvalid() throws Exception {
        // Arrange
        String content = Files.readString(Path.of("DSL/demo/semantic_error.xml"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> 
            service.importFlightPlan(content, FlightPlanContent.Type.XML, "CS-TKA", "pilot@aisafe.com")
        );
    }

    private Path locateResourceRoot() {
        final String[] candidates = {
                "../resources/flight_plan_testset",
                "../../resources/flight_plan_testset",
                "resources/flight_plan_testset",
                "src/test/resources/flight_plan_testset"
        };
        for (String c : candidates) {
            Path p = Path.of(c);
            if (Files.isDirectory(p)) {
                return p;
            }
        }
        throw new IllegalStateException("Could not locate resources/flight_plan_testset");
    }
}
