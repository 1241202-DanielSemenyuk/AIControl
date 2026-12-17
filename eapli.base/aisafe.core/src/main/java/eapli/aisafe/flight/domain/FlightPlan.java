package eapli.aisafe.flight.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.HashSet;
import eapli.aisafe.registerweatherdata.domain.WeatherData;

/**
 * Entity representing a Flight Plan. Part of the Flight aggregate.
 */
@Entity
public class FlightPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private FlightPlanState state;

    @Embedded
    private DepartureTime departureTime;

    @Embedded
    private FlightPlanContent content;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "flight_plan_weather_data",
            joinColumns = @JoinColumn(name = "flight_plan_id"),
            inverseJoinColumns = @JoinColumn(name = "weather_data_id")
    )
    private Set<WeatherData> weatherDataList = new HashSet<>();

    protected FlightPlan() {
        // for JPA
    }

    private FlightPlan(final FlightPlanState state, final DepartureTime departureTime,
            final FlightPlanContent content) {
        if (state == null) {
            throw new IllegalArgumentException("Flight plan state cannot be null");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time cannot be null");
        }
        if (content == null) {
            throw new IllegalArgumentException("Flight plan content cannot be null");
        }

        this.state = state;
        this.departureTime = departureTime;
        this.content = content;
    }

    public static FlightPlan create(final LocalDateTime departureTime, final String content, final FlightPlanContent.Type type) {
        return new FlightPlan(new FlightPlanState(FlightPlanState.State.DRAFT), new DepartureTime(departureTime),
                new FlightPlanContent(content, type));
    }

    public Long id() {
        return id;
    }

    public String state() {
        return state.value();
    }

    public DepartureTime departureTime() {
        return departureTime;
    }

    public String content() {
        return content.content();
    }

    public FlightPlanContent.Type type() {
        return content.type();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o)
            return true;
        if (!(o instanceof FlightPlan))
            return false;
        FlightPlan that = (FlightPlan) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id + content.content());
    }

    public void approve() {
        if (!this.state.equals(new FlightPlanState(FlightPlanState.State.DRAFT))) {
            throw new IllegalStateException("Only DRAFT flight plans can be approved.");
        }
        this.state = new FlightPlanState(FlightPlanState.State.APPROVED);
    }

    public void reject() {
        if (!this.state.equals(new FlightPlanState(FlightPlanState.State.DRAFT))) {
            throw new IllegalStateException("Only DRAFT flight plans can be rejected.");
        }
        this.state = new FlightPlanState(FlightPlanState.State.REJECTED);
    }

    public void addWeatherInformation(final Set<WeatherData> newWeatherData) {
        if (!this.state.equals(new FlightPlanState(FlightPlanState.State.DRAFT))) {
            throw new IllegalStateException("Weather data can only be added to DRAFT flight plans.");
        }
        if (newWeatherData != null) {
            this.weatherDataList.addAll(newWeatherData);
        }
    }

    public Set<WeatherData> weatherDataList() {
        return new HashSet<>(weatherDataList);
    }
}
