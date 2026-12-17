package eapli.aisafe.registerweatherdata.repositories;

import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

import java.time.LocalDate;

public interface WeatherDataRepository extends DomainRepository<Long, WeatherData>, LockableDomainRepository<Long, WeatherData> {
	/**
	 * Persist a batch of WeatherData instances. Implementations may choose to
	 * perform an optimized batch insert or iterate and persist each element.
	 *
	 * @param weatherData iterable of WeatherData to persist
	 * @return iterable of persisted WeatherData instances
	 */
	Iterable<WeatherData> saveAll(Iterable<WeatherData> weatherData);

	/**
	 * Finds weather data registered for the selected day and air control area.
	 *
	 * @param day selected day
	 * @param areaCode selected air control area identifier
	 * @return matching weather data records
	 */
	Iterable<WeatherData> findByDateAndAirControlArea(LocalDate day, Long areaCode);

	/**
	 * Finds weather data for an Air Control Area excluding the data already associated with a Flight Plan.
	 *
	 * @param acaId the ID of the Air Control Area
	 * @param flightPlanId the ID of the Flight Plan
	 * @return iterable of weather data DTOs
	 */
	Iterable<WeatherDataDTO> findAvailableWeatherDataForAcaAndFlightPlan(Long acaId, Long flightPlanId);

	/**
	 * Finds all weather data matching the given IDs.
	 * 
	 * @param ids the IDs to match
	 * @return matching weather data records
	 */
	Iterable<WeatherData> findByIds(Iterable<Long> ids);
}
