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
package eapli.aisafe.infrastructure.persistence;

import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airportmanagement.repositories.AirportRepository;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.flight.repositories.FlightRepository;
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
/**
 * @author Paulo Gandra Sousa
 *
 */
public interface RepositoryFactory {

    AirCraftModelRepository aircraftModels(TransactionalContext autoTx);

    AirCraftModelRepository aircraftModels();

    /**
     * factory method to create a transactional context to use in the repositories
     *
     * @return
     */
    TransactionalContext newTransactionalContext();

    /**
     *
     * @param autoTx
     *            the transactional context to enrol
     * @return
     */
    UserRepository users(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    UserRepository users();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    UserProfileRepository userProfiles(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    UserProfileRepository userProfiles();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    AISafeDomainRepository aisafeDomains(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    AISafeDomainRepository aisafeDomains();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    AirControlAreaRepository airControlAreas(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    AirControlAreaRepository airControlAreas();

    /**
     * @param autoTx the transactional context to enroll
     * @return
     */
    AirportRepository airports(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     * @return
     */
    AirportRepository airports();
    
    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    AirTransportCompanyRepository airTransportCompanies(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     * @return
     */
    AirTransportCompanyRepository airTransportCompanies();

    EngineModelRepository engineModels(TransactionalContext autoTx);

    EngineModelRepository engineModels();

    ManufacturerRepository manufacturers(TransactionalContext autoTx);

    ManufacturerRepository manufacturers();

    CountryRepository countries(TransactionalContext autoTx);

    CountryRepository countries();

    AircraftRepository aircrafts(TransactionalContext autoTx);

    AircraftRepository aircrafts();

    FlightRepository flights(TransactionalContext autoTx);

    FlightRepository flights();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    WeatherDataRepository weatherData(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     * @return
     */
    WeatherDataRepository  weatherData();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    FlightControlEntityRepository flightControlEntities(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    FlightControlEntityRepository flightControlEntities();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    ATCCollaboratorRepository atcCollaborators(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    ATCCollaboratorRepository atcCollaborators();

    FlightRouteRepository flightRoutes(TransactionalContext autoTx);

    FlightRouteRepository flightRoutes();

    /**
     * @param autoTx the transactional context to enroll
     * @return a PilotRepository instance enrolled in the given transactional context
     */
    PilotRepository pilots(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return a PilotRepository instance in auto-tx mode
     */
    PilotRepository pilots();


    FlightSimulationReportRepository simulationReports(TransactionalContext autoTx);

    FlightSimulationReportRepository simulationReports();
}
