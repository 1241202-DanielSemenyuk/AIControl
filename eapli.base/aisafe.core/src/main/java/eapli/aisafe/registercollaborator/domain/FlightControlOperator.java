package eapli.aisafe.registercollaborator.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.registercollaborator.dto.CollaboratorDTO;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.representations.dto.DTOable;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "T_Flight_Control_Operator")
public class FlightControlOperator implements AggregateRoot<Long>, Collaborator, DTOable<CollaboratorDTO> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private UserProfile userProfile;

    @ManyToOne(optional = false)
    private AirControlArea  airControlArea;

    protected FlightControlOperator() {
        // for ORM
    }

    public FlightControlOperator(final UserProfile userProfile, final AirControlArea airControlArea) {
        if (userProfile == null) {
            throw new IllegalArgumentException("User profile cannot be null");
        }
        if (airControlArea == null) {
            throw new IllegalArgumentException("Air control area cannot be null");
        }

        this.userProfile = userProfile;
        this.airControlArea = airControlArea;
    }

    @Override
    public boolean sameAs(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof FlightControlOperator that)) {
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

    public AirControlArea airControlArea() {
        return airControlArea;
    }

    @Override
    public boolean hasIdentity(Long id) {
        return AggregateRoot.super.hasIdentity(id);
    }

    @Override
    public CollaboratorDTO toDTO() {
        return new CollaboratorDTO(
                this.userProfile().name().toString(),
                this.userProfile().identity().toString(),
                this.userProfile().role().toString()
        );
    }
}

