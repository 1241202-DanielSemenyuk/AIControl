package eapli.aisafe.importbulkweatherdata.importer;

import eapli.aisafe.importbulkweatherdata.dto.WeatherDataRecordDTO;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CSVWeatherDataImporter implements WeatherDataImporter {

    @Override
    public String formatName() {
        return "CSV";
    }

    @Override
    public Set<String> supportedExtensions() {
        return Set.of(".csv");
    }

    @Override
    public List<WeatherDataRecordDTO> importData(final String filePath) {
        final List<WeatherDataRecordDTO> out = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            final String headerLine = nextContentLine(reader);
            if (headerLine == null) {
                throw new IllegalArgumentException("CSV weather data file is empty.");
            }

            final char delimiter = detectDelimiter(headerLine);
            final Map<String, Integer> headers = headerIndexes(parseCsvLine(headerLine, delimiter));

            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }

                try {
                    out.add(parseRecord(parseCsvLine(line, delimiter), headers));
                } catch (final RuntimeException e) {
                    throw new IllegalArgumentException("Invalid CSV weather data row " + rowNumber + ": "
                            + e.getMessage(), e);
                }
            }
        } catch (final IOException e) {
            throw new RuntimeException("Failed to read CSV file: " + filePath, e);
        }

        return out;
    }

    private WeatherDataRecordDTO parseRecord(final List<String> row, final Map<String, Integer> headers) {
        final Long areaCode = Long.parseLong(required(row, headers,
                "aca", "area_code", "areaCode", "aca_id", "id"));
        final double acaTopLeftLat = parseDouble(row, headers, "aca_top_left_lat", "acaTopLeftLat", "aca_tl_lat");
        final double acaTopLeftLon = parseDouble(row, headers, "aca_top_left_lon", "acaTopLeftLon", "aca_tl_lon");
        final double acaBottomRightLat = parseDouble(row, headers,
                "aca_bottom_right_lat", "acaBottomRightLat", "aca_br_lat");
        final double acaBottomRightLon = parseDouble(row, headers,
                "aca_bottom_right_lon", "acaBottomRightLon", "aca_br_lon");
        final double lat1 = parseDouble(row, headers, "lat1", "segment_lat1", "boundary_lat1");
        final double lon1 = parseDouble(row, headers, "lon1", "segment_lon1", "boundary_lon1");
        final double lat2 = parseDouble(row, headers, "lat2", "segment_lat2", "boundary_lat2");
        final double lon2 = parseDouble(row, headers, "lon2", "segment_lon2", "boundary_lon2");
        final double windDir = parseDouble(row, headers,
                "wind_dir", "windDirection", "direction", "direction_degree");
        final double windSpeed = parseDouble(row, headers,
                "wind_speed", "windSpeed", "value", "value_knot");
        final LocalDate date = parseDate(required(row, headers, "date", "day"));

        return new WeatherDataRecordDTO(date, windSpeed, windDir, areaCode,
                acaTopLeftLat, acaTopLeftLon, acaBottomRightLat, acaBottomRightLon,
                lat1, lon1, lat2, lon2);
    }

    private String nextContentLine(final BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.isBlank()) {
                return line;
            }
        }
        return null;
    }

    private Map<String, Integer> headerIndexes(final List<String> headers) {
        final Map<String, Integer> indexes = new HashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            indexes.putIfAbsent(normalize(headers.get(i)), i);
        }
        return indexes;
    }

    private String required(final List<String> row, final Map<String, Integer> headers, final String... aliases) {
        for (final String alias : aliases) {
            final Integer index = headers.get(normalize(alias));
            if (index != null) {
                if (index >= row.size() || row.get(index).isBlank()) {
                    throw new IllegalArgumentException("Missing value for column " + aliases[0] + ".");
                }
                return row.get(index).trim();
            }
        }

        throw new IllegalArgumentException("Missing required column " + aliases[0] + ".");
    }

    private double parseDouble(final List<String> row, final Map<String, Integer> headers, final String... aliases) {
        final String value = required(row, headers, aliases);
        try {
            return Double.parseDouble(value);
        } catch (final NumberFormatException e) {
            throw new IllegalArgumentException("Column " + aliases[0] + " must be numeric.", e);
        }
    }

    private LocalDate parseDate(final String value) {
        final String trimmed = value.trim();
        if (trimmed.matches("-?\\d+(\\.\\d+)?")) {
            final double serial = Double.parseDouble(trimmed);
            final LocalDateTime base = LocalDateTime.of(1899, 12, 30, 0, 0);
            return base.plusDays((long) serial).toLocalDate();
        }

        return LocalDate.parse(trimmed);
    }

    private String normalize(final String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private char detectDelimiter(final String line) {
        final int commaCount = countDelimiter(line, ',');
        final int semicolonCount = countDelimiter(line, ';');
        final int tabCount = countDelimiter(line, '\t');

        if (semicolonCount > commaCount && semicolonCount >= tabCount) {
            return ';';
        }
        if (tabCount > commaCount) {
            return '\t';
        }
        return ',';
    }

    private int countDelimiter(final String line, final char delimiter) {
        boolean quoted = false;
        int count = 0;

        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == delimiter && !quoted) {
                count++;
            }
        }

        return count;
    }

    private List<String> parseCsvLine(final String line, final char delimiter) {
        final List<String> fields = new ArrayList<>();
        final StringBuilder current = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == delimiter && !quoted) {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted CSV field.");
        }

        fields.add(current.toString().trim());
        return fields;
    }
}
