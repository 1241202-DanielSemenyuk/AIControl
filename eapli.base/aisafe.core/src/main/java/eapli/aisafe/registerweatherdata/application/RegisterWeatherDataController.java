package eapli.aisafe.registerweatherdata.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlAreaFactory;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.domain.services.AirControlAreaService;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.DTO.AirControlAreaDTO;
import eapli.aisafe.registerweatherdata.DTO.AirControlAreaDTOMapper;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.domain.WeatherDataFactory;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RegisterWeatherDataController {

    private final AuthorizationService authz;
    private final AirControlAreaRepository acaRepo;
    private final WeatherDataRepository wdRepo;
    private final TransactionalContext transaction;

    public RegisterWeatherDataController(final AuthorizationService authz, final RepositoryFactory repoFactory){
        this.transaction = repoFactory.newTransactionalContext();
        this.acaRepo = repoFactory.airControlAreas(transaction);
        this.wdRepo = repoFactory.weatherData(transaction);
        this.authz = authz;
    }

    public boolean registerWeatherData(double windSpeed, double windDir,
                                       LocalDate date, AirControlAreaDTO acaDTO, double lat1,
                                       double lon1, double lat2,double lon2){

        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.WEATHER_PERSON, AiSafeRoles.ADMIN);

        transaction.beginTransaction();

        Optional<AirControlArea> aca = acaRepo.ofIdentity(acaDTO.areaCode);

        try {

            WeatherDataFactory factory = new WeatherDataFactory(date, windSpeed, windDir, aca.get(), lat1, lon1, lat2, lon2);

            wdRepo.save(factory.build());

            transaction.commit();

        } catch (Exception e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }

        return true;

    }

    public List<AirControlAreaDTO> getAirControlAreas() {

        List<AirControlArea> areas = (List<AirControlArea>) acaRepo.findAll();

        AirControlAreaDTOMapper mapper  = new AirControlAreaDTOMapper();

        return mapper.toDTO(areas);

    }



}
