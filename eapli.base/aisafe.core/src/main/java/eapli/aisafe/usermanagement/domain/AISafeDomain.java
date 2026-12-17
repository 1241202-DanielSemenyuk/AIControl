package eapli.aisafe.usermanagement.domain;

import eapli.aisafe.util.TextNormalizer;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

/**
 * Aggregate root that represents one valid internal AISafe e-mail domain.
 */
@Entity
public class AISafeDomain implements AggregateRoot<String> {

    private static final long serialVersionUID = 1L;

    @Version
    private Long version;

    @Id
    private String domain;

    protected AISafeDomain() {
    }

    public AISafeDomain(final String domain) {
        this.domain = normalize(domain);
    }

    public static String normalize(final String domain) {
        // Domain normalization avoids duplicated entries with different casing/spaces.
        if (TextNormalizer.trim(domain) == null || TextNormalizer.trim(domain).isEmpty()) {
            throw new IllegalArgumentException("Domain cannot be null or empty");
        }

        final String normalized = TextNormalizer.lowerTrim(domain);
        if (!normalized.contains(".")) {
            throw new IllegalArgumentException("Domain must contain at least one dot");
        }

        return normalized;
    }

    public String domain() {
        return this.domain;
    }

    @Override
    public String identity() {
        return this.domain;
    }

    @Override
    public boolean sameAs(final Object other) {
        return DomainEntities.areEqual(this, other);
    }

    @Override
    public boolean equals(final Object obj) {
        return DomainEntities.areEqual(this, obj);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }
}
