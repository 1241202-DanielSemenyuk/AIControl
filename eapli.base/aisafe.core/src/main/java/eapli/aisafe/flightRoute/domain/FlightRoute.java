package eapli.aisafe.flightRoute.domain;

import eapli.aisafe.airportmanagement.domain.Airport;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "flight_route")
public class FlightRoute implements AggregateRoot<Long> {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Embedded
	@AttributeOverrides({
			@AttributeOverride(name = "code", column = @Column(name = "routeCode", nullable = false, unique = true))
	})
	private RouteCode routeCode;

	@Embedded
	@AttributeOverrides({
			@AttributeOverride(name = "type", column = @Column(name = "load_type", nullable = false))
	})
	private LoadType loadType;

	@Embedded
	@AttributeOverrides({
			@AttributeOverride(name = "type", column = @Column(name = "route_type", nullable = false))
	})
	private RouteType routeType;

	@Embedded
	@AttributeOverrides({
			@AttributeOverride(name = "date", column = @Column(name = "activation_date", nullable = false))
	})
	private ActivationDate activationDate;

	@Embedded
	@AttributeOverrides({
			@AttributeOverride(name = "date", column = @Column(name = "deactivation_date"))
	})
	private DeactivationDate deactivationDate;

	@ManyToOne(optional = false)
	@JoinColumn(name = "start_airport_id", nullable = false)
	private Airport startAirport;

	@ManyToOne(optional = false)
	@JoinColumn(name = "end_airport_id", nullable = false)
	private Airport endAirport;

	@ElementCollection
	@CollectionTable(name = "flight_route_schedule", joinColumns = @JoinColumn(name = "flight_route_id"),
			uniqueConstraints = @UniqueConstraint(columnNames = {"flight_route_id", "week_day", "schedule_time"}))
	@AttributeOverrides({
			@AttributeOverride(name = "weekDay", column = @Column(name = "week_day", nullable = false)),
			@AttributeOverride(name = "time", column = @Column(name = "schedule_time", nullable = false))
	})
	private final List<Schedule> scheduledRouteDates = new ArrayList<>();

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "air_transport_company_id", nullable = false)
	private AirTransportCompany airTransportCompany;



	protected FlightRoute() {
		// for JPA
	}

	public FlightRoute(final RouteCode routeCode, final LoadType loadType, final RouteType routeType,
					   final ActivationDate activationDate, final DeactivationDate deactivationDate,
					   final Airport startAirport, final Airport endAirport, final AirTransportCompany airTransportCompany) {
		this(routeCode, loadType, routeType, activationDate, deactivationDate, startAirport, endAirport, airTransportCompany, List.of());
	}

	public FlightRoute(final RouteCode routeCode, final LoadType loadType, final RouteType routeType,
					   final ActivationDate activationDate, final DeactivationDate deactivationDate,
					   final Airport startAirport, final Airport endAirport,final AirTransportCompany airTransportCompany,
					   final List<Schedule> scheduledRouteDates) {

		if (routeCode == null) {
			throw new IllegalArgumentException("Route code cannot be null.");
		}
		if (loadType == null) {
			throw new IllegalArgumentException("Load type cannot be null.");
		}
		if (routeType == null) {
			throw new IllegalArgumentException("Route type cannot be null.");
		}
		if (activationDate == null) {
			throw new IllegalArgumentException("Activation date cannot be null.");
		}
		if (startAirport == null) {
			throw new IllegalArgumentException("Start airport cannot be null.");
		}
		if (endAirport == null) {
			throw new IllegalArgumentException("End airport cannot be null.");
		}
		if (startAirport.equals(endAirport)) {
			throw new IllegalArgumentException("Start and end airports must be different.");
		}
		if (routeType.type() == RouteType.Type.REGULAR && (scheduledRouteDates == null || scheduledRouteDates.isEmpty())) {
			throw new IllegalArgumentException("Regular routes must have at least one scheduled route date.");
		}
		if (airTransportCompany == null) {
			throw new IllegalArgumentException("A route must belong to an air transport company.");
		}

		this.routeCode = routeCode;
		this.loadType = loadType;
		this.routeType = routeType;
		this.activationDate = activationDate;
		this.deactivationDate = deactivationDate;
		this.startAirport = startAirport;
		this.endAirport = endAirport;
		this.airTransportCompany = airTransportCompany;

		if (scheduledRouteDates != null) {
			for (Schedule schedule : scheduledRouteDates) {
				addScheduledRouteDate(schedule);
			}
		}
	}

	public RouteCode routeCode() {
		return routeCode;
	}

	public LoadType loadType() {
		return loadType;
	}

	public RouteType routeType() {
		return routeType;
	}

	public ActivationDate activationDate() {
		return activationDate;
	}

	public DeactivationDate deactivationDate() {
		return deactivationDate;
	}

    public boolean isRouteActive(LocalDate date) {
        return deactivationDate == null ? activationDate.date().isBefore(date) || activationDate.date().isEqual(date) 
               : deactivationDate.date().isAfter(date) && (activationDate.date().isBefore(date) || activationDate.date().isEqual(date));
    }

    public boolean isDateInSchedule(LocalDate date) {
        if (!isRouteActive(date)) {
            return false;
        }
        for (Schedule schedule : scheduledRouteDates) {
            if (schedule.isCharter() && schedule.specificDate().equals(date)) {
                return true;
            } else if (schedule.isRegular() && schedule.weekDay().equals(date.getDayOfWeek())) {
                return true;
            }
        }
        return false;
    }

	public Airport startAirport() {
		return startAirport;
	}

	public Airport endAirport() {
		return endAirport;
	}

	public List<Schedule> scheduledRouteDates() {
		return Collections.unmodifiableList(scheduledRouteDates);
	}

	public void addScheduledRouteDate(final Schedule schedule) {
		if (schedule == null) {
			throw new IllegalArgumentException("Schedule cannot be null.");
		}
		if (this.routeType.type() == RouteType.Type.CHARTER && !schedule.isCharter()) {
			throw new IllegalArgumentException("Charter routes can only accept charter schedules (specific date).");
		}
		if (this.routeType.type() == RouteType.Type.REGULAR && !schedule.isRegular()) {
			throw new IllegalArgumentException("Regular routes can only accept regular schedules (weekday).");
		}
		this.scheduledRouteDates.add(schedule);
	}

	public AirTransportCompany airTransportCompany() {
		return this.airTransportCompany;
	}

	@Override
	public Long identity() {
		return this.id;
	}

	@Override
	public boolean sameAs(final Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof FlightRoute that)) {
			return false;
		}
		return identity() != null && Objects.equals(identity(), that.identity());
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof FlightRoute other)) {
			return false;
		}
		return Objects.equals(id, other.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}
