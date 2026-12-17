package eapli.aisafe.userprofilemanagement.domain;

import eapli.aisafe.userprofilemanagement.domain.valueobjects.SkillAssessment;
import eapli.aisafe.userprofilemanagement.domain.valueobjects.SecurityClearanceDate;
import eapli.aisafe.userprofilemanagement.domain.valueobjects.UserPhone;

import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.domain.model.Name;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the business profile of an AISafe user.
 * This is an aggregate root that links business-specific data (skills, clearance, phone)
 * to the framework's identity SystemUser.
 */
@Entity
@Table(name="T_UserProfile")
public class UserProfile implements AggregateRoot<String> {

    private static final long serialVersionUID = 1L;

    @Version
    private Long version;

    @EmbeddedId
    private EmailAddress email;

    @Embedded
    private UserPhone phone;

    @ElementCollection
    @Column(length = 1024) // Aumenta de 255 para 1024
    private List<SkillAssessment> skillAssessments;

    @Embedded
    private SecurityClearanceDate securityClearanceDate;

    @OneToOne(optional = false, fetch = FetchType.EAGER)
    private SystemUser systemUser;

    protected UserProfile() {
        // for ORM
    }

    /**
     * Full constructor for UserProfile.
     * Ensures all invariants are met before object instantiation.
     *
     * @param systemUser the underlying SystemUser
     * @param phone the user's phone
     * @param skillAssessments the user's skill assessments
     * @param securityClearanceDate the user's security clearance date
     * @throws IllegalArgumentException if systemUser or phone are null
     * @throws IllegalStateException if skillAssessments is empty or security clearance date is null
     */
    private UserProfile(final SystemUser systemUser, final UserPhone phone,
            final List<SkillAssessment> skillAssessments,
            final SecurityClearanceDate securityClearanceDate) {

        if (systemUser == null) {
            throw new IllegalArgumentException("System user cannot be null");
        }

        if (phone == null) {
            throw new IllegalArgumentException("Phone cannot be null");
        }

        final List<SkillAssessment> profileSkillAssessments = skillAssessments == null ? new ArrayList<>()
                : new ArrayList<>(skillAssessments);
        if (profileSkillAssessments.isEmpty()) {
            throw new IllegalStateException("Profiles must include at least one skill assessment");
        }
        if (securityClearanceDate == null) {
            throw new IllegalStateException("Profiles must include security clearance date");
        }

        this.systemUser = systemUser;
        this.email = systemUser.email();
        this.phone = phone;
        this.skillAssessments = profileSkillAssessments;
        this.securityClearanceDate = securityClearanceDate;

    }

    /**
     * Factory method to create a new UserProfile.
     *
     * @param systemUser the underlying SystemUser
     * @param phone the user's phone
     * @param skillAssessments the user's skill assessments
     * @param securityClearanceDate the user's security clearance date
     * @return a new UserProfile instance
     */
    public static UserProfile create(final SystemUser systemUser, final UserPhone phone,
            final List<SkillAssessment> skillAssessments,
            final SecurityClearanceDate securityClearanceDate) {
        return new UserProfile(systemUser, phone, skillAssessments, securityClearanceDate);
    }

    /**
     * @return the user's phone
     */
    public UserPhone phone() {
        return this.phone;
    }

    /**
     * @return the user's name (delegated to SystemUser)
     */
    public Name name() {
        return this.systemUser.name();
    }

    /**
     * @return an immutable copy of the user's skill assessments
     */
    public List<SkillAssessment> skillAssessments() {
        return List.copyOf(this.skillAssessments);
    }

    /**
     * @return the user's security clearance date
     */
    public SecurityClearanceDate securityClearanceDate() {
        return this.securityClearanceDate;
    }

    /**
     * Retrieves the primary role of the underlying SystemUser.
     *
     * @return the role as a String
     */
    public String role() {
        final var roles = this.systemUser.roleTypes();
        final Role role = roles.iterator().next();
        return role.toString();
    }

    public boolean isActive() {
        return this.systemUser.isActive();
    }

    public SystemUser systemUser() {
        return this.systemUser;
    }

    @Override
    public String identity() {
        return this.email.toString();
    }

    @Override
    public boolean sameAs(final Object other) {
        return DomainEntities.areEqual(this, other);
    }

    @Override
    public boolean equals(final Object o) {
        return DomainEntities.areEqual(this, o);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }
}
