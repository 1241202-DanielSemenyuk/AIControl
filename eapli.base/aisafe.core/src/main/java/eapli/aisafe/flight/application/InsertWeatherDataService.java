package eapli.aisafe.flight.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTOMapper;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.domain.repositories.TransactionalContext;

import java.util.*;

/**
 * Application service for managing the insertion of weather data into flight
 * plans.
 * This service handles the business transactions, interacts with repositories,
 * and ensures that operations are performed within an atomic transactional
 * context.
 */
@UseCaseController
public class InsertWeatherDataService {

    private final FlightRepository flightRepo;
    private final AirControlAreaRepository acaRepo;
    private final WeatherDataRepository weatherDataRepo;
    private final TransactionalContext tx;
    private final AirControlAreaDTOMapper acaMapper;

    public InsertWeatherDataService(RepositoryFactory repositoryFactory) {
        this.tx = repositoryFactory.newTransactionalContext();
        this.flightRepo = repositoryFactory.flights(tx);
        this.acaRepo = repositoryFactory.airControlAreas(tx);
        this.weatherDataRepo = repositoryFactory.weatherData(tx);
        this.acaMapper = new AirControlAreaDTOMapper();
    }

    /**
     * Finds and returns a collection of flight plans in the DRAFT state that belong
     * to the given flight.
     *
     * @param designator The unique flight designator string.
     * @return An iterable of FlightPlanSummaryDTO representing draft flight plans.
     */
    public Iterable<FlightPlanSummaryDTO> getDraftFlightPlans(final String designator) {
        return flightRepo.findDraftFlightPlansByDesignator(new FlightDesignator(designator));
    }

    /**
     * Retrieves all available Air Control Areas from the repository and converts
     * them to DTOs.
     *
     * @return An iterable of AirControlAreaDTO.
     */
    public Iterable<AirControlAreaDTO> getAirControlAreas() {
        Iterable<AirControlArea> areas = acaRepo.findAll();
        List<AirControlAreaDTO> dtoList = new ArrayList<>();
        for (AirControlArea aca : areas) {
            dtoList.add(acaMapper.toDTO(aca));
        }
        return dtoList;
    }

    /**
     * Fetches weather data that falls within a specific Air Control Area and is not
     * already associated
     * with the specified flight plan.
     *
     * @param acaId        The identifier of the Air Control Area.
     * @param flightPlanId The identifier of the target Flight Plan.
     * @return An iterable of WeatherDataDTO.
     */
    public Iterable<WeatherDataDTO> getWeatherDataForAcaAndFlightPlan(final Long acaId, final Long flightPlanId) {
        return weatherDataRepo.findAvailableWeatherDataForAcaAndFlightPlan(acaId, flightPlanId);
    }

    /**
     * Persists the mapping of selected weather data entries to a specific flight
     * plan.
     * This operation is fully transactional; if an error occurs, the database
     * transaction is rolled back.
     *
     * @param designator     The flight designator string.
     * @param flightPlanId   The identifier of the target Flight Plan.
     * @param weatherDataIds The set of WeatherData identifiers to assign.
     * @throws RuntimeException if the transaction fails or entities are not found.
     */
    public void addWeatherInformationToFlightPlan(final String designator, final Long flightPlanId,
            final Set<Long> weatherDataIds) {
        this.tx.beginTransaction();
        try {
            Flight flight = flightRepo.findByDesignator(new FlightDesignator(designator))
                    .orElseThrow(() -> new IllegalArgumentException("Flight not found."));

            Set<WeatherData> weatherDataSet = new HashSet<>();
            for (WeatherData wd : weatherDataRepo.findByIds(weatherDataIds)) {
                weatherDataSet.add(wd);
            }

            if (weatherDataSet.isEmpty() && !weatherDataIds.isEmpty()) {
                throw new IllegalArgumentException("No Weather Data could be found with the provided IDs.");
            }

            flight.addWeatherInformation(flightPlanId, weatherDataSet);

            flightRepo.save(flight);
            this.tx.commit();
        } catch (Exception ex) {
            this.tx.rollback();
            throw new RuntimeException("Failed to add weather information", ex);
        }
    }
}
