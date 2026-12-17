package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestFlightPlanDSLSimulatorServiceTest {

    private final TestFlightPlanDSLSimulatorService service = new TestFlightPlanDSLSimulatorService();

    @Test
    public void ensureSimulatorHandlesInvalidJsonGracefully() {
        // Since we are mocking the external simulator call via ProcessBuilder,
        // we can't easily mock the ProcessBuilder itself without PowerMock or refactoring to inject a ProcessRunner.
        // However, feeding it totally garbage JSON should result in a failure gracefully.
        // Let's ensure it throws a RuntimeException.
        assertThrows(Exception.class, () -> service.simulateFlight("}{invalidjson"));
    }
}
