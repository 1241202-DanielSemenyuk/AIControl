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
package eapli.aisafe.persistence.impl.jpa;

import eapli.aisafe.Application;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registercollaborator.repositories.ATCCollaboratorRepository;
import eapli.aisafe.registercollaborator.repositories.FlightControlEntityRepository;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.jpa.JpaAutoTxUserRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;

/**
 *
 * Created by nuno on 21/03/16.
 */
public class JpaRepositoryFactory implements RepositoryFactory {

    @Override
    public UserRepository users(final TransactionalContext autoTx) {
        return new JpaAutoTxUserRepository(autoTx);
    }

    @Override
    public UserRepository users() {
        return new JpaAutoTxUserRepository(Application.settings().getPersistenceUnitName(),
                Application.settings().getExtendedPersistenceProperties());
    }

    @Override
    public UserProfileRepository userProfiles(final TransactionalContext autoTx) {
        return new JpaUserProfileRepository(autoTx);
    }

    @Override
    public UserProfileRepository userProfiles() {
        return new JpaUserProfileRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AISafeDomainRepository aisafeDomains(final TransactionalContext autoTx) {
        return new JpaAISafeDomainRepository(autoTx);
    }

    @Override
    public AISafeDomainRepository aisafeDomains() {
        return new JpaAISafeDomainRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AirControlAreaRepository airControlAreas(final TransactionalContext autoTx) {
        return new JpaAirControlAreaRepository(autoTx);
    }

    @Override
    public AirControlAreaRepository airControlAreas() {
        return new JpaAirControlAreaRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AirportRepository airports(final TransactionalContext autoTx) {
        return new JpaAirportRepository(autoTx);
    }

    @Override
    public AirportRepository airports() {
        return new JpaAirportRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AirTransportCompanyRepository airTransportCompanies(TransactionalContext autoTx) {
        return new JpaAirTransportCompanyRepository(autoTx);
    }

    @Override
    public AirTransportCompanyRepository airTransportCompanies() {
        return new JpaAirTransportCompanyRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public EngineModelRepository engineModels(final TransactionalContext autoTx) {
        return new JpaEngineModelRepository(autoTx);
    }

    @Override
    public EngineModelRepository engineModels() {
        return new JpaEngineModelRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public ManufacturerRepository manufacturers(final TransactionalContext autoTx) {
        return new JpaManufacturerRepository(autoTx);
    }

    @Override
    public ManufacturerRepository manufacturers() {
        return new JpaManufacturerRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public CountryRepository countries(final TransactionalContext autoTx) {
        return new JpaCountryRepository(autoTx);
    }

    @Override
    public CountryRepository countries() {
        return new JpaCountryRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AircraftRepository aircrafts(final TransactionalContext autoTx) {
        return new JpaAircraftRepository(autoTx);
    }

    @Override
    public AircraftRepository aircrafts() {
        return new JpaAircraftRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public FlightRepository flights(final TransactionalContext autoTx) {
        return new JpaFlightRepository(autoTx);
    }

    @Override
    public FlightRepository flights() {
        return new JpaFlightRepository(Application.settings().getPersistenceUnitName());
    }

    /**
     * Creates a WeatherDataRepository with the given transactional context
     *
     * @param autoTx the transactional context to enroll
     * @return a new WeatherDataRepository instance
     */
    @Override
    public WeatherDataRepository weatherData(TransactionalContext autoTx) {
        return new JPAWeatherDataRepository(autoTx);
    }

    /**
     * Creates a WeatherDataRepository in auto transaction mode
     *
     * @return a new WeatherDataRepository instance
     */
    @Override
    public WeatherDataRepository weatherData() {
        return new JPAWeatherDataRepository(Application.settings().getPersistenceUnitName());
    }

    /**
     * Creates a WeatherDataRepository with the given transactional context
     *
     * @param autoTx the transactional context to enroll
     * @return a new WeatherDataRepository instance
     */
    @Override
    public AirCraftModelRepository aircraftModels(TransactionalContext autoTx) {
        return new JPAAircraftModelRepository(autoTx);
    }

    /**
     * Creates a WeatherDataRepository in auto transaction mode
     *
     * @return a new WeatherDataRepository instance
     */
    @Override
    public AirCraftModelRepository aircraftModels() {
        return new JPAAircraftModelRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public TransactionalContext newTransactionalContext() {
        return JpaAutoTxRepository.buildTransactionalContext(Application.settings().getPersistenceUnitName(),
                Application.settings().getExtendedPersistenceProperties());
    }

    @Override
    public FlightControlEntityRepository flightControlEntities(TransactionalContext autoTx) {
        return new JpaFlightControlEntityRepository(autoTx);
    }

    @Override
    public FlightControlEntityRepository flightControlEntities() {
        return new JpaFlightControlEntityRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public ATCCollaboratorRepository atcCollaborators(TransactionalContext autoTx) {
        return new JpaATCCollaboratorRepository(autoTx);
    }

    @Override
    public ATCCollaboratorRepository atcCollaborators() {
        return new JpaATCCollaboratorRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public FlightRouteRepository flightRoutes(TransactionalContext autoTx) {
        return new JpaFlightRouteRepository(autoTx);
    }

    @Override
    public FlightRouteRepository flightRoutes() {
        return new JpaFlightRouteRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public PilotRepository pilots(final TransactionalContext autoTx) {
        return new JpaPilotRepository(autoTx);
    }

    @Override
    public PilotRepository pilots() {
        return new JpaPilotRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public FlightSimulationReportRepository simulationReports(TransactionalContext autoTx) {
        return new JpaFlightSimulatorReportRepository(autoTx);
    }

    @Override
    public FlightSimulationReportRepository simulationReports() {
        return new JpaFlightSimulatorReportRepository(Application.settings().getPersistenceUnitName());
    }

}
