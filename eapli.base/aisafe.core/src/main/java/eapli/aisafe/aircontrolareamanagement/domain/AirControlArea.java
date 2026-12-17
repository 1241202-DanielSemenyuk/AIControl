package eapli.aisafe.aircontrolareamanagement.domain;

import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class AirControlArea implements AggregateRoot<Long>{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "area_code")
    private Long areaCode;

    @Embedded
    @Column(name = "boundaries")
    private Boundaries boundaries;

    // Empty constructor for JPA and mocking purposes
    public AirControlArea() {
    }

    public AirControlArea(Boundaries boundaries){
        if (boundaries == null) {
            throw new IllegalArgumentException("Boundaries cannot be null.");
        }
        this.boundaries = boundaries;
    }

     /**
     * Dummy method to support US050 & US052 strict validation.
     * NOT To be properly implemented in US050 with real geographic boundaries' logic this is repository logic!
     */
    public boolean contains(Coordinates coordinates) {
          if (coordinates == null) {
              throw new IllegalArgumentException("Coordinates cannot be null.");
          }

            if (this.boundaries == null) {
                return true;
            }

            return coordinates.latitude() >= boundaries.minLatitude()
                    && coordinates.latitude() <= boundaries.maxLatitude()
                    && coordinates.longitude() >= boundaries.minLongitude()
                    && coordinates.longitude() <= boundaries.maxLongitude();
    }

    @Override
    public boolean sameAs(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof AirControlArea that)) {
            return false;
        }

        return identity() != null && Objects.equals(identity(), that.identity());
    }

    @Override
    public Long identity() {
        return areaCode;
    }

    public Boundaries boundaries(){return this.boundaries;}

    public double minElevation(){
        return boundaries.minElevation();
    }

    public double maxElevation(){
        return boundaries.maxElevation();
    }

}
