package eapli.aisafe.app.user.server.weatherperson;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.importbulkweatherdata.application.ImportBulkWeatherDataController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;

public class ImportBulkWeatherDataRequest implements ProtocolRequest {

    private static final int EXPECTED_ARGUMENTS = 2;
    private static final int MAX_UPLOAD_BYTES = 20 * 1024 * 1024;
    private static final int MAX_ENCODED_LENGTH = ((MAX_UPLOAD_BYTES + 2) / 3) * 4;

    private final String originalRequest;
    private final String[] arguments;
    private ImportBulkWeatherDataController controller;

    public ImportBulkWeatherDataRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    private ImportBulkWeatherDataController getController() {
        if (controller == null) {
            controller = new ImportBulkWeatherDataController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories());
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final ImportBulkWeatherDataController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (arguments.length != EXPECTED_ARGUMENTS) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest,
                    "Usage: IMPORT_BULK_WEATHER_DATA,<fileExtension>,<base64FileContent>");
        }

        final String extension;
        try {
            extension = normalizeExtension(arguments[0]);
        } catch (final IllegalArgumentException e) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, e.getMessage());
        }

        final String encodedContent = arguments[1];
        if (encodedContent.isEmpty()) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Uploaded file content cannot be empty.");
        }
        if (encodedContent.length() > MAX_ENCODED_LENGTH) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Uploaded file cannot exceed 20 MB.");
        }

        Path temporaryFile = null;
        try {
            final byte[] fileContent = Base64.getDecoder().decode(encodedContent);
            if (fileContent.length > MAX_UPLOAD_BYTES) {
                return ProtocolRequestUtils.buildBadRequest(originalRequest, "Uploaded file cannot exceed 20 MB.");
            }

            temporaryFile = Files.createTempFile("aisafe-weather-", extension);
            Files.write(temporaryFile, fileContent);

            final int importedRecords = getController().importWeatherData(temporaryFile.toString());
            return "SUCCESS: Imported " + importedRecords + " weather data record(s).";
        } catch (final IllegalArgumentException e) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, e.getMessage());
        } catch (final IOException e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, "Failed to process uploaded file.");
        } catch (final Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    private String normalizeExtension(final String rawExtension) {
        if (rawExtension == null) {
            throw new IllegalArgumentException("File extension is required.");
        }

        final String extension = rawExtension.trim().toLowerCase(Locale.ROOT);
        if (".csv".equals(extension) || ".xlsx".equals(extension)) {
            return extension;
        }
        throw new IllegalArgumentException("Unsupported file extension. Expected .csv or .xlsx.");
    }

    private void deleteTemporaryFile(final Path temporaryFile) {
        if (temporaryFile == null) {
            return;
        }

        try {
            Files.deleteIfExists(temporaryFile);
        } catch (final IOException ignored) {
            // The import response should not be replaced by a cleanup failure.
        }
    }
}
