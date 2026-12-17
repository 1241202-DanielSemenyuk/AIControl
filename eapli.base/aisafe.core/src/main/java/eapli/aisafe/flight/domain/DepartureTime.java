package eapli.aisafe.flight.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
public class DepartureTime implements ValueObject {
    private final LocalDateTime time;

    protected DepartureTime() {
        this.time = null;
    }

    public DepartureTime(final LocalDateTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Departure time cannot be null");
        }
        this.time = time;
    }

    public LocalDateTime time() {
        return time;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof DepartureTime)) return false;
        DepartureTime that = (DepartureTime) o;
        return Objects.equals(time, that.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(time);
    }

    @Override
    public String toString() {
        return time != null ? time.toString() : "";
    }
}
