package eapli.aisafe.app.other.console.logreceiver.http;

import eapli.aisafe.app.other.console.logreceiver.LogReceiverApp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles a single HTTP connection for the US091 dashboard.
 *
 * <p>Routes:</p>
 * <ul>
 *   <li>{@code GET /} or {@code GET /index.html} — serves the dashboard HTML page</li>
 *   <li>{@code GET /dashboard.js}               — serves the client-side AJAX script</li>
 *   <li>{@code GET /api/logs?sinceLine=N}        — returns JSON array of log lines since line N (AC2, AC3, AC4)</li>
 *   <li>{@code GET /api/active-users}            — returns JSON array of currently active sessions (AC2, AC3, AC4)</li>
 * </ul>
 *
 * <p>The server is stateless: the client JavaScript tracks {@code sinceLine} locally
 * and passes it as a query parameter. The server reads from the log file without
 * storing any per-browser state (REST constraint).</p>
 */
public class HTTPRequestHandler implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(HTTPRequestHandler.class);

    // Static resources are loaded from the classpath (resources/http/)
    private static final String RESOURCE_BASE = "http/";

    private final Socket socket;

    public HTTPRequestHandler(final Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        // try-with-resources guarantees the socket is always closed — no CLOSE_WAIT leaks
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            // ── Parse the HTTP request line ───────────────────────────────────
            final String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) return;
            System.out.println("[HTTP DEBUG] Request line: '" + requestLine + "'");
            // Read and discard all other header lines (we don't need them)
            String headerLine;
            while ((headerLine = in.readLine()) != null && !headerLine.isEmpty()) {
                // discard
            }

            // requestLine format: "GET /path?query HTTP/1.1"
            final String[] parts = requestLine.split(" ");
            if (parts.length < 2) return;

            final String method = parts[0];
            final String rawUri = parts[1];

            if (!"GET".equalsIgnoreCase(method)) {
                sendStatus(out, "405 Method Not Allowed");
                return;
            }

            // Split URI into path and query string
            final String path;
            final String query;
            final int qMark = rawUri.indexOf('?');
            if (qMark >= 0) {
                path = rawUri.substring(0, qMark);
                query = rawUri.substring(qMark + 1);
            } else {
                path = rawUri;
                query = "";
            }
            System.out.println("[HTTP DEBUG] Path: '" + path + "'");

            // ── Route ─────────────────────────────────────────────────────────
            switch (path) {
                case "/":
                case "/index.html":
                    serveStaticResource(out, "dashboard.html", "text/html; charset=UTF-8");
                    break;
                case "/dashboard.js":
                    serveStaticResource(out, "dashboard.js", "application/javascript; charset=UTF-8");
                    break;
                case "/api/logs":
                    handleLogsApi(out, query);
                    break;
                case "/api/active-users":
                    handleActiveUsersApi(out);
                    break;
                default:
                    sendStatus(out, "404 Not Found");
                    break;
            }

        } catch (IOException e) {
            LOGGER.warn("Error handling HTTP request", e);
        }
    }

    // ── REST endpoint: GET /api/logs?sinceLine=N ──────────────────────────────

    /**
     * Returns a JSON array of log lines starting from {@code sinceLine} (inclusive).
     * The client passes its current line count so only new lines are transferred.
     * The server holds no memory of what the client has already seen — fully stateless.
     */
    private void handleLogsApi(final OutputStream out, final String query) throws IOException {
        int sinceLine = 0;
        for (final String param : query.split("&")) {
            if (param.startsWith("sinceLine=")) {
                try {
                    sinceLine = Integer.parseInt(param.substring("sinceLine=".length()));
                } catch (NumberFormatException ignored) {
                    // default to 0
                }
            }
        }

        final List<String> newLines = new ArrayList<>();

        // Synchronized on FILE_LOCK to avoid reading a partial line
        // being written concurrently by the UDP thread pool
        synchronized (LogReceiverApp.FILE_LOCK) {
            final Path logPath = Paths.get(LogReceiverApp.LOG_FILE_NAME);
            if (Files.exists(logPath)) {
                try (BufferedReader reader = new BufferedReader(new FileReader(logPath.toFile(), StandardCharsets.UTF_8))) {
                    String line;
                    int lineNumber = 0;
                    while ((line = reader.readLine()) != null) {
                        if (lineNumber >= sinceLine) {
                            newLines.add(line);
                        }
                        lineNumber++;
                    }
                }
            }
        }

        final StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < newLines.size(); i++) {
            json.append("\"").append(escapeJson(newLines.get(i))).append("\"");
            if (i < newLines.size() - 1) json.append(",");
        }
        json.append("]");

        sendJson(out, json.toString());
    }

    // ── REST endpoint: GET /api/active-users ──────────────────────────────────

    /**
     * Returns a JSON array of objects representing currently active sessions.
     * Reads directly from the {@link eapli.aisafe.app.other.console.logreceiver.ActiveSessionTracker}
     * in-memory map — no file I/O needed.
     */
    private void handleActiveUsersApi(final OutputStream out) throws IOException {
        final Map<String, String> sessions = LogReceiverApp.sessionTracker.getActiveSessions();

        final StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (final Map.Entry<String, String> entry : sessions.entrySet()) {
            if (!first) json.append(",");
            json.append("{\"ipPort\":\"").append(escapeJson(entry.getKey()))
                    .append("\",\"username\":\"").append(escapeJson(entry.getValue()))
                    .append("\"}");
            first = false;
        }
        json.append("]");

        sendJson(out, json.toString());
    }

    // ── Static resource serving ───────────────────────────────────────────────

    private void serveStaticResource(final OutputStream out, final String fileName, final String contentType) throws IOException {
        final InputStream resource = getClass().getClassLoader().getResourceAsStream(RESOURCE_BASE + fileName);
        if (resource == null) {
            sendStatus(out, "404 Not Found");
            return;
        }
        final byte[] content = resource.readAllBytes();
        resource.close();

        final String header = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + content.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.write(content);
        out.flush();
    }

    // ── HTTP response helpers ─────────────────────────────────────────────────

    private void sendJson(final OutputStream out, final String json) throws IOException {
        final byte[] body = json.getBytes(StandardCharsets.UTF_8);
        final String header = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: application/json\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    private void sendStatus(final OutputStream out, final String status) throws IOException {
        final String response = "HTTP/1.1 " + status + "\r\nConnection: close\r\n\r\n";
        out.write(response.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    /** Minimal JSON string escaping — handles the characters present in log lines. */
    private String escapeJson(final String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}