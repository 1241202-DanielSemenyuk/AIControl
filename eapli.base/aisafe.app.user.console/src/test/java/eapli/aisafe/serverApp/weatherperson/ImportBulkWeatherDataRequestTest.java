package eapli.aisafe.serverApp.weatherperson;

import eapli.aisafe.app.user.server.weatherperson.ImportBulkWeatherDataRequest;
import eapli.aisafe.importbulkweatherdata.application.ImportBulkWeatherDataController;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class ImportBulkWeatherDataRequestTest {

    @Test
    public void ensureMissingUploadArgumentsReturnsBadRequest() {
        final String response = new ImportBulkWeatherDataRequest(
                "IMPORT_BULK_WEATHER_DATA", new String[0]).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    @Test
    public void ensureUnsupportedExtensionReturnsBadRequest() {
        final String response = new ImportBulkWeatherDataRequest(
                "IMPORT_BULK_WEATHER_DATA,.txt,Zm9v",
                new String[]{".txt", "Zm9v"}).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
        assertTrue(response.contains("Unsupported file extension"));
    }

    @Test
    public void ensureInvalidBase64ReturnsBadRequest() {
        final String response = new ImportBulkWeatherDataRequest(
                "IMPORT_BULK_WEATHER_DATA,.csv,invalid!",
                new String[]{".csv", "invalid!"}).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    @Test
    public void ensureUploadedFileIsImportedAndDeleted() throws Exception {
        final ImportBulkWeatherDataController controller = mock(ImportBulkWeatherDataController.class);
        final byte[] uploadedContent = "aca,date\n1,2026-01-01\n".getBytes(StandardCharsets.UTF_8);
        final String encodedContent = Base64.getEncoder().encodeToString(uploadedContent);
        final AtomicReference<Path> receivedFile = new AtomicReference<>();
        doAnswer(invocation -> {
            final Path temporaryFile = Path.of(invocation.getArgument(0, String.class));
            receivedFile.set(temporaryFile);
            assertTrue(temporaryFile.toString().endsWith(".csv"));
            assertEquals(new String(uploadedContent, StandardCharsets.UTF_8),
                    Files.readString(temporaryFile, StandardCharsets.UTF_8));
            return 4;
        }).when(controller).importWeatherData(anyString());

        final ImportBulkWeatherDataRequest request = new ImportBulkWeatherDataRequest(
                "IMPORT_BULK_WEATHER_DATA,.csv," + encodedContent,
                new String[]{".csv", encodedContent});
        request.setController(controller);

        final String response = request.execute();

        assertEquals("SUCCESS: Imported 4 weather data record(s).", response);
        verify(controller).importWeatherData(anyString());
        assertFalse(Files.exists(receivedFile.get()));
    }
}
