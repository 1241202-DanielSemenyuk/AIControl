package eapli.aisafe.simulationreport.domain;

import eapli.aisafe.simulationreport.domain.ExecutionStatus;
import eapli.aisafe.simulationreport.domain.FlightID;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ExecutionStatusTest {

    @Test
    public void ensureSafetyViolationStatusIsIdentified() {
        final ExecutionStatus status = new ExecutionStatus(
                "SAFETY VIOLATION DETECTED", "Separation minimum breached",
                List.of(new FlightID(1L)));

        assertTrue(status.hasSafetyViolation());
    }

    @Test
    public void ensureCleanStatusIsNotIdentifiedAsViolation() {
        final ExecutionStatus status = new ExecutionStatus(
                "NO VIOLATIONS DETECTED", "Flight completed safely",
                List.of(new FlightID(1L)));

        assertFalse(status.hasSafetyViolation());
    }
}
