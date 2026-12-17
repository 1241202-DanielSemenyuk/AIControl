package eapli.aisafe.simulationreport.domain;

import eapli.aisafe.simulationreport.domain.SimulationDecision;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SimulationDecisionTest {

    @Test
    public void ensurePassDecisionIsApproved() {
        final SimulationDecision decision = SimulationDecision.approved();

        assertTrue(decision.isApproved());
        assertFalse(decision.isFailed());
        assertFalse(decision.isAborted());
    }

    @Test
    public void ensureFailDecisionIsFailed() {
        final SimulationDecision decision = SimulationDecision.fail();

        assertFalse(decision.isApproved());
        assertTrue(decision.isFailed());
        assertTrue(decision.isAborted());
    }
}
