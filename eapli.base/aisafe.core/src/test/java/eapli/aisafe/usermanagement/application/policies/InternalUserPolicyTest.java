package eapli.aisafe.usermanagement.application.policies;

import static org.junit.Assert.assertNotNull;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.AISafeDomain;
import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;

/**
 * Unit tests for {@link InternalUserPolicy}.
 * Tests domain-restriction logic for internal AISafe users (AC031.3).
 */
public class InternalUserPolicyTest {

    // -----------------------------------------------------------------------
    // Fake repository
    // -----------------------------------------------------------------------

    private static final class InMemoryDomainRepository implements AISafeDomainRepository {
        private final Map<String, AISafeDomain> domains = new HashMap<>();

        @Override public boolean containsDomain(final String domain) {
            return domains.containsKey(AISafeDomain.normalize(domain));
        }
        @Override public <S extends AISafeDomain> S save(final S entity) {
            domains.put(entity.identity(), entity);
            return entity;
        }
        @Override public Optional<AISafeDomain> ofIdentity(final String id) {
            return Optional.ofNullable(domains.get(id));
        }
        @Override public Iterable<AISafeDomain> findAll()  { return domains.values(); }
        @Override public long count()                       { return domains.size(); }
        @Override public void delete(AISafeDomain entity)  { domains.remove(entity.identity()); }
        @Override public void deleteOfIdentity(String id)  { domains.remove(id); }
    }

    // -----------------------------------------------------------------------
    // DTO stub
    // -----------------------------------------------------------------------

    private UserRegistryDTO dto(String email) {
        return new UserRegistryDTO("u1", "P@ssw0rd1", "A", "B", email, "ADMIN",
                "+351912345678", Collections.<SkillAssessmentDTO>emptyList(), LocalDate.now().plusMonths(1));
    }

    // -----------------------------------------------------------------------
    // Fixture
    // -----------------------------------------------------------------------

    private InMemoryDomainRepository repo;
    private InternalUserPolicy subject;

    @Before
    public void setUp() {
        repo    = new InMemoryDomainRepository();
        subject = new InternalUserPolicy(repo);
    }

    // -----------------------------------------------------------------------
    // Constructor guard
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void ensureNullRepositoryIsRejected() {
        new InternalUserPolicy(null);
    }

    // -----------------------------------------------------------------------
    // Happy path
    // -----------------------------------------------------------------------

    @Test
    public void ensureKnownDomainIsAccepted() {
        // Arrange
        repo.save(new AISafeDomain("aisafe.local"));

        // Act (no exception expected)
        subject.ensure(dto("user@aisafe.local"));
    }

    @Test
    public void ensureKnownDomainWithMixedCaseIsAccepted() {
        // Arrange – domain stored in lower-case after normalization
        repo.save(new AISafeDomain("aisafe.local"));

        // Act – email with upper-case domain part
        subject.ensure(dto("user@AISAFE.LOCAL"));
    }

    @Test
    public void ensureMultipleValidDomainsAreAllAccepted() {
        // Arrange
        repo.save(new AISafeDomain("aisafe.local"));
        repo.save(new AISafeDomain("nav.pt"));

        // Act & Assert
        subject.ensure(dto("a@aisafe.local"));
        subject.ensure(dto("b@nav.pt"));
    }

    // -----------------------------------------------------------------------
    // Rejection – unknown domain
    // -----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void ensureUnknownDomainIsRejected() {
        // Arrange
        repo.save(new AISafeDomain("aisafe.local"));

        // Act
        subject.ensure(dto("sample@example.org"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEmptyRepositoryRejectsEverything() {
        // No domains seeded
        subject.ensure(dto("anyone@aisafe.local"));
    }

    // -----------------------------------------------------------------------
    // Rejection – malformed email
    // -----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void ensureNullEmailIsRejected() {
        subject.ensure(dto(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEmailWithNoAtIsRejected() {
        subject.ensure(dto("invalidemail"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEmailStartingWithAtIsRejected() {
        // "@domain.com" → atIndex == 0 → domain extraction returns null
        subject.ensure(dto("@aisafe.local"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEmailEndingWithAtIsRejected() {
        // "user@" → nothing after '@' → domain extraction returns null
        subject.ensure(dto("user@"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEmptyEmailIsRejected() {
        subject.ensure(dto(""));
    }
}
