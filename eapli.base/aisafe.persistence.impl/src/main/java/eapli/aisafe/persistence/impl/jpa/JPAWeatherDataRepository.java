package eapli.aisafe.persistence.impl.jpa;

import java.util.ArrayList;
import java.util.List;

import eapli.aisafe.Application;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTOMapper;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;

public class JPAWeatherDataRepository
        extends JpaAutoTxRepository<WeatherData, Long, Long>
        implements WeatherDataRepository {

    public JPAWeatherDataRepository(final TransactionalContext autoTx) {

        super(autoTx, "id");
    }

    public JPAWeatherDataRepository(final String name) {
        super(name, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Iterable<WeatherData> saveAll(final Iterable<WeatherData> weatherData) {
        final List<WeatherData> saved = new ArrayList<>();
        for (final WeatherData wd : weatherData) {
            saved.add(save(wd));
        }
        return saved;
    }

    @Override
    public Iterable<WeatherData> findByDateAndAirControlArea(final LocalDate day, final Long areaCode) {
        if (day == null) {
            throw new IllegalArgumentException("Day cannot be null");
        }
        if (areaCode == null) {
            throw new IllegalArgumentException("Air control area code cannot be null");
        }

        final TypedQuery<WeatherData> query = createQuery(
                "SELECT wd FROM WeatherData wd "
                        + "WHERE wd.date.date = :day "
                        + "AND wd.ACA.areaCode = :areaCode",
                WeatherData.class);

        query.setParameter("day", day);
        query.setParameter("areaCode", areaCode);

        return query.getResultList();
    }

    @Override
    public Iterable<WeatherDataDTO> findAvailableWeatherDataForAcaAndFlightPlan(final Long acaId, final Long flightPlanId) {
        final TypedQuery<WeatherData> query = createQuery(
                "SELECT wd FROM WeatherData wd "
                        + "WHERE wd.ACA.areaCode = :acaId "
                        + "AND wd.id NOT IN (SELECT wdl.id FROM FlightPlan fp JOIN fp.weatherDataList wdl WHERE fp.id = :flightPlanId)",
                WeatherData.class);

        query.setParameter("acaId", acaId);
        query.setParameter("flightPlanId", flightPlanId);

        List<WeatherData> results = query.getResultList();
        List<WeatherDataDTO> dtos = new ArrayList<>();
        WeatherDataDTOMapper mapper = new WeatherDataDTOMapper();
        for (WeatherData wd : results) {
            dtos.add(mapper.toDTO(wd));
        }
        return dtos;
    }

    @Override
    public Iterable<WeatherData> findByIds(Iterable<Long> ids) {
        if (!ids.iterator().hasNext()) {
            return new ArrayList<>();
        }
        List<Long> idList = new ArrayList<>();
        ids.forEach(idList::add);

        final TypedQuery<WeatherData> query = createQuery(
                "SELECT wd FROM WeatherData wd WHERE wd.id IN :ids", WeatherData.class);
        query.setParameter("ids", idList);
        return query.getResultList();
    }
}
