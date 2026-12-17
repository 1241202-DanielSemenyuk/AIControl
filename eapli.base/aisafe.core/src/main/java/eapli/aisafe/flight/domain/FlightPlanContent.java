package eapli.aisafe.flight.domain;

import eapli.framework.domain.model.ValueObject;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Lob;
import java.util.Objects;

@Embeddable
public class FlightPlanContent implements ValueObject {

    public enum Type {
        JSON, XML
    }

    @Lob
    private final String content;
    
    @Enumerated(EnumType.STRING)
    private final Type type;

    protected FlightPlanContent() {
        this.content = null;
        this.type = null;
    }

    public FlightPlanContent(final String content, final Type type) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Flight plan content cannot be null or empty");
        }
        if (type == null) {
            throw new IllegalArgumentException("Flight plan type cannot be null or empty");
        }
        this.content = content;
        this.type = type;
    }

    public String content() {
        return content;
    }

    public Type type() {
        return type;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof FlightPlanContent)) return false;
        FlightPlanContent that = (FlightPlanContent) o;
        return Objects.equals(content, that.content) && Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, type);
    }

    @Override
    public String toString() {
        return content != null ? "FlightPlanContent{length=" + content.length() + ", type=" + type + "}" : "";
    }
}
