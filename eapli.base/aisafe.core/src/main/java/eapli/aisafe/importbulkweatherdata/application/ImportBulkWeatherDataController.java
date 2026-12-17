package eapli.aisafe.importbulkweatherdata.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.importbulkweatherdata.dto.WeatherDataRecordDTO;
import eapli.aisafe.importbulkweatherdata.factory.WeatherDataImportFactory;
import eapli.aisafe.importbulkweatherdata.importer.WeatherDataImporter;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.aisafe.registerweatherdata.domain.WeatherDataFactory;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for importing weather data in bulk from a file.
 */
public class ImportBulkWeatherDataController {

    private final AuthorizationService authz;
    private final AirControlAreaRepository acaRepo;
    private final WeatherDataRepository wdRepo;
    private final TransactionalContext transaction;

    public ImportBulkWeatherDataController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.transaction = repoFactory.newTransactionalContext();
        this.acaRepo = repoFactory.airControlAreas(transaction);
        this.wdRepo = repoFactory.weatherData(transaction);
        this.authz = authz;
    }

    /**
     * Import weather data from the provided file. The method selects an importer based on
     * the file extension, parses the file into DTOs, converts them into domain objects and
     * persists them in a single batch inside a transaction.
     *
     * @param filePath path to the input file
     * @return number of persisted records
     */
    public int importWeatherData(final String filePath) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.WEATHER_PERSON, AiSafeRoles.ADMIN);

        final WeatherDataImporter importer = WeatherDataImportFactory.createImporter(filePath);
        final List<WeatherDataRecordDTO> records = importer.importData(filePath);

        if (records.isEmpty()) {
            return 0;
        }

        final Long acaId = records.getFirst().areaCode;

        // Missing ACA aborts the import operation
        final Optional<AirControlArea> acaLookup = acaRepo.ofIdentity(acaId);
        if (acaLookup.isEmpty()) {
            throw new IllegalArgumentException("ACA " + acaId + " does not exist. Import aborted.");
        }
        final AirControlArea aca = acaLookup.get();

        if (!matchesCoordinates(aca, records.getFirst())) {
            throw new IllegalArgumentException("ACA coordinates do not match the imported file. Import aborted.");
        }

        final List<WeatherData> toPersist = new ArrayList<>();

        transaction.beginTransaction();

        try {
            for (final WeatherDataRecordDTO r : records) {
                final WeatherDataFactory factory = new WeatherDataFactory(
                        r.date, r.windSpeed, r.windDir, aca, r.lat1, r.lon1, r.lat2, r.lon2);

                toPersist.add(factory.build());
            }

            wdRepo.saveAll(toPersist);

            transaction.commit();
        } catch (final RuntimeException e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }

        return toPersist.size();
    }

    private boolean matchesCoordinates(final AirControlArea aca, final WeatherDataRecordDTO record) {
        final double fileMinLat = Math.min(record.acaTopLeftLat, record.acaBottomRightLat);
        final double fileMaxLat = Math.max(record.acaTopLeftLat, record.acaBottomRightLat);
        final double fileMinLon = Math.min(record.acaTopLeftLon, record.acaBottomRightLon);
        final double fileMaxLon = Math.max(record.acaTopLeftLon, record.acaBottomRightLon);

        return Double.compare(aca.boundaries().minLatitude(), fileMinLat) == 0
                && Double.compare(aca.boundaries().maxLatitude(), fileMaxLat) == 0
                && Double.compare(aca.boundaries().minLongitude(), fileMinLon) == 0
                && Double.compare(aca.boundaries().maxLongitude(), fileMaxLon) == 0;
    }
}



