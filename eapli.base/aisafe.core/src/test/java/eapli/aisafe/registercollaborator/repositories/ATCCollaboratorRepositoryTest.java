package eapli.aisafe.registercollaborator.repositories;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ATCCollaboratorRepositoryTest {

    // fake repo created exclusively to bypass module separation
    // and test Lambda logic within the 'core' module.
    private static class FakeATCCollaboratorRepository extends InMemoryDomainRepository<ATCCollaborator, Long> implements ATCCollaboratorRepository {

        @Override
        public Iterable<ATCCollaborator> findActiveByCompany(AirTransportCompany company, int page, int limit) {
            // 1. Filtrar ativos da companhia usando lambda (simulação do WHERE)
            Iterable<ATCCollaborator> allActive = match(e -> e.airTransportCompany().equals(company) && e.userProfile().isActive());

            // 2. Simular paginação em memória (simulação do setFirstResult e setMaxResults)
            List<ATCCollaborator> result = new ArrayList<>();
            int startPosition = page * limit;
            int current = 0;

            for (ATCCollaborator c : allActive) {
                if (current >= startPosition && result.size() < limit) {
                    result.add(c);
                }
                current++;
            }
            return result;
        }

        @Override
        public Optional<ATCCollaborator> findByEmail(String email) {
            // Usa o 'matchOne' da framework para encontrar o 1º resultado que bata certo com o email
            return matchOne(e -> e.userProfile().identity().equals(email));
        }
    }

    private ATCCollaboratorRepository repository;

    @Before
    public void setUp() {
        // Instantiate the Fake Repo instead of fetching from persistence.impl
        repository = new FakeATCCollaboratorRepository();
    }

    @Test
    public void ensureFindActiveByCompanyReturnsOnlyActiveUsers() {
        System.out.println("Test: ensureFindActiveByCompanyReturnsOnlyActiveUsers");

        // Arrange
        AirTransportCompany company = mock(AirTransportCompany.class);

        // Active profile
        UserProfile activeProfile = mock(UserProfile.class);
        when(activeProfile.isActive()).thenReturn(true);

        // Inactive profile
        UserProfile inactiveProfile = mock(UserProfile.class);
        when(inactiveProfile.isActive()).thenReturn(false);

        // Collaborator mocks
        ATCCollaborator activeCollab = mock(ATCCollaborator.class);
        when(activeCollab.identity()).thenReturn(1L);
        when(activeCollab.airTransportCompany()).thenReturn(company);
        when(activeCollab.userProfile()).thenReturn(activeProfile);

        ATCCollaborator inactiveCollab = mock(ATCCollaborator.class);
        when(inactiveCollab.identity()).thenReturn(2L);
        when(inactiveCollab.airTransportCompany()).thenReturn(company);
        when(inactiveCollab.userProfile()).thenReturn(inactiveProfile);

        // Save both to the Fake Repo
        repository.save(activeCollab);
        repository.save(inactiveCollab);

        // Act - Fetch with pagination (page 0, limit 10)
        Iterable<ATCCollaborator> result = repository.findActiveByCompany(company, 0, 10);

        // Assert
        int count = 0;
        ATCCollaborator foundCollaborator = null;
        for (ATCCollaborator c : result) {
            count++;
            foundCollaborator = c;
        }

        // Verify that the Fake Repo filtered correctly using Lambda expression
        assertEquals("The list should contain exactly 1 active collaborator", 1, count);
        assertEquals("The returned collaborator must be the active one", activeCollab, foundCollaborator);
    }

    @Test
    public void ensureFindActiveByCompanyRespectsPagination() {
        System.out.println("Test: ensureFindActiveByCompanyRespectsPagination");

        // Arrange
        AirTransportCompany company = mock(AirTransportCompany.class);
        UserProfile activeProfile = mock(UserProfile.class);
        when(activeProfile.isActive()).thenReturn(true);

        // Create and save 3 active collaborators
        for (long i = 1; i <= 3; i++) {
            ATCCollaborator collab = mock(ATCCollaborator.class);
            when(collab.identity()).thenReturn(i);
            when(collab.airTransportCompany()).thenReturn(company);
            when(collab.userProfile()).thenReturn(activeProfile);
            repository.save(collab);
        }

        // Act & Assert - Page 0, Limit 2 (Should return exactly 2 items)
        Iterable<ATCCollaborator> page0 = repository.findActiveByCompany(company, 0, 2);
        int countPage0 = 0;
        for (ATCCollaborator c : page0) countPage0++;
        assertEquals("Page 0 should contain exactly 2 collaborators", 2, countPage0);

        // Act & Assert - Page 1, Limit 2 (Should return exactly 1 item, the remaining one)
        Iterable<ATCCollaborator> page1 = repository.findActiveByCompany(company, 1, 2);
        int countPage1 = 0;
        for (ATCCollaborator c : page1) countPage1++;
        assertEquals("Page 1 should contain exactly 1 collaborator", 1, countPage1);
    }
}