package eapli.aisafe.persistence.impl.inmemory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlan;
import eapli.aisafe.flight.domain.FlightPlanState;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.Optional;

public class InMemoryFlightRepository extends InMemoryDomainRepository<Flight, FlightDesignator>
        implements FlightRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean findNoPendingFlightsByAircraft(Aircraft aircraft) {
        return !match(f -> f.aircraft().equals(aircraft) && f.isPending())
                .iterator().hasNext();
    }

    @Override
    public boolean findRepeatedFlightPlans(FlightPlan flightPlan) {
        return match(f -> f.flightPlans().stream().anyMatch(fp -> fp.id().equals(flightPlan.id()) &&
                fp.state().equals(FlightPlanState.State.DRAFT.name()))).iterator().hasNext();
    }

    @Override
    public Optional<Flight> findByDesignator(FlightDesignator designator) {
        return ofIdentity(designator);
    }

    @Override
    public Iterable<FlightPlanSummaryDTO> findDraftFlightPlansByDesignator(FlightDesignator designator) {
        Optional<Flight> f = findByDesignator(designator);
        List<FlightPlanSummaryDTO> list = new ArrayList<>();
        if (f.isPresent()) {
            for (FlightPlan fp : f.get().flightPlans()) {
                if ("DRAFT".equals(fp.state())) {
                    list.add(new FlightPlanSummaryDTO(fp.id(), fp.state(), fp.departureTime().time()));
                }
            }
        }
        return list;
    }

    @Override
    public Iterable<Flight> findFlightsWithDraftFlightPlans() {
        return match(f -> f.flightPlans().stream().anyMatch(fp -> "DRAFT".equals(fp.state())));
    }

    @Override
    public Optional<FlightPlan> findFlightPlan(FlightDesignator designator, Long flightPlanId) {
        Optional<Flight> flightOpt = findByDesignator(designator);
        if (flightOpt.isPresent()) {
            return flightOpt.get().flightPlans().stream()
                    .filter(fp -> fp.id().equals(flightPlanId))
                    .findFirst();
        }
        return Optional.empty();
    }

    @Override
    public boolean hasActivePlanForPilot(eapli.aisafe.pilotmanagement.domain.Pilot pilot) {
        // In-memory check: reuses Flight.isPending() which evaluates DRAFT plans
        // and APPROVED plans with a future departure time — same semantics as the JPA EXISTS query.
        return match(f -> f.pilot().identity().equals(pilot.identity()) && f.isPending())
                .iterator().hasNext();
    }
}
