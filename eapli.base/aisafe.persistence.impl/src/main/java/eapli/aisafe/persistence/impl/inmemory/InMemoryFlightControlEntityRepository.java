package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.registercollaborator.domain.FlightControlOperator;
import eapli.aisafe.registercollaborator.repositories.FlightControlEntityRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory repository implementation for FlightControlOperator aggregate.
 */
public class InMemoryFlightControlEntityRepository extends InMemoryDomainRepository<FlightControlOperator, Long>
        implements FlightControlEntityRepository {

    @Override
    public Iterable<FlightControlOperator> findActiveByArea(AirControlArea area, int page, int limit) {
        // 1. Usa o 'match' nativo da framework EAPLI para filtrar na memória RAM
        Iterable<FlightControlOperator> allActive = match(e ->
                e.airControlArea().equals(area) && e.userProfile().isActive()
        );

        // 2. Simula a paginação da base de dados transformando o Iterable numa Lista
        List<FlightControlOperator> list = new ArrayList<>();
        allActive.forEach(list::add);

        // 3. Calcula os limites de forma segura para evitar IndexOutOfBoundsException
        int start = Math.min(page * limit, list.size());
        int end = Math.min(start + limit, list.size());

        return list.subList(start, end);
    }

    static {
        InMemoryInitializer.init();
    }
}