package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;
import java.util.Optional;
import eapli.framework.general.domain.model.EmailAddress;

public class InMemoryPilotRepository extends InMemoryDomainRepository<Pilot, Long> implements PilotRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<Pilot> findByEmail(EmailAddress email) {
        return matchOne(e -> e.userProfileId().equals(email));
    }

    @Override
    public Iterable<Pilot> findByCompanyId(Long companyId) {
        return match(e -> e.companyId().equals(companyId));
    }

    @Override
    public Iterable<Pilot> findByCompanyId(Long companyId, int page, int pageSize) {
        if (page < 0) throw new IllegalArgumentException("page must be >= 0");
        if (pageSize <= 0) throw new IllegalArgumentException("pageSize must be > 0");
        final java.util.List<Pilot> all = new java.util.ArrayList<>();
        findByCompanyId(companyId).forEach(all::add);
        final int from = page * pageSize;
        if (from >= all.size()) {
            return java.util.Collections.emptyList();
        }
        return all.subList(from, Math.min(from + pageSize, all.size()));
    }

    @Override
    public Iterable<Pilot> findActiveByCompanyId(Long companyId, int page, int pageSize) {
        // For in-memory, we do not have direct access to UserProfile.
        // In a true in-memory implementation for tests, we might inject UserProfileRepository.
        // For now, falling back to findByCompanyId.
        return findByCompanyId(companyId, page, pageSize);
    }
}
