package eapli.aisafe.registerweatherdata.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

@Entity
public class WeatherData implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Embedded
    @AttributeOverride(name = "date", column = @Column(name = "weather_date"))
    private Date date;
    @Embedded
    private WindSpeed windSpeed;
    @Embedded
    private WindDirection windDirection;
    @ManyToOne
    private AirControlArea ACA;
    @Embedded
    private Boundaries boundaries;

    public WeatherData() {
        // Empty constructor for JPA
    }

    public WeatherData(Date date, WindSpeed windSpeed, WindDirection windDirection, AirControlArea ACA, Boundaries boundaries) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        if (windSpeed == null) {
            throw new IllegalArgumentException("WindSpeed cannot be null");
        }
        if (windDirection == null) {
            throw new IllegalArgumentException("WindDirection cannot be null");
        }
        if (ACA == null) {
            throw new IllegalArgumentException("AirControlArea cannot be null");
        }
        if (boundaries == null) {
            throw new IllegalArgumentException("Boundaries cannot be null");
        }

        this.date = date;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.ACA = ACA;
        this.boundaries = boundaries;
    }

    @Override
    public boolean sameAs(Object other) {
        return false;
    }

    @Override
    public int compareTo(Long other) {
        return AggregateRoot.super.compareTo(other);
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean hasIdentity(Long id) {
        return AggregateRoot.super.hasIdentity(id);
    }

    public Date date() {
        return date;
    }

    public WindSpeed windSpeed() {
        return windSpeed;
    }

    public WindDirection windDirection() {
        return windDirection;
    }

    public AirControlArea airControlArea() {
        return ACA;
    }

    public Boundaries boundaries() {
        return boundaries;
    }
}
