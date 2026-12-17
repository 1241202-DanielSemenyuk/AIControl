package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.domain.FlightPlanContent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FlightPlanDSLVerifierServiceTest {

    private final FlightPlanDSLVerifierService service = new FlightPlanDSLVerifierService();

    @Test
    public void ensureInvalidDslThrowsException() {
        String invalidDsl = "invalid content";
        assertThrows(Exception.class, () -> service.verifyFlightPlanContent(invalidDsl, FlightPlanContent.Type.JSON));
    }

    @Test
    public void ensureNullDslThrowsException() {
        assertThrows(Exception.class, () -> service.verifyFlightPlanContent(null, FlightPlanContent.Type.JSON));
    }
}
