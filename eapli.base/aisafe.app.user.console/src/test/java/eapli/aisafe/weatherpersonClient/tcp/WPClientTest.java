package eapli.aisafe.weatherpersonClient.tcp;

import eapli.aisafe.app.user.weatherpersonClientApp.tcp.WPClient;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class WPClientTest {

    @Test
    public void ensureInvalidConnectionConfigurationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new WPClient(" ", 2223));
        assertThrows(IllegalArgumentException.class, () -> new WPClient("localhost", 0));
        assertThrows(IllegalArgumentException.class, () -> new WPClient("localhost", 65536));
    }

    @Test
    public void ensureSendAndReceiveUseLineProtocol() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            final CompletableFuture<String> received = CompletableFuture.supplyAsync(() -> {
                try (Socket socket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(
                             socket.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
                    final String request = in.readLine();
                    out.println("SUCCESS: accepted");
                    return request;
                } catch (final Exception e) {
                    throw new RuntimeException(e);
                }
            });

            try (WPClient client = new WPClient("localhost", serverSocket.getLocalPort())) {
                client.connect();
                assertTrue(client.isConnected());
                client.send("AUTH,weather,password");
                assertEquals("SUCCESS: accepted", client.receive());
            }

            assertEquals("AUTH,weather,password", received.get(5, TimeUnit.SECONDS));
        }
    }

    @Test
    public void ensureListResponseIsReadBetweenMarkers() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            final CompletableFuture<Void> server = CompletableFuture.runAsync(() -> {
                try (Socket socket = serverSocket.accept();
                     PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
                    out.println("WEATHER_DATA_LIST_START");
                    out.println("1,2026-01-01,7");
                    out.println("2,2026-01-01,7");
                    out.println("WEATHER_DATA_LIST_END");
                } catch (final Exception e) {
                    throw new RuntimeException(e);
                }
            });

            try (WPClient client = new WPClient("localhost", serverSocket.getLocalPort())) {
                client.connect();
                final List<String> records = client.receiveList(
                        "WEATHER_DATA_LIST_START", "WEATHER_DATA_LIST_END");

                assertEquals(List.of("1,2026-01-01,7", "2,2026-01-01,7"), records);
            }

            server.get(5, TimeUnit.SECONDS);
        }
    }

    @Test
    public void ensureBulkImportSendsExtensionAndBase64FileContent() throws Exception {
        final byte[] fileContent = "aca,date\n1,2026-01-01\n".getBytes(StandardCharsets.UTF_8);
        final Path weatherFile = Files.createTempFile("weather-client-", ".csv");
        Files.write(weatherFile, fileContent);

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            final CompletableFuture<String> received = CompletableFuture.supplyAsync(() -> {
                try (Socket socket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(
                             socket.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
                    final String request = in.readLine();
                    out.println("SUCCESS: Imported 1 weather data record(s).");
                    return request;
                } catch (final Exception e) {
                    throw new RuntimeException(e);
                }
            });

            try (WPClient client = new WPClient("localhost", serverSocket.getLocalPort())) {
                client.connect();

                assertEquals("SUCCESS: Imported 1 weather data record(s).",
                        client.importBulkWeatherData(weatherFile));
            } finally {
                Files.deleteIfExists(weatherFile);
            }

            final String[] command = received.get(5, TimeUnit.SECONDS).split(",", 3);
            assertEquals("IMPORT_BULK_WEATHER_DATA", command[0]);
            assertEquals(".csv", command[1]);
            assertEquals(new String(fileContent, StandardCharsets.UTF_8),
                    new String(Base64.getDecoder().decode(command[2]), StandardCharsets.UTF_8));
        }
    }

    @Test
    public void ensureUnsupportedBulkFileIsRejectedBeforeSending() throws Exception {
        final Path unsupportedFile = Files.createTempFile("weather-client-", ".txt");
        try {
            final WPClient client = new WPClient("localhost", 2223);

            assertThrows(IllegalArgumentException.class,
                    () -> client.importBulkWeatherData(unsupportedFile));
            assertFalse(client.isConnected());
        } finally {
            Files.deleteIfExists(unsupportedFile);
        }
    }
}
