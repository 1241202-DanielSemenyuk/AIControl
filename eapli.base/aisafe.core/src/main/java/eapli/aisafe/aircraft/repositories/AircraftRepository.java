package eapli.aisafe.aircraft.repositories;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

import eapli.aisafe.airtransportcompany.domain.ICAOCompanyCode;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.registeraircraftmodel.domain.ModelName;

/**
 * Repository interface for managing {@link Aircraft} entities.
 * <p>
 * Provides methods for persisting, locking, and querying aircraft data.
 * The custom query methods strictly enforce tenant data isolation by requiring
 * the {@link ICAOCompanyCode} parameter, ensuring queries are scoped to a
 * specific company.
 * </p>
 */
public interface AircraftRepository extends DomainRepository<AircraftRegistration, Aircraft>,
        LockableDomainRepository<AircraftRegistration, Aircraft> {
    /**
     * Retrieves all aircraft associated with a specific air transport company.
     *
     * @param company the air transport company.
     * @return an iterable collection of aircraft belonging to the company.
     */
    Iterable<Aircraft> getAircraftsPerCompany(AirTransportCompany company);

    /**
     * Finds aircraft belonging to a specific company, filtered by model name and
     * maker name.
     *
     * @param icao      the ICAO code of the company.
     * @param makerName the name of the manufacturer.
     * @param modelName the name of the aircraft model.
     * @return an iterable collection of matching aircraft.
     */
    Iterable<Aircraft> findByCompanyIcaoAndModelName(ICAOCompanyCode icao, ManufacturerName makerName,
            ModelName modelName);

    /**
     * Finds aircraft belonging to a specific company, filtered by manufacturer
     * name.
     *
     * @param icao      the ICAO code of the company.
     * @param makerName the name of the manufacturer.
     * @return an iterable collection of matching aircraft.
     */
    Iterable<Aircraft> findByCompanyIcaoAndMakerName(ICAOCompanyCode icao, ManufacturerName makerName);

    /**
     * Finds aircraft belonging to a specific company, filtered by passenger
     * capacity.
     *
     * @param icao     the ICAO code of the company.
     * @param capacity the required passenger capacity.
     * @return an iterable collection of matching aircraft.
     */
    Iterable<Aircraft> findByCompanyIcaoAndCapacity(ICAOCompanyCode icao, int capacity);

    /**
     * Finds aircraft belonging to a specific company, filtered by aircraft age.
     *
     * @param icao the ICAO code of the company.
     * @param age  the required age of the aircraft.
     * @return an iterable collection of matching aircraft.
     */
    Iterable<Aircraft> findByCompanyIcaoAndAge(ICAOCompanyCode icao, int age);
}