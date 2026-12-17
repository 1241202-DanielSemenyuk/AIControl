package eapli.aisafe.flight.dto;

import java.time.LocalDateTime;
import eapli.aisafe.flight.domain.FlightPlanState;

public class FlightPlanSummaryDTO {

    public final Long id;
    public final String state;
    public final LocalDateTime departureTime;

    public FlightPlanSummaryDTO(final Long id, final String state, final LocalDateTime departureTime) {
        this.id = id;
        this.state = state;
        this.departureTime = departureTime;
    }

    public FlightPlanSummaryDTO(final Long id, final FlightPlanState.State state, final LocalDateTime departureTime) {
        this.id = id;
        this.state = state != null ? state.toString() : null;
        this.departureTime = departureTime;
    }

    @Override
    public String toString() {
        return "FlightPlan ID: " + id + " | State: " + state + " | Departure Time: " + departureTime;
    }
}
