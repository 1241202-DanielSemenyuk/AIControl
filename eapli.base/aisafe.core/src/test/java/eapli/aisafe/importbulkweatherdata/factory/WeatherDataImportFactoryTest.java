package eapli.aisafe.importbulkweatherdata.factory;

import eapli.aisafe.importbulkweatherdata.importer.CSVWeatherDataImporter;
import eapli.aisafe.importbulkweatherdata.importer.XlsxWeatherDataImporter;
import org.junit.Assert;
import org.junit.Test;

public class WeatherDataImportFactoryTest {

    @Test
    public void shouldSelectXlsxImporterForXlsxFiles() {
        Assert.assertTrue(WeatherDataImportFactory.createImporter("weather-data.XLSX")
                instanceof XlsxWeatherDataImporter);
    }

    @Test
    public void shouldSelectCsvImporterForCsvFiles() {
        Assert.assertTrue(WeatherDataImportFactory.createImporter("weather-data.csv")
                instanceof CSVWeatherDataImporter);
    }

    @Test
    public void shouldRejectUnsupportedFormats() {
        try {
            WeatherDataImportFactory.createImporter("weather-data.xml");
            Assert.fail("Unsupported formats should be rejected");
        } catch (final IllegalArgumentException e) {
            Assert.assertTrue(e.getMessage().contains(".xlsx"));
            Assert.assertTrue(e.getMessage().contains(".csv"));
        }
    }
}
