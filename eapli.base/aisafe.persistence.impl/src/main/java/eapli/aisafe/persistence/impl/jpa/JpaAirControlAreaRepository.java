package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

/**
 * JPA repository implementation for AirControlArea aggregate.
 */
class JpaAirControlAreaRepository extends JpaAutoTxRepository<AirControlArea, Long, Long>
        implements AirControlAreaRepository {

    public JpaAirControlAreaRepository(final TransactionalContext autoTx) {
        super(autoTx, "areaCode");
    }

    public JpaAirControlAreaRepository(final String name) {
        super(name, Application.settings().getExtendedPersistenceProperties(), "areaCode");
    }

    private boolean isH2() {
        String db = entityManager().getEntityManagerFactory()
                .getProperties()
                .get("jakarta.persistence.jdbc.url")
                .toString();

        return db.contains("h2");
    }

    private boolean temporaryH2OverlappingVerification(Boundaries boundaries) {
        // We check for overlap between two ranges: [minA, maxA] and [minB, maxB].
        // Two ranges overlap if (minA <= maxB) AND (maxA >= minB).
        final TypedQuery<Long> query = createQuery(
                "SELECT COUNT(a) FROM AirControlArea a " +
                        "WHERE (SELECT MIN(c.latitude) FROM a.boundaries.coordinatesList c) <= :maxLat " +
                        "AND (SELECT MAX(c.latitude) FROM a.boundaries.coordinatesList c) >= :minLat " +
                        "AND (SELECT MIN(c.longitude) FROM a.boundaries.coordinatesList c) <= :maxLon " +
                        "AND (SELECT MAX(c.longitude) FROM a.boundaries.coordinatesList c) >= :minLon",
                Long.class);

        query.setParameter("minLat", boundaries.minLatitude());
        query.setParameter("maxLat", boundaries.maxLatitude());
        query.setParameter("minLon", boundaries.minLongitude());
        query.setParameter("maxLon", boundaries.maxLongitude());

        return query.getSingleResult() > 0;
    }

    private boolean postgreSqlOverlappingVerification(Boundaries boundaries) {
        // PostgreSQL path intentionally reuses the same semantics as H2 for now.
        // This keeps the use case stable and avoids depending on a PostGIS geometry column.
        return temporaryH2OverlappingVerification(boundaries);
    }

    @Override
    public boolean findOverlappingCoordinates(Boundaries boundaries) {
        if (isH2()) {
            return temporaryH2OverlappingVerification(boundaries);
        }

        return postgreSqlOverlappingVerification(boundaries);
    }

    @Override
    public void flush() {
        entityManager().flush();
    }

    @Override
    public void refresh(final AirControlArea entity) {
        entityManager().refresh(entity);
    }
}
