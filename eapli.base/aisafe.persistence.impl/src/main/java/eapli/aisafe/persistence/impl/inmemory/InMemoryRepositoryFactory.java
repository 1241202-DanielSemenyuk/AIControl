/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package eapli.aisafe.persistence.impl.inmemory;

import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.registercollaborator.repositories.FlightControlEntityRepository;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;
import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.inmemory.InMemoryUserRepository;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;

/**
 *
 * Created by nuno on 20/03/16.
 */
public class InMemoryRepositoryFactory implements RepositoryFactory {

	@Override
	public UserRepository users(final TransactionalContext tx) {
		final var repo = new InMemoryUserRepository();
		// ensure we have at least an admin to be able to use the application
		final var userBuilder = UserBuilderHelper.builder();
		userBuilder.withUsername("poweruser").withPassword(System.getenv("AICONTROL_DEMO_PASSWORD")).withName("joe", "power")
				.withEmail("joe@email.org").withRoles(AiSafeRoles.ADMIN);
		final var newUser = userBuilder.build();
		repo.save(newUser);
		return repo;
	}

	@Override
	public UserRepository users() {
		return users(null);
	}

	@Override
	public UserProfileRepository userProfiles(final TransactionalContext autoTx) {
		return new InMemoryUserProfileRepository();
	}

	@Override
	public UserProfileRepository userProfiles() {
		return userProfiles(null);
	}

	@Override
	public AISafeDomainRepository aisafeDomains(final TransactionalContext autoTx) {
		return new InMemoryAISafeDomainRepository();
	}

	@Override
	public AISafeDomainRepository aisafeDomains() {
		return aisafeDomains(null);
	}

	@Override
	public AirControlAreaRepository airControlAreas(final TransactionalContext autoTx) {
		return new InMemoryAirControlAreaRepository();
	}

	@Override
	public AirControlAreaRepository airControlAreas() {
		return airControlAreas(null);
	}

	@Override
	public AirportRepository airports(final TransactionalContext autoTx) {
		return new InMemoryAirportRepository();
	}

	@Override
	public AirportRepository airports() {
		return airports(null);
	}

	@Override
	public AirTransportCompanyRepository airTransportCompanies(TransactionalContext autoTx) {
		return new InMemoryAirTransportCompanyRepository();
	}

	@Override
	public AirTransportCompanyRepository airTransportCompanies() {
		return airTransportCompanies(null);
	}

	@Override
	public EngineModelRepository engineModels(final TransactionalContext autoTx) {
		return new InMemoryEngineModelRepository();
	}

	@Override
	public EngineModelRepository engineModels() {
		return engineModels(null);
	}

	@Override
	public ManufacturerRepository manufacturers(final TransactionalContext autoTx) {
		return new InMemoryManufacturerRepository();
	}

	@Override
	public ManufacturerRepository manufacturers() {
		return manufacturers(null);
	}

	@Override
	public CountryRepository countries(final TransactionalContext autoTx) {
		return new InMemoryCountryRepository();
	}

	@Override
	public CountryRepository countries() {
		return countries(null);
	}

	@Override
	public AircraftRepository aircrafts(final TransactionalContext autoTx) {
		return new InMemoryAircraftRepository();
	}

	@Override
	public AircraftRepository aircrafts() {
		return aircrafts(null);
	}

	@Override
	public AirCraftModelRepository aircraftModels(final TransactionalContext autoTx) {
		return new InMemoryAircraftModelRepository();
	}

	@Override
	public AirCraftModelRepository aircraftModels() {
		return aircraftModels(null);
	}

	@Override
	public FlightRepository flights(final TransactionalContext autoTx) {
		return new InMemoryFlightRepository();
	}

	@Override
	public FlightRepository flights() {
		return flights(null);
	}

	/**
	 *
	 * @param autoTx the transactional context to enroll
	 * @return
	 */
	@Override
	public WeatherDataRepository weatherData(TransactionalContext autoTx) {
		return new InMemoryWeatherDataRepository();
	}

	/**
	 * repository will be created in auto transaction mode
	 *
	 * @return
	 */
	@Override
	public WeatherDataRepository weatherData() {
		return weatherData(null);
	}

	@Override
	public FlightControlEntityRepository flightControlEntities(TransactionalContext autoTx) {
		return new InMemoryFlightControlEntityRepository();
	}

	@Override
	public FlightControlEntityRepository flightControlEntities() {
		return flightControlEntities(null);
	}

	@Override
	public ATCCollaboratorRepository atcCollaborators(TransactionalContext autoTx) {
		return new InMemoryATCCollaboratorRepository();
	}

	@Override
	public ATCCollaboratorRepository atcCollaborators() {
		return atcCollaborators(null);
	}

	@Override
	public FlightRouteRepository flightRoutes(TransactionalContext autoTx) {
		return new InMemoryFlightRouteRepository();
	}

	@Override
	public FlightRouteRepository flightRoutes() {
		return flightRoutes(null);
	}

	@Override
	public PilotRepository pilots(TransactionalContext autoTx) {
		return new InMemoryPilotRepository();
	}

	@Override
	public PilotRepository pilots() {
		return pilots(null);
	}

	@Override
	public FlightSimulationReportRepository simulationReports(TransactionalContext autoTx) {
		return new InMemoryFlightSimulationReportRepository();
	}

	@Override
	public FlightSimulationReportRepository simulationReports() {
		return simulationReports(null);
	}

	@Override
	public TransactionalContext newTransactionalContext() {
		// in memory does not support transactions...
		return null;
	}

}
