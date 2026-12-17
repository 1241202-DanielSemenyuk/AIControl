package eapli.aisafe.weatherpersonClient.application;

import eapli.aisafe.app.user.weatherpersonClientApp.application.ImportBulkWeatherDataController;
import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WPProxyBulkWeatherDataControllerTest {

    private WPClient client;
    private ImportBulkWeatherDataController controller;

    @Before
    public void setUp() {
        client = mock(WPClient.class);
        controller = new ImportBulkWeatherDataController(client);
    }

    @Test
    public void ensureBulkImportDelegatesFileUploadToClient() throws IOException {
        final Path file = Path.of("/tmp/weather.csv");
        when(client.importBulkWeatherData(file))
                .thenReturn("SUCCESS: Imported 4 weather data record(s).");

        final String response = controller.importWeatherData(file.toString());

        assertEquals("SUCCESS: Imported 4 weather data record(s).", response);
        verify(client).importBulkWeatherData(file);
    }

    @Test
    public void ensureBulkImportFailureReturnsError() throws IOException {
        final Path file = Path.of("/tmp/weather.xlsx");
        doThrow(new IOException("Connection reset"))
                .when(client).importBulkWeatherData(file);

        final String response = controller.importWeatherData(file.toString());

        assertTrue(response.startsWith("ERROR:"));
    }

    @Test
    public void ensureBlankFilePathIsRejectedLocally() {
        assertTrue(controller.importWeatherData(" ").startsWith("ERROR:"));
    }
}
