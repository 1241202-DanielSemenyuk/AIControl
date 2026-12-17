package eapli.aisafe.persistence.impl.jpa;

import java.util.Optional;

import eapli.aisafe.Application;
import eapli.aisafe.flightRoute.DTO.FlightRouteDTO;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.LoadType;
import eapli.aisafe.flightRoute.domain.RouteType;
import eapli.aisafe.flightRoute.domain.RouteCode;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Pattern;
import java.time.ZoneId;
import java.time.LocalDate;

public class JpaFlightRouteRepository extends JpaAutoTxRepository<FlightRoute, Long, Long>
        implements FlightRouteRepository {

    public JpaFlightRouteRepository(final TransactionalContext autoTx) {
        super(autoTx, "routeCode");
    }

    public JpaFlightRouteRepository(final String name) {
        super(name, Application.settings().getExtendedPersistenceProperties(), "routeCode");
    }

    @Override
    public boolean findSimilarRoutes(FlightRouteDTO dto) {
        final LocalDate activationDate = dto.activationDate == null ? null
                : dto.activationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final LocalDate deactivationDate = dto.deactivationDate == null ? null
                : dto.deactivationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        final TypedQuery<FlightRoute> query;
        if (deactivationDate == null) {
            query = entityManager().createQuery(
                    "SELECT fr FROM FlightRoute fr " +
                            "WHERE fr.startAirport.id = :startId " +
                            "AND fr.endAirport.id = :endId " +
                            "AND fr.activationDate.date = :actDate " +
                            "AND fr.deactivationDate IS NULL",
                    FlightRoute.class);
        } else {
            query = entityManager().createQuery(
                    "SELECT fr FROM FlightRoute fr " +
                            "WHERE fr.startAirport.id = :startId " +
                            "AND fr.endAirport.id = :endId " +
                            "AND fr.activationDate.date = :actDate " +
                            "AND fr.deactivationDate.date = :deactDate",
                    FlightRoute.class);
            query.setParameter("deactDate", deactivationDate);
        }

        query.setParameter("startId", dto.startAirportId);
        query.setParameter("endId", dto.endAirportId);
        query.setParameter("actDate", activationDate);

        final List<FlightRoute> candidates = query.getResultList();

        return candidates.stream().anyMatch(fr -> sameSchedules(fr.scheduledRouteDates(), dto.scheduledRouteDates));
    }

    @Override
    public boolean findDuplicate(FlightRouteDTO dto) {
        final LocalDate activationDate = dto.activationDate == null ? null
                : dto.activationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final LocalDate deactivationDate = dto.deactivationDate == null ? null
                : dto.deactivationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        final TypedQuery<FlightRoute> query;
        if (deactivationDate == null) {
            query = entityManager().createQuery(
                    "SELECT fr FROM FlightRoute fr " +
                            "WHERE fr.startAirport.id = :startId " +
                            "AND fr.endAirport.id = :endId " +
                            "AND fr.activationDate.date = :actDate " +
                            "AND fr.deactivationDate IS NULL " +
                            "AND fr.loadType = :lType " +
                            "AND fr.routeType = :rType",
                    FlightRoute.class);
        } else {
            query = entityManager().createQuery(
                    "SELECT fr FROM FlightRoute fr " +
                            "WHERE fr.startAirport.id = :startId " +
                            "AND fr.endAirport.id = :endId " +
                            "AND fr.activationDate.date = :actDate " +
                            "AND fr.deactivationDate.date = :deactDate " +
                            "AND fr.loadType = :lType " +
                            "AND fr.routeType = :rType",
                    FlightRoute.class);
            query.setParameter("deactDate", deactivationDate);
        }

        query.setParameter("startId", dto.startAirportId);
        query.setParameter("endId", dto.endAirportId);
        query.setParameter("actDate", activationDate);
        query.setParameter("lType", new LoadType(LoadType.Type.valueOf(dto.loadType.trim().toUpperCase())));
        query.setParameter("rType", new RouteType(RouteType.Type.valueOf(dto.routeType.trim().toUpperCase())));

        final List<FlightRoute> candidates = query.getResultList();

        return candidates.stream().anyMatch(fr -> sameSchedules(fr.scheduledRouteDates(), dto.scheduledRouteDates));
    }

    private boolean sameSchedules(final List<eapli.aisafe.flightRoute.domain.Schedule> entitySchedules,
            final List<String> dtoSchedules) {
        if (entitySchedules == null || dtoSchedules == null) {
            return entitySchedules == null && dtoSchedules == null;
        }

        final Set<String> entity = entitySchedules.stream()
                .filter(Objects::nonNull)
                .map(this::scheduleKey)
                .collect(Collectors.toSet());
        final Set<String> dtoSet = dtoSchedules.stream()
                .filter(Objects::nonNull)
                .map(this::normalizeScheduleString)
                .collect(Collectors.toSet());

        return entity.equals(dtoSet);
    }

    private String scheduleKey(final eapli.aisafe.flightRoute.domain.Schedule schedule) {
        return schedule.weekDay().name() + "|" + schedule.hour() + "|" + schedule.minute();
    }

    private String normalizeScheduleString(final String value) {
        if (value == null) {
            return null;
        }

        final String normalized = value.trim().toUpperCase();
        final String cleaned = Pattern.compile("[^A-Z0-9]+")
                .matcher(normalized)
                .replaceAll(" ")
                .trim();
        final String[] parts = cleaned.split("\\s+");
        if (parts.length < 3) {
            return cleaned;
        }

        return parts[0] + "|" + Integer.parseInt(parts[1]) + "|" + Integer.parseInt(parts[2]);
    }

    @Override
    public long countByAirTransportCompanyId(final Long companyId) {
        if (companyId == null) {
            return 0L;
        }
        final TypedQuery<Long> q = createQuery(
                "SELECT COUNT(fr) FROM FlightRoute fr WHERE fr.airTransportCompany.id = :companyId",
                Long.class);
        final Long result = q.setParameter("companyId", companyId).getSingleResult();
        return result == null ? 0L : result;
    }

    @Override
    public Optional<FlightRoute> ofRouteCode(RouteCode routeCode) {
        final TypedQuery<FlightRoute> q = createQuery("SELECT f FROM FlightRoute f WHERE f.routeCode = :routeCode", FlightRoute.class);
        q.setParameter("routeCode", routeCode);
        return q.getResultStream().findFirst();
    }
}
