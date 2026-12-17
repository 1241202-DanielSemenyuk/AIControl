package eapli.aisafe.importbulkweatherdata.factory;

import eapli.aisafe.importbulkweatherdata.importer.CSVWeatherDataImporter;
import eapli.aisafe.importbulkweatherdata.importer.XlsxWeatherDataImporter;
import eapli.aisafe.importbulkweatherdata.importer.WeatherDataImporter;

import java.util.List;
import java.util.stream.Collectors;

public final class WeatherDataImportFactory {

    // supported importers
    private static final List<WeatherDataImporter> IMPORTERS = List.of(
            new XlsxWeatherDataImporter(),
            new CSVWeatherDataImporter()
    );

    private WeatherDataImportFactory() {}

    public static WeatherDataImporter createImporter(final String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Weather data file path is null or blank.");
        }

        return IMPORTERS.stream()
                .filter(importer -> importer.supports(filePath))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported file format. Supported formats: "+ supportedFormats() + "."));
    }

    public static String supportedFileExtensions() {
        return IMPORTERS.stream()
                .flatMap(importer -> importer.supportedExtensions().stream())
                .collect(Collectors.joining(", "));
    }

    public static String supportedFormats() {
        return IMPORTERS.stream()
                .map(importer -> importer.formatName() + " ("
                        + String.join(", ", importer.supportedExtensions()) + ")")
                .collect(Collectors.joining(", "));
    }
}
