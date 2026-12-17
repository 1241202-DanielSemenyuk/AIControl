package eapli.aisafe.persistence.impl.inmemory;

import java.util.ArrayList;
import java.util.List;

import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTOMapper;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.time.LocalDate;
import java.util.Objects;

public class InMemoryWeatherDataRepository
        extends InMemoryDomainRepository<WeatherData,Long>
        implements WeatherDataRepository {

    static {
        InMemoryInitializer.init();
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

        return match(weatherData -> day.equals(weatherData.date().date())
                && Objects.equals(weatherData.airControlArea().identity(), areaCode));
    }

    @Override
    public Iterable<WeatherDataDTO> findAvailableWeatherDataForAcaAndFlightPlan(Long acaId, Long flightPlanId) {
        List<WeatherDataDTO> dtos = new ArrayList<>();
        WeatherDataDTOMapper mapper = new WeatherDataDTOMapper();
        for (WeatherData wd : match(weatherData -> Objects.equals(weatherData.airControlArea().identity(), acaId))) {
            dtos.add(mapper.toDTO(wd));
        }
        return dtos;
    }

    @Override
    public Iterable<WeatherData> findByIds(Iterable<Long> ids) {
        java.util.Set<Long> idSet = new java.util.HashSet<>();
        ids.forEach(idSet::add);
        return match(wd -> idSet.contains(wd.identity()));
    }
}
