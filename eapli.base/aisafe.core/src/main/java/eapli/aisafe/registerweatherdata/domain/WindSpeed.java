package eapli.aisafe.registerweatherdata.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.Getter;

@Embeddable
@Getter
public class WindSpeed implements ValueObject {

    private final double windSpeed;

    protected WindSpeed() {
        this.windSpeed = 0;
    }

    public WindSpeed(double windSpeed) {

        if (windSpeed < 0) {
            throw new IllegalArgumentException("Invalid wind speed value");
        }

        this.windSpeed = windSpeed;

    }

}
