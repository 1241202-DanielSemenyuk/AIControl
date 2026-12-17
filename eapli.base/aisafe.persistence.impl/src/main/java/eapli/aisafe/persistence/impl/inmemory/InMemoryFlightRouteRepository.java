package eapli.aisafe.persistence.impl.inmemory;


import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.RouteCode;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.time.ZoneId;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

public class InMemoryFlightRouteRepository extends InMemoryDomainRepository<FlightRoute, Long>
        implements FlightRouteRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public boolean findSimilarRoutes(FlightRouteDTO dto) {
        if (dto == null || dto.activationDate == null || dto.startAirportId == null || dto.endAirportId == null) {
            return false;
        }

        final var actDate = dto.activationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final var deactDate = dto.deactivationDate == null ? null
                : dto.deactivationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final Set<String> dtoSchedules = normalizeSchedules(dto.scheduledRouteDates);

        return match(route -> Objects.equals(route.startAirport().identity(), dto.startAirportId)
                && Objects.equals(route.endAirport().identity(), dto.endAirportId)
                && route.activationDate().date().equals(actDate)
                && Objects.equals(route.deactivationDate() == null ? null : route.deactivationDate().date(), deactDate)
                && normalizeSchedules(route.scheduledRouteDates()).equals(dtoSchedules)).iterator().hasNext();
    }

    @Override
    public boolean findDuplicate(FlightRouteDTO dto) {
        if (dto == null || dto.activationDate == null || dto.startAirportId == null || dto.endAirportId == null) {
            return false;
        }

        final var actDate = dto.activationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final var deactDate = dto.deactivationDate == null ? null
                : dto.deactivationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final Set<String> dtoSchedules = normalizeSchedules(dto.scheduledRouteDates);

        return match(route -> Objects.equals(route.startAirport().identity(), dto.startAirportId)
                && Objects.equals(route.endAirport().identity(), dto.endAirportId)
                && route.activationDate().date().equals(actDate)
                && Objects.equals(route.deactivationDate() == null ? null : route.deactivationDate().date(), deactDate)
                && Objects.equals(route.loadType().value(), dto.loadType)
                && Objects.equals(route.routeType().value(), dto.routeType)
                && normalizeSchedules(route.scheduledRouteDates()).equals(dtoSchedules)).iterator().hasNext();
    }

    private Set<String> normalizeSchedules(final Iterable<?> schedules) {
        final Set<String> normalized = new HashSet<>();
        for (Object schedule : schedules) {
            if (schedule == null) {
                continue;
            }
            final String cleaned = Pattern.compile("[^A-Z0-9]+")
                    .matcher(schedule.toString().trim().toUpperCase())
                    .replaceAll(" ")
                    .trim();
            normalized.add(cleaned);
        }
        return normalized.stream().collect(Collectors.toSet());
    }

    @Override
    public long countByAirTransportCompanyId(final Long companyId) {
        if (companyId == null) {
            return 0L;
        }
        long count = 0L;
        final Iterable<FlightRoute> it = match(route -> route.airTransportCompany() != null
                && Objects.equals(route.airTransportCompany().identity(), companyId));
        for (final FlightRoute fr : it) {
            count++;
        }
        return count;
    }

    @Override
    public Optional<FlightRoute> ofRouteCode(RouteCode routeCode) {
        for (FlightRoute fr : match(e -> e.routeCode().equals(routeCode))) {
            return Optional.of(fr);
        }
        return Optional.empty();
    }
}
