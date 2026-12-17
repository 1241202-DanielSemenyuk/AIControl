package eapli.aisafe.airportmanagement.domain;

import eapli.framework.domain.model.ValueObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import jakarta.persistence.Embeddable;

@Embeddable
@EqualsAndHashCode
@ToString
public class Coordinates implements ValueObject {
    private final double latitude;
    private final double longitude;
    private final double elevation;

    protected Coordinates() {
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.elevation = 0;
    }

    public Coordinates(final double latitude, final double longitude, final double elevation) {
        // Enforce strictly positive elevation as per domain constraints.
        if (elevation <= 0) {
            throw new IllegalArgumentException("Elevation must be strictly positive.");
        }

        // Validate geographic boundaries for latitude [-90, 90].
        if (latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees.");
        }

        // Validate geographic boundaries for longitude [-180, 180].
        if (longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees.");
        }

        this.latitude = latitude;
        this.longitude = longitude;
        this.elevation = elevation;
    }

    public double latitude(){return this.latitude;}
    public double longitude(){return this.longitude;}
    public double elevation(){return this.elevation;}
}