package eapli.aisafe.pilotmanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.general.domain.model.EmailAddress;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
public class Pilot implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private EmailAddress userProfileId;

    @Column(nullable = false)
    private Long companyId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "T_Pilot_Certifications", joinColumns = @JoinColumn(name = "pilot_id"))
    @Column(name = "aircraft_model_id")
    private Set<Long> certifiedAircraftModelIds;

    protected Pilot() {
        // for ORM
    }

    public Pilot(final EmailAddress userProfileId, final Long companyId, final Set<Long> certifiedAircraftModelIds) {
        if (userProfileId == null) {
            throw new IllegalArgumentException("User profile ID cannot be null");
        }
        if (companyId == null) {
            throw new IllegalArgumentException("Company ID cannot be null");
        }
        if (certifiedAircraftModelIds == null || certifiedAircraftModelIds.isEmpty()) {
            throw new IllegalArgumentException("At least one aircraft model certification is required");
        }

        this.userProfileId = userProfileId;
        this.companyId = companyId;
        this.certifiedAircraftModelIds = Set.copyOf(certifiedAircraftModelIds);
    }

    @Override
    public boolean sameAs(final Object other) {
        if (this == other) return true;
        if (!(other instanceof Pilot that)) return false;
        return identity() != null && Objects.equals(identity(), that.identity());
    }

    @Override
    public Long identity() {
        return this.id;
    }

    // Getters para os IDs
    public EmailAddress userProfileId() { return this.userProfileId; }
    public Long companyId() { return this.companyId; }
    public Set<Long> certifiedAircraftModelIds() { return Set.copyOf(this.certifiedAircraftModelIds); }
}