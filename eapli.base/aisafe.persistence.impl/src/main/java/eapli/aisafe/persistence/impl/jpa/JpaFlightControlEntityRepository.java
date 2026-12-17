package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.registercollaborator.domain.FlightControlOperator;
import eapli.aisafe.registercollaborator.repositories.FlightControlEntityRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

/**
 * JPA repository implementation for FlightControlOperator aggregate.
 */
class JpaFlightControlEntityRepository extends JpaAutoTxRepository<FlightControlOperator, Long, Long> implements FlightControlEntityRepository {

    public JpaFlightControlEntityRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaFlightControlEntityRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @SuppressWarnings("JpaQlInspection")
    @Override
    public Iterable<FlightControlOperator> findActiveByArea(AirControlArea area, int page, int limit) {

        final TypedQuery<FlightControlOperator> query = entityManager().createQuery(
                "SELECT e FROM FlightControlOperator e " +
                        "WHERE e.airControlArea = :area " +
                        "AND e.userProfile.systemUser.active = true",
                FlightControlOperator.class);

        query.setParameter("area", area);

        // Paginação para evitar sobrecarga de memória
        query.setFirstResult(page * limit);
        query.setMaxResults(limit);

        return query.getResultList();
    }
}