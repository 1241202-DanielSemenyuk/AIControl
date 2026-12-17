package eapli.aisafe.pilotmanagement.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.Set;

import org.junit.Test;

import eapli.framework.general.domain.model.EmailAddress;

public class PilotTest {

    // ── Helper methods for valid reference-by-identity values ──

    private EmailAddress getDummyUserProfileId() {
        return EmailAddress.valueOf("pilot@test.com");
    }

    private Long getDummyCompanyId() {
        return 1L;
    }

    private Set<Long> getSingleCertification() {
        return Set.of(100L);
    }

    private Set<Long> getMultipleCertifications() {
        return Set.of(100L, 200L, 300L);
    }

    // ── Successful creation ──

    @Test
    public void ensurePilotIsCreatedWithValidParameters() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Long companyId = getDummyCompanyId();
        final Set<Long> certifications = getSingleCertification();

        // Act
        final Pilot pilot = new Pilot(profileId, companyId, certifications);

        // Assert
        assertNotNull(pilot);
    }

    @Test
    public void ensurePilotIsCreatedWithMultipleCertifications() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Long companyId = getDummyCompanyId();
        final Set<Long> certifications = getMultipleCertifications();

        // Act
        final Pilot pilot = new Pilot(profileId, companyId, certifications);

        // Assert
        assertNotNull(pilot);
        assertEquals(3, pilot.certifiedAircraftModelIds().size());
    }

    // ── Null rejection ──

    @Test(expected = IllegalArgumentException.class)
    public void ensurePilotMustHaveUserProfileId() {
        // Arrange
        final Long companyId = getDummyCompanyId();
        final Set<Long> certifications = getSingleCertification();

        // Act & Assert — must throw because userProfileId is null
        new Pilot(null, companyId, certifications);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePilotMustHaveCompanyId() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Set<Long> certifications = getSingleCertification();

        // Act & Assert — must throw because companyId is null
        new Pilot(profileId, null, certifications);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensurePilotMustHaveCertificationSet() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Long companyId = getDummyCompanyId();

        // Act & Assert — must throw because certifications set is null
        new Pilot(profileId, companyId, null);
    }

    // ── AC3: at least one certification is mandatory ──

    @Test(expected = IllegalArgumentException.class)
    public void ensurePilotMustHaveAtLeastOneCertification() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Long companyId = getDummyCompanyId();
        final Set<Long> emptyCertifications = Collections.emptySet();

        // Act & Assert — must throw because certifications set is empty (AC3)
        new Pilot(profileId, companyId, emptyCertifications);
    }

    // ── Accessor verification ──

    @Test
    public void ensureUserProfileIdIsReturnedCorrectly() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Long companyId = getDummyCompanyId();
        final Set<Long> certifications = getSingleCertification();

        // Act
        final Pilot pilot = new Pilot(profileId, companyId, certifications);

        // Assert
        assertEquals(profileId, pilot.userProfileId());
    }

    @Test
    public void ensureCompanyIdIsReturnedCorrectly() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Long companyId = getDummyCompanyId();
        final Set<Long> certifications = getSingleCertification();

        // Act
        final Pilot pilot = new Pilot(profileId, companyId, certifications);

        // Assert
        assertEquals(companyId, pilot.companyId());
    }

    @Test
    public void ensureCertifiedAircraftModelIdsAreReturnedCorrectly() {
        // Arrange
        final EmailAddress profileId = getDummyUserProfileId();
        final Long companyId = getDummyCompanyId();
        final Set<Long> certifications = getMultipleCertifications();

        // Act
        final Pilot pilot = new Pilot(profileId, companyId, certifications);

        // Assert
        assertEquals(certifications.size(), pilot.certifiedAircraftModelIds().size());
        assertTrue(pilot.certifiedAircraftModelIds().containsAll(certifications));
    }

    // ── Identity and equality ──

    @Test
    public void ensureSameAsReturnsTrueForSameInstance() {
        // Arrange
        final Pilot pilot = new Pilot(getDummyUserProfileId(), getDummyCompanyId(), getSingleCertification());

        // Act & Assert
        assertTrue(pilot.sameAs(pilot));
    }

    @Test
    public void ensureSameAsReturnsFalseForDifferentInstance() {
        // Arrange
        final Pilot pilot1 = new Pilot(getDummyUserProfileId(), getDummyCompanyId(), getSingleCertification());
        final Pilot pilot2 = new Pilot(getDummyUserProfileId(), getDummyCompanyId(), getSingleCertification());

        // Act & Assert — both have null identity (not persisted), so sameAs is false
        assertFalse(pilot1.sameAs(pilot2));
    }

    @Test
    public void ensureSameAsReturnsFalseForNonPilotObject() {
        // Arrange
        final Pilot pilot = new Pilot(getDummyUserProfileId(), getDummyCompanyId(), getSingleCertification());

        // Act & Assert
        assertFalse(pilot.sameAs("not a pilot"));
    }
}
