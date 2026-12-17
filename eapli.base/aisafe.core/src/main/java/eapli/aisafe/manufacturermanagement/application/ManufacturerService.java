package eapli.aisafe.manufacturermanagement.application;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.CountryName;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.framework.domain.repositories.TransactionalContext;

/**
 * Domain service for managing manufacturers.
 */
public class ManufacturerService {
    private final ManufacturerRepository manufacturerRepo;
    private final CountryRepository countryRepo;
    private final TransactionalContext tx;

    public ManufacturerService(final ManufacturerRepository manufacturerRepo,
                               final CountryRepository countryRepo,
                               final TransactionalContext tx) {
        this.manufacturerRepo = manufacturerRepo;
        this.countryRepo = countryRepo;
        this.tx = tx;
    }

    /**
     * Registers a new manufacturer in the system.
     *
     * @param manufacturerName the name of the manufacturer.
     * @param countryName      the name of the country.
     * @return the saved manufacturer.
     * @throws IllegalStateException    if the manufacturer already exists.
     * @throws IllegalArgumentException if the country does not exist.
     */
    public Manufacturer registerManufacturer(final String manufacturerName, final String countryName) {
        tx.beginTransaction();
        try {
            final ManufacturerName name = new ManufacturerName(manufacturerName);
            if (manufacturerRepo.findByName(name).isPresent()) {
                tx.rollback();
                throw new IllegalStateException("Manufacturer already exists: " + manufacturerName);
            }

            final Country country = countryRepo.findByName(new CountryName(countryName))
                    .orElseThrow(() -> new IllegalArgumentException("Country does not exist: " + countryName));

            final Manufacturer saved = manufacturerRepo.save(Manufacturer.create(manufacturerName, country));
            tx.commit();
            return saved;
        } catch (Exception e) {
            tx.rollback();
            throw e;
        } finally {
            tx.close();
        }
    }
}
