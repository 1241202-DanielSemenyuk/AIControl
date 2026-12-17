package eapli.aisafe.consultweatherdata.application;

import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTOMapper;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTOMapper;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.util.List;

public class ConsultWeatherDataController {

    private final AuthorizationService authz;
    private final AirControlAreaRepository areaRepo;
    private final WeatherDataRepository weatherRepo;

    public ConsultWeatherDataController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        this.areaRepo = repoFactory.airControlAreas();
        this.weatherRepo = repoFactory.weatherData();
    }

    public List<AirControlAreaDTO> getAirControlAreas() {
        authz.ensureAuthenticatedUserHasAnyOf(
                AiSafeRoles.WEATHER_PERSON,
                AiSafeRoles.PILOT,
                AiSafeRoles.FLIGHT_CONTROL_OPERATOR,
                AiSafeRoles.ADMIN);

        final AirControlAreaDTOMapper mapper = new AirControlAreaDTOMapper();
        return mapper.toDTO(areaRepo.findAll());
    }

    public List<WeatherDataDTO> consultWeatherData(final LocalDate day, final Long areaCode) {
        if (day == null) {
            throw new IllegalArgumentException("The day cannot be null");
        }
        if (areaCode == null) {
            throw new IllegalArgumentException("The air control area code cannot be null");
        }

        authz.ensureAuthenticatedUserHasAnyOf(
                AiSafeRoles.WEATHER_PERSON,
                AiSafeRoles.PILOT,
                AiSafeRoles.FLIGHT_CONTROL_OPERATOR,
                AiSafeRoles.ADMIN);

        if (areaRepo.ofIdentity(areaCode).isEmpty()) {
            throw new IllegalArgumentException("Air control area " + areaCode + " does not exist.");
        }

        final Iterable<WeatherData> weatherData = weatherRepo.findByDateAndAirControlArea(day, areaCode);
        final WeatherDataDTOMapper mapper = new WeatherDataDTOMapper();
        return mapper.toDTO(weatherData);
    }
}
