package eapli.aisafe.aircontrolareamanagement.domain;

import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Embeddable
@EqualsAndHashCode
@Getter
public class Boundaries implements ValueObject {
    @ElementCollection
    private final List<Coordinates> coordinatesList;

    // Empty constructor required by JPA ORM
    protected Boundaries() {
        this.coordinatesList = new ArrayList<>();
    }

    public Boundaries(List<Coordinates> coordinatesList) {
        if (coordinatesList == null || coordinatesList.isEmpty()) {
            throw new IllegalArgumentException("Coordinates list cannot be null or empty.");
        }
        if (coordinatesList.size() != 4) {
            throw new IllegalArgumentException("An Air Control Area must be defined by exactly 4 coordinates.");
        }
        if (containsRepeatedGeographicPoints(coordinatesList)) {
            throw new IllegalArgumentException("Coordinates must be geographically distinct.");
        }
        this.coordinatesList = new ArrayList<>(coordinatesList);
    }

    private boolean containsRepeatedGeographicPoints(List<Coordinates> coordinatesList) {
        Set<String> points = new HashSet<>();

        for (Coordinates coordinate : coordinatesList) {
            if (coordinate == null) {
                throw new IllegalArgumentException("Coordinates list cannot contain null entries.");
            }

            String point = coordinate.latitude() + ":" + coordinate.longitude();
            if (!points.add(point)) {
                return true;
            }
        }

        return false;
    }

    public List<Coordinates> obtainCoordinateList(){
        return Collections.unmodifiableList(coordinatesList);
    }

    public double minLatitude() {
        return coordinatesList.stream().mapToDouble(Coordinates::latitude).min().orElse(0);
    }

    public double maxLatitude() {
        return coordinatesList.stream().mapToDouble(Coordinates::latitude).max().orElse(0);
    }

    public double minLongitude() {
        return coordinatesList.stream().mapToDouble(Coordinates::longitude).min().orElse(0);
    }

    public double maxLongitude() {
        return coordinatesList.stream().mapToDouble(Coordinates::longitude).max().orElse(0);
    }

    public double minElevation() {
        return coordinatesList.stream().mapToDouble(Coordinates::elevation).min().orElse(0);
    }

    public double maxElevation() {
        return coordinatesList.stream().mapToDouble(Coordinates::elevation).max().orElse(0);
    }

}
