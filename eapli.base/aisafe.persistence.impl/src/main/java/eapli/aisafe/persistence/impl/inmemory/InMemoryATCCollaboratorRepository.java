package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.registercollaborator.domain.ATCCollaborator;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryATCCollaboratorRepository extends InMemoryDomainRepository<ATCCollaborator, Long> implements ATCCollaboratorRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Iterable<ATCCollaborator> findActiveByCompany(AirTransportCompany company, int page, int limit) {
        // 1. Usa o 'match' nativo da framework EAPLI para filtrar na memória RAM
        Iterable<ATCCollaborator> allActive = match(e -> e.airTransportCompany().equals(company) && e.userProfile().isActive());

        // 2. Simula a paginação da base de dados transformando o Iterable numa Lista
        List<ATCCollaborator> list = new ArrayList<>();
        allActive.forEach(list::add);

        // 3. Calcula os limites de forma segura para evitar IndexOutOfBoundsException
        int start = Math.min(page * limit, list.size());
        int end = Math.min(start + limit, list.size());

        return list.subList(start, end);
    }

    @Override
    public Optional<ATCCollaborator> findByEmail(final String email) {
        return matchOne(e -> e.userProfile().identity().equalsIgnoreCase(email));
    }
}