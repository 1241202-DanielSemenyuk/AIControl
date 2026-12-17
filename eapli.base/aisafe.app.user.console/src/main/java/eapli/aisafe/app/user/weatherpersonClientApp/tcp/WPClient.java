package eapli.aisafe.app.user.weatherpersonClientApp.tcp;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

public class WPClient implements Closeable {

    private static final long MAX_UPLOAD_BYTES = 20L * 1024L * 1024L;

    private final String host;
    private final int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public WPClient(final String host, final int port) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Host cannot be null or blank.");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port must be between 1 and 65535.");
        }

        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        if (isConnected()) {
            return;
        }

        socket = new Socket(host, port);
        out = new PrintWriter(new OutputStreamWriter(
                socket.getOutputStream(), StandardCharsets.UTF_8), true);
        in = new BufferedReader(new InputStreamReader(
                socket.getInputStream(), StandardCharsets.UTF_8));
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public void send(final String message) throws IOException {
        ensureConnected();
        if (message == null || message.contains("\n") || message.contains("\r")) {
            throw new IllegalArgumentException("Message must be a non-null single line.");
        }

        out.println(message);
        if (out.checkError()) {
            throw new IOException("Failed to send message to the server.");
        }
    }

    public String receive() throws IOException {
        ensureConnected();

        String line;
        while ((line = in.readLine()) != null) {
            if (!line.isBlank()) {
                return line;
            }
        }
        return null;
    }

    public List<String> receiveList(final String startMarker, final String endMarker) throws IOException {
        if (startMarker == null || endMarker == null) {
            throw new IllegalArgumentException("List markers cannot be null.");
        }

        final List<String> entries = new ArrayList<>();
        String line;

        while ((line = receive()) != null) {
            if (line.equals(startMarker)) {
                break;
            }
            if (isErrorResponse(line)) {
                entries.add(line);
                return entries;
            }
        }

        if (line == null) {
            return entries;
        }

        while ((line = receive()) != null && !line.equals(endMarker)) {
            entries.add(line);
        }
        return entries;
    }

    public String importBulkWeatherData(final String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Weather data file path cannot be null or blank.");
        }
        return importBulkWeatherData(Path.of(filePath));
    }

    public String importBulkWeatherData(final Path file) throws IOException {
        if (file == null || !Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new IllegalArgumentException("Weather data file must exist and be readable.");
        }

        final long fileSize = Files.size(file);
        if (fileSize > MAX_UPLOAD_BYTES) {
            throw new IllegalArgumentException("Weather data file cannot exceed 20 MB.");
        }

        final String extension = supportedExtension(file);
        final String encodedContent = Base64.getEncoder().encodeToString(Files.readAllBytes(file));
        send("IMPORT_BULK_WEATHER_DATA," + extension + "," + encodedContent);
        return receive();
    }

    @Override
    public void close() throws IOException {
        IOException failure = null;

        if (in != null) {
            try {
                in.close();
            } catch (final IOException e) {
                failure = e;
            }
        }
        if (out != null) {
            out.close();
        }
        if (socket != null) {
            try {
                socket.close();
            } catch (final IOException e) {
                if (failure == null) {
                    failure = e;
                }
            }
        }

        in = null;
        out = null;
        socket = null;

        if (failure != null) {
            throw failure;
        }
    }

    public void disconnect() throws IOException {
        close();
    }

    private void ensureConnected() throws IOException {
        if (!isConnected() || out == null || in == null) {
            throw new IOException("Client not connected.");
        }
    }

    private String supportedExtension(final Path file) {
        final String fileName = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (fileName.endsWith(".csv")) {
            return ".csv";
        }
        if (fileName.endsWith(".xlsx")) {
            return ".xlsx";
        }
        throw new IllegalArgumentException("Unsupported weather data file. Expected .csv or .xlsx.");
    }

    private boolean isErrorResponse(final String response) {
        return response.startsWith("ERROR:")
                || response.startsWith("BAD_REQUEST:")
                || response.startsWith("SERVER_ERROR:");
    }
}
