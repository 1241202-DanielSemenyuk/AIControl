package eapli.aisafe.persistence.impl.jpa;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import eapli.aisafe.Application;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

class JpaATCCollaboratorRepository extends JpaAutoTxRepository<ATCCollaborator, Long, Long> implements ATCCollaboratorRepository {

    public JpaATCCollaboratorRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaATCCollaboratorRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Optional<ATCCollaborator> findByEmail(final String email) {
        final Map<String, Object> params = new HashMap<>();
        params.put("email", EmailAddress.valueOf(email));

        // Join to userProfile embedded id and compare
        return matchOne("e.userProfile.email = :email", params);
    }

    @Override
    public Iterable<ATCCollaborator> findActiveByCompany(AirTransportCompany company, int page, int limit) {

        // Navegação de caminho implícita recomendada pela EAPLI
        // O IDE pode sublinhar o "active", mas é um falso positivo devido ao JAR da framework.
        final TypedQuery<ATCCollaborator> query = entityManager().createQuery(
                "SELECT e FROM ATCCollaborator e " +
                        "WHERE e.airTransportCompany = :company " +
                        "AND e.userProfile.systemUser.active = true",
                ATCCollaborator.class);

        query.setParameter("company", company);

        query.setFirstResult(page * limit);
        query.setMaxResults(limit);

        return query.getResultList();
    }
}