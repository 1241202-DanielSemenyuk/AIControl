package eapli.aisafe.flight.domain;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;
import eapli.aisafe.registerweatherdata.domain.WeatherData;

/**
 * Aggregate root representing a Flight (only direct flights considered).
 */
@Entity
public class Flight implements AggregateRoot<FlightDesignator> {

    @Id
    private FlightDesignator designator;

    @ManyToOne(optional = false)
    @JoinColumn(name = "flight_route_id")
    private FlightRoute route;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pilot_id")
    private Pilot pilot;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aircraft_id")
    private Aircraft aircraft;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "flight_id")
    private Set<FlightPlan> flightPlans = new HashSet<>();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "approved_flight_plan_id")
    private FlightPlan approvedFlightPlan;

    protected Flight() {
        // for ORM
    }

    public Flight(final FlightDesignator designator, final FlightRoute route,
            final Pilot pilot, final Aircraft aircraft) {

        if (designator == null)
            throw new IllegalArgumentException("Designator cannot be null");
        if (route == null)
            throw new IllegalArgumentException("Flight route cannot be null");
        if (pilot == null)
            throw new IllegalArgumentException("Pilot cannot be null");
        if (aircraft == null)
            throw new IllegalArgumentException("Aircraft cannot be null");

        this.designator = designator;
        this.route = route;
        this.pilot = pilot;
        this.aircraft = aircraft;
    }

    // PostLoad logic removed

    @Override
    public boolean sameAs(final Object other) {
        if (this == other)
            return true;
        if (!(other instanceof Flight))
            return false;
        final Flight that = (Flight) other;
        return Objects.equals(identity(), that.identity());
    }

    @Override
    public FlightDesignator identity() {
        return designator;
    }

    public FlightRoute route() {
        return route;
    }

    public Pilot pilot() {
        return pilot;
    }

    public Aircraft aircraft() {
        return aircraft;
    }

    public Set<FlightPlan> flightPlans() {
        return Collections.unmodifiableSet(flightPlans);
    }

    public FlightPlan approvedFlightPlan() {
        return approvedFlightPlan;
    }

    public DepartureTime departureTime() {
        return approvedFlightPlan != null ? approvedFlightPlan.departureTime() : null;
    }

    /**
     * Adds a new FlightPlan to this Flight.
     * Used when an existing Flight needs to be augmented with an additional plan.
     *
     * @param selectedDateTime the departure date time
     * @param dslContent       the flight plan DSL content
     * @throws IllegalArgumentException if the plan is null or invalid
     */
    public FlightPlan addFlightPlan(final LocalDateTime selectedDateTime, final String dslContent, final FlightPlanContent.Type type) {

        if(approvedFlightPlan != null){
            throw new IllegalStateException("The Flight " + this.designator +  " has already an approved FlightPlan");
        }

        if(!route.isDateInSchedule(selectedDateTime.toLocalDate())) {
            throw new IllegalArgumentException("Route is not active at that time.");
        }

        FlightPlan flightPlan = FlightPlan.create(selectedDateTime, dslContent, type);

        if (this.flightPlans.contains(flightPlan)) {
            throw new IllegalArgumentException("FlightPlan already exists in this Flight");
        }
        this.flightPlans.add(flightPlan);

        return flightPlan;
    }

    public void approveFlightPlan(FlightPlan flightPlan) {
        if (!this.flightPlans.contains(flightPlan)) {
            throw new IllegalArgumentException("FlightPlan does not belong to this Flight");
        }
        flightPlan.approve();
        this.approvedFlightPlan = flightPlan;
    }

    public void rejectFlightPlan(FlightPlan flightPlan) {

        if(approvedFlightPlan != null){
            throw new IllegalStateException("The Flight " + this.designator +  " has already an approved FlightPlan");
        }

        if (!this.flightPlans.contains(flightPlan)) {
            throw new IllegalArgumentException("FlightPlan does not belong to this Flight");
        }
        flightPlan.reject();
    }

    public boolean isPending() {
        boolean hasDrafts = flightPlans.stream().anyMatch(fp -> fp.state().equals(FlightPlanState.State.DRAFT.name()));
        boolean hasFutureApproved = approvedFlightPlan != null && LocalDateTime.now().isBefore(departureTime().time());
        return hasDrafts || hasFutureApproved;
    }

    public void addWeatherInformation(final Long flightPlanId, final Set<WeatherData> newWeatherData) {
        if (flightPlanId == null) {
            throw new IllegalArgumentException("Flight Plan ID cannot be null.");
        }

        FlightPlan fp = this.flightPlans.stream()
                .filter(plan -> plan.id().equals(flightPlanId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Flight Plan not found in this flight."));

        fp.addWeatherInformation(newWeatherData);
    }

    @Override
    public String toString() {
        return this.designator.toString();
    }
}
