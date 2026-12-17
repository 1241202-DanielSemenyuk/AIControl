package eapli.aisafe.simulationreport.DTO;

import eapli.aisafe.simulationreport.domain.*;

import java.util.List;
import java.util.Map;

/**
 * Carries every field needed to build a {@link FlightSimulationReport} aggregate
 * without exposing any domain behaviour.
 */
public class SimulationDataDTO {

    private final DateAdded dateAdded;
    private final NumberOfFlights numberOfFlights;
    private final List<ExecutionStatus> executionStatuses;
    private final Map<Position, Timestamp> trajectory;
    private final SimulationDecision decision;

    public SimulationDataDTO(
            DateAdded dateAdded,
            NumberOfFlights numberOfFlights,
            List<ExecutionStatus> executionStatuses,
            Map<Position, Timestamp> trajectory,
            SimulationDecision decision) {

        this.dateAdded         = dateAdded;
        this.numberOfFlights   = numberOfFlights;
        this.executionStatuses = executionStatuses;
        this.trajectory        = trajectory;
        this.decision          = decision;
    }

    public DateAdded dateAdded()                      { return dateAdded; }
    public NumberOfFlights numberOfFlights()          { return numberOfFlights; }
    public List<ExecutionStatus> executionStatuses()  { return executionStatuses; }
    public Map<Position, Timestamp> trajectory()      { return trajectory; }
    public SimulationDecision decision()              { return decision; }
}