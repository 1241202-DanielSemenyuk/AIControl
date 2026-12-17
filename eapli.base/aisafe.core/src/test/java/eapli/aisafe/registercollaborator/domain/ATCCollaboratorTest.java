package eapli.aisafe.registercollaborator.domain;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import org.junit.Test;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;

public class ATCCollaboratorTest {

    // Helper methods using mocks to isolate the entity from other aggregate roots
    private UserProfile getDummyUserProfile() {
        return mock(UserProfile.class);
    }

    private AirTransportCompany getDummyCompany() {
        return mock(AirTransportCompany.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCollaboratorMustHaveUserProfile() {
        // Arrange
        AirTransportCompany validCompany = getDummyCompany();

        // Act & Assert
        // Should throw an exception because UserProfile is null
        new ATCCollaborator(null, validCompany);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCollaboratorMustBelongToCustomer() {
        // Arrange
        UserProfile validProfile = getDummyUserProfile();

        // Act & Assert
        // Should throw an exception because AirTransportCompany is null
        new ATCCollaborator(validProfile, null);
    }

    @Test
    public void ensureATCCollaboratorIsCreatedWithValidParameters() {
        // Arrange
        UserProfile validProfile = getDummyUserProfile();
        AirTransportCompany validCompany = getDummyCompany();

        // Act
        ATCCollaborator collaborator = new ATCCollaborator(validProfile, validCompany);

        // Assert
        assertNotNull(collaborator);
    }
}