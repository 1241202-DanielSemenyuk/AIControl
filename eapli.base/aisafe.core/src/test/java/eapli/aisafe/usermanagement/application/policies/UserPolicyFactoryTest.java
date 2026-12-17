package eapli.aisafe.usermanagement.application.policies;

import static org.junit.Assert.assertTrue;

import eapli.aisafe.usermanagement.domain.AISafeDomain;
import org.junit.Test;

import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserPolicyFactoryTest {

    @Test
    public void ensureFactoryResolvesInternalRoleToInternalPolicy() {
        // Arrange
        final UserPolicyFactory subject = new UserPolicyFactory(new InMemoryDomainRepository());

        // Act
        final UserPolicy policy = subject.resolvePolicy(Role.valueOf("ADMIN"));

        // Assert
        assertTrue(policy instanceof InternalUserPolicy);
    }

    @Test
    public void ensureFactoryResolvesExternalRoleToExternalPolicy() {
        // Arrange
        final UserPolicyFactory subject = new UserPolicyFactory(new InMemoryDomainRepository());

        // Act
        final UserPolicy policy = subject.resolvePolicy(Role.valueOf("WEATHER_PERSON"));

        // Assert
        assertTrue(policy instanceof ExternalUserPolicy);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureFactoryRejectsUnknownRole() {
        // Arrange
        final UserPolicyFactory subject = new UserPolicyFactory(new InMemoryDomainRepository());

        // Act & Assert (Implicit through expected exception)
        subject.resolvePolicy(eapli.framework.infrastructure.authz.domain.model.Role.valueOf("UNKNOWN"));
    }

    @Test
    public void ensureFactoryMapsAllInternalRolesToInternalPolicy() {
        // Arrange
        final UserPolicyFactory subject = new UserPolicyFactory(new InMemoryDomainRepository());

        // Act & Assert
        assertTrue(subject.resolvePolicy(Role.valueOf("ADMIN")) instanceof InternalUserPolicy);
        assertTrue(subject.resolvePolicy(Role.valueOf("BACKOFFICE_OPERATOR")) instanceof InternalUserPolicy);
        assertTrue(subject.resolvePolicy(Role.valueOf("FLIGHT_CONTROL_OPERATOR")) instanceof InternalUserPolicy);
        assertTrue(subject.resolvePolicy(Role.valueOf("FLIGHT_CONTROL_ENTITY")) instanceof InternalUserPolicy);
    }

    @Test
    public void ensureFactoryMapsAllExternalRolesToExternalPolicy() {
        // Arrange
        final UserPolicyFactory subject = new UserPolicyFactory(new InMemoryDomainRepository());

        // Act & Assert
        assertTrue(subject.resolvePolicy(Role.valueOf("AIR_TRANSPORT_COMPANY_COLLABORATOR")) instanceof ExternalUserPolicy);
        assertTrue(subject.resolvePolicy(Role.valueOf("PILOT")) instanceof ExternalUserPolicy);
        assertTrue(subject.resolvePolicy(Role.valueOf("WEATHER_PERSON")) instanceof ExternalUserPolicy);
    }

    private static final class InMemoryDomainRepository implements AISafeDomainRepository {
        private final Map<String, AISafeDomain> domains = new HashMap<>();

        @Override
        public boolean containsDomain(final String domain) {
            return domains.containsKey(AISafeDomain.normalize(domain));
        }

        @Override
        public <S extends AISafeDomain> S save(final S entity) {
            domains.put(entity.identity(), entity);
            return entity;
        }

        @Override
        public Optional<AISafeDomain> ofIdentity(final String id) {
            return Optional.ofNullable(domains.get(id));
        }

        @Override
        public Iterable<AISafeDomain> findAll() {
            return domains.values();
        }

        @Override
        public long count() {
            return domains.size();
        }

        @Override
        public void delete(final AISafeDomain entity) {
            domains.remove(entity.identity());
        }

        @Override
        public void deleteOfIdentity(final String entityId) {
            domains.remove(entityId);
        }
    }
}
