package eapli.aisafe.flightRoute.repositories;

import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.RouteCode;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

import java.util.Optional;

public interface FlightRouteRepository
                extends DomainRepository<Long, FlightRoute>, LockableDomainRepository<Long, FlightRoute> {

        boolean findSimilarRoutes(FlightRouteDTO dto);

        boolean findDuplicate(FlightRouteDTO dto);

        long countByAirTransportCompanyId(Long companyId);

        Optional<FlightRoute> ofRouteCode(RouteCode routeCode);
}
