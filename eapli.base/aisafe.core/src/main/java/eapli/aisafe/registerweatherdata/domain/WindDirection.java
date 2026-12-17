package eapli.aisafe.registerweatherdata.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.Getter;

@Embeddable
@Getter
public class WindDirection implements ValueObject {

    private final double direction; //in degrees

    protected WindDirection() {
        this.direction = 0;
    }

    public WindDirection(double direction) {
        if (direction <= 0 || direction >= 360) {
            throw new IllegalArgumentException("Wind direction must be between 1 and 359 degrees.");
        }
        this.direction = direction;
    }

}
