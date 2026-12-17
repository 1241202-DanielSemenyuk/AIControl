package eapli.aisafe.importbulkweatherdata.importer;

import eapli.aisafe.importbulkweatherdata.dto.WeatherDataRecordDTO;

import java.util.List;
import java.util.Locale;
import java.util.Set;

public interface WeatherDataImporter {

    //.xlsx -> XLSX
    String formatName();

    // The strategy knows what to support
    Set<String> supportedExtensions();

    default boolean supports(final String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return false;
        }

        final String lower = filePath.toLowerCase(Locale.ROOT);
        return supportedExtensions().stream().anyMatch(lower::endsWith);
    }

    List<WeatherDataRecordDTO> importData(String filePath);
}
