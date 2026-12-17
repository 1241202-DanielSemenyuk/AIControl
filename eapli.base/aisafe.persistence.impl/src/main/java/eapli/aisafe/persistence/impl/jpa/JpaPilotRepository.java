package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import java.util.Optional;
import eapli.framework.general.domain.model.EmailAddress;
import jakarta.persistence.TypedQuery;

class JpaPilotRepository extends JpaAutoTxRepository<Pilot, Long, Long> implements PilotRepository {

    public JpaPilotRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaPilotRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Optional<Pilot> findByEmail(EmailAddress email) {
        final TypedQuery<Pilot> query = entityManager().createQuery(
            "SELECT p FROM Pilot p WHERE p.userProfileId = :email", Pilot.class);
        query.setParameter("email", email);
        return query.getResultStream().findFirst();
    }

    @Override
    public Iterable<Pilot> findByCompanyId(Long companyId) {
        final TypedQuery<Pilot> query = entityManager().createQuery(
            "SELECT DISTINCT p FROM Pilot p LEFT JOIN FETCH p.certifiedAircraftModelIds WHERE p.companyId = :companyId", Pilot.class);
        query.setParameter("companyId", companyId);
        return query.getResultList();
    }

    @Override
    public Iterable<Pilot> findByCompanyId(Long companyId, int page, int pageSize) {
        if (page < 0) throw new IllegalArgumentException("page must be >= 0");
        if (pageSize <= 0) throw new IllegalArgumentException("pageSize must be > 0");

        // 1. Get the paginated IDs to avoid HHH90003004 in-memory pagination
        final TypedQuery<Long> idQuery = entityManager().createQuery(
            "SELECT p.id FROM Pilot p WHERE p.companyId = :companyId ORDER BY p.id", Long.class);
        idQuery.setParameter("companyId", companyId);
        idQuery.setFirstResult(page * pageSize);
        idQuery.setMaxResults(pageSize);

        java.util.List<Long> pilotIds = idQuery.getResultList();

        if (pilotIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 2. Fetch the entities + collections for those exact IDs
        final TypedQuery<Pilot> fetchQuery = entityManager().createQuery(
            "SELECT DISTINCT p FROM Pilot p LEFT JOIN FETCH p.certifiedAircraftModelIds WHERE p.id IN :pilotIds ORDER BY p.id", Pilot.class);
        fetchQuery.setParameter("pilotIds", pilotIds);

        return fetchQuery.getResultList();
    }

    @Override
    public Iterable<Pilot> findActiveByCompanyId(Long companyId, int page, int pageSize) {
        if (page < 0) throw new IllegalArgumentException("page must be >= 0");
        if (pageSize <= 0) throw new IllegalArgumentException("pageSize must be > 0");
        
        // 1. Get the paginated IDs to avoid HHH90003004 in-memory pagination
        final TypedQuery<Long> idQuery = entityManager().createQuery(
            "SELECT p.id FROM Pilot p " +
            "JOIN UserProfile up ON up.email = p.userProfileId " +
            "JOIN up.systemUser su " +
            "WHERE p.companyId = :companyId " +
            "AND su.active = true " +
            "ORDER BY p.id", Long.class);
        idQuery.setParameter("companyId", companyId);
        idQuery.setFirstResult(page * pageSize);
        idQuery.setMaxResults(pageSize);
        
        java.util.List<Long> pilotIds = idQuery.getResultList();
        
        if (pilotIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 2. Fetch the entities + collections for those exact IDs
        // The FETCH JOIN prevents LazyInitializationException outside transactional context
        final TypedQuery<Pilot> fetchQuery = entityManager().createQuery(
            "SELECT DISTINCT p FROM Pilot p " +
            "LEFT JOIN FETCH p.certifiedAircraftModelIds " +
            "WHERE p.id IN :pilotIds " +
            "ORDER BY p.id", Pilot.class);
        fetchQuery.setParameter("pilotIds", pilotIds);
        
        return fetchQuery.getResultList();
    }
}
