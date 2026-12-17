package eapli.aisafe.aircraft.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

@Embeddable
@EqualsAndHashCode
public class CabinConfiguration implements ValueObject {

    private static final long serialVersionUID = 1L;

    private final int firstClassSeats;
    private final int businessClassSeats;
    private final int economyClassSeats;

    protected CabinConfiguration() {
        this.firstClassSeats = 0;
        this.businessClassSeats = 0;
        this.economyClassSeats = 0;
    }

    public CabinConfiguration(final int firstClassSeats, final int businessClassSeats, final int economyClassSeats) {
        // no negative seats
        if (firstClassSeats < 0 || businessClassSeats < 0 || economyClassSeats < 0) {
            throw new IllegalArgumentException("Number of seats in any class cannot be negative.");
        }

        // at least 1 seat
        if ((firstClassSeats + businessClassSeats + economyClassSeats) <= 0) {
            throw new IllegalArgumentException("An aircraft cabin must have at least one seat configured.");
        }

        this.firstClassSeats = firstClassSeats;
        this.businessClassSeats = businessClassSeats;
        this.economyClassSeats = economyClassSeats;
    }

    /**
     * total seats
     */
    public int totalSeats() {
        return firstClassSeats + businessClassSeats + economyClassSeats;
    }

    public int firstClassSeats() { return firstClassSeats; }
    public int businessClassSeats() { return businessClassSeats; }
    public int economyClassSeats() { return economyClassSeats; }

    @Override
    public String toString() {
        return String.format("First: %d | Business: %d | Economy: %d (Total: %d)",
                firstClassSeats, businessClassSeats, economyClassSeats, totalSeats());
    }
}