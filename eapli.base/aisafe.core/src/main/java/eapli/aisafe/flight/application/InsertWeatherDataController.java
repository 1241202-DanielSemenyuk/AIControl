package eapli.aisafe.flight.application;

import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.Set;

/**
 * Use case controller for inserting weather data into a flight plan.
 * This class acts as a facade between the presentation layer and the
 * application services,
 * ensuring proper authorization and data validation before delegating
 * execution.
 */
@UseCaseController
public class InsertWeatherDataController {

    private final AuthorizationService authz;
    private final InsertWeatherDataService service;

    public InsertWeatherDataController(AuthorizationService authz, RepositoryFactory repositoryFactory) {
        this.authz = authz;
        this.service = new InsertWeatherDataService(repositoryFactory);
    }

    /**
     * Retrieves the summary of all flight plans in the DRAFT state for a given
     * flight designator.
     *
     * @param designator The unique flight designator string.
     * @return An iterable collection of FlightPlanSummaryDTO objects.
     * @throws IllegalArgumentException if the designator is null or empty.
     */
    public Iterable<FlightPlanSummaryDTO> getDraftFlightPlans(final String designator) {
        if (designator == null || designator.trim().isEmpty()) {
            throw new IllegalArgumentException("Designator cannot be null or empty.");
        }
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        return service.getDraftFlightPlans(designator.trim());
    }

    /**
     * Retrieves a list of all Air Control Areas (ACAs) available in the system.
     *
     * @return An iterable collection of AirControlAreaDTO objects containing the
     *         ACA identifiers and names.
     */
    public Iterable<AirControlAreaDTO> getAirControlAreas() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        return service.getAirControlAreas();
    }

    /**
     * Retrieves the available weather data for a specific Air Control Area that is
     * not yet associated
     * with the specified Flight Plan.
     *
     * @param acaId        The identifier of the Air Control Area.
     * @param flightPlanId The identifier of the Flight Plan.
     * @return An iterable collection of WeatherDataDTO objects.
     * @throws IllegalArgumentException if either the ACA ID or Flight Plan ID is
     *                                  null.
     */
    public Iterable<WeatherDataDTO> getWeatherDataForAcaAndFlightPlan(final Long acaId, final Long flightPlanId) {
        if (acaId == null) {
            throw new IllegalArgumentException("Air Control Area cannot be null.");
        }
        if (flightPlanId == null) {
            throw new IllegalArgumentException("Flight Plan cannot be null.");
        }
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        return service.getWeatherDataForAcaAndFlightPlan(acaId, flightPlanId);
    }

    /**
     * Adds the selected weather data entries to the specified flight plan.
     * This method orchestrates the assignment of WeatherData entities to a specific
     * FlightPlan.
     *
     * @param designator     The unique flight designator string.
     * @param flightPlanId   The identifier of the Flight Plan to update.
     * @param weatherDataIds A set of identifiers for the WeatherData entries to be
     *                       appended.
     * @throws IllegalArgumentException if any of the provided parameters are null,
     *                                  empty, or invalid.
     */
    public void addWeatherInformationToFlightPlan(final String designator, final Long flightPlanId,
            final Set<Long> weatherDataIds) {
        if (designator == null || designator.trim().isEmpty()) {
            throw new IllegalArgumentException("Designator cannot be null or empty.");
        }
        if (flightPlanId == null) {
            throw new IllegalArgumentException("Flight Plan cannot be null.");
        }
        if (weatherDataIds == null || weatherDataIds.isEmpty()) {
            throw new IllegalArgumentException("Weather Data cannot be null or empty.");
        }
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        service.addWeatherInformationToFlightPlan(designator.trim(), flightPlanId, weatherDataIds);
    }
}
