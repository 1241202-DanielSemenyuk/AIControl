package eapli.aisafe.registeraircraftmodel.repositories;

import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.framework.domain.repositories.DomainRepository;

public interface AirCraftModelRepository extends DomainRepository<Long, AircraftModel> {

     boolean isUniqueCombination(String name,String manufacturer);

     Iterable<AircraftModel> findAllByIds(Iterable<Long> ids);
}
