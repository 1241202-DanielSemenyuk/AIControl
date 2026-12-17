package eapli.aisafe.registercollaborator.domain;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.dto.CollaboratorDTO;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.representations.dto.DTOable;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class ATCCollaborator implements AggregateRoot<Long>, Collaborator, DTOable<CollaboratorDTO> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private UserProfile userProfile;

    @ManyToOne(optional = false)
    private AirTransportCompany airTransportCompany;

    protected ATCCollaborator() {
        // for ORM
    }

    public ATCCollaborator(final UserProfile userProfile, final AirTransportCompany airTransportCompany) {
        if (userProfile == null) {
            throw new IllegalArgumentException("User profile cannot be null");
        }
        if (airTransportCompany == null) {
            throw new IllegalArgumentException("Air transport company cannot be null");
        }

        this.userProfile = userProfile;
        this.airTransportCompany = airTransportCompany;
    }

    @Override
    public boolean sameAs(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof ATCCollaborator that)) {
            return false;
        }

        return identity() != null && Objects.equals(identity(), that.identity());
    }

    @Override
    public int compareTo(Long other) {
        return AggregateRoot.super.compareTo(other);
    }

    @Override
    public Long identity() {
        return this.id;
    }

    public UserProfile userProfile() {
        return userProfile;
    }

    public AirTransportCompany airTransportCompany() {
        return airTransportCompany;
    }

    @Override
    public boolean hasIdentity(Long id) {
        return AggregateRoot.super.hasIdentity(id);
    }

    @Override
    public CollaboratorDTO toDTO() {
        return new CollaboratorDTO(
                this.userProfile().name().toString(),
                this.userProfile().identity().toString(), // O identity do UserProfile é o Email
                this.userProfile().role().toString()
        );
    }
}
