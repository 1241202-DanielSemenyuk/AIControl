package eapli.aisafe.flightRoute.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class RouteCode implements ValueObject, Comparable<RouteCode> {

    private final String code;

    protected RouteCode() {
        this.code = null;
    }

    public RouteCode(final String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Route code cannot be null or empty.");
        }

        final String normalized = code.trim().toUpperCase();
        if (!normalized.matches("^[A-Z]{2}\\d{1,4}$")) {
            throw new IllegalArgumentException("Route code must follow the format XX1234.");
        }

        this.code = normalized;
    }

    public String code() {
        return this.code;
    }

    @Override
    public int compareTo(final RouteCode other) {
        return this.code.compareTo(other.code);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteCode that)) {
            return false;
        }
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return this.code;
    }
}
