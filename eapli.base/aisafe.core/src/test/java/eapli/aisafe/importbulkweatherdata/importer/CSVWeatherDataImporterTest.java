package eapli.aisafe.importbulkweatherdata.importer;

import eapli.aisafe.importbulkweatherdata.dto.WeatherDataRecordDTO;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

public class CSVWeatherDataImporterTest {

    @Test
    public void shouldImportWeatherDataFromCsv() throws Exception {
        final File temp = File.createTempFile("weather-data", ".csv");
        temp.deleteOnExit();

        final String header = String.join(",",
                "aca", "aca_top_left_lat", "aca_top_left_lon", "aca_bottom_right_lat",
                "aca_bottom_right_lon", "lat1", "lon1", "lat2", "lon2",
                "wind_dir", "wind_speed", "date");
        final String row = String.join(",",
                "121", "43.840454", "-9.795711", "37.052988", "4.936039",
                "43.840454", "-9.795711", "40.225", "-7.9501", "90", "28.75", "2026-05-25");
        final String csv = header + System.lineSeparator() + row + System.lineSeparator();
        Files.writeString(temp.toPath(), csv, StandardCharsets.UTF_8);

        final CSVWeatherDataImporter importer = new CSVWeatherDataImporter();
        final List<WeatherDataRecordDTO> records = importer.importData(temp.getAbsolutePath());

        Assert.assertEquals(1, records.size());
        Assert.assertEquals(LocalDate.of(2026, 5, 25), records.getFirst().date);
        Assert.assertEquals(Long.valueOf(121L), records.getFirst().areaCode);
        Assert.assertEquals(43.840454, records.getFirst().acaTopLeftLat, 0.0001);
        Assert.assertEquals(-9.795711, records.getFirst().acaTopLeftLon, 0.0001);
        Assert.assertEquals(37.052988, records.getFirst().acaBottomRightLat, 0.0001);
        Assert.assertEquals(4.936039, records.getFirst().acaBottomRightLon, 0.0001);
        Assert.assertEquals(28.75, records.getFirst().windSpeed, 0.0001);
        Assert.assertEquals(90.0, records.getFirst().windDir, 0.0001);
    }

    @Test
    public void shouldImportSemicolonDelimitedCsv() throws Exception {
        final File temp = File.createTempFile("weather-data", ".csv");
        temp.deleteOnExit();

        final String header = String.join(";",
                "aca", "aca_top_left_lat", "aca_top_left_lon", "aca_bottom_right_lat",
                "aca_bottom_right_lon", "lat1", "lon1", "lat2", "lon2",
                "wind_dir", "wind_speed", "date");
        final String row = String.join(";",
                "121", "43.840454", "-9.795711", "37.052988", "4.936039",
                "43.840454", "-9.795711", "40.225", "-7.9501", "90", "28.75", "2026-05-25");
        final String csv = header + System.lineSeparator() + row + System.lineSeparator();
        Files.writeString(temp.toPath(), csv, StandardCharsets.UTF_8);

        final CSVWeatherDataImporter importer = new CSVWeatherDataImporter();
        final List<WeatherDataRecordDTO> records = importer.importData(temp.getAbsolutePath());

        Assert.assertEquals(1, records.size());
        Assert.assertEquals(LocalDate.of(2026, 5, 25), records.getFirst().date);
    }
}
