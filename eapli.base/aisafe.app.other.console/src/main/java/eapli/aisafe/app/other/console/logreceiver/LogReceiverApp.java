package eapli.aisafe.app.other.console.logreceiver;

import eapli.aisafe.Application;
import eapli.aisafe.app.other.console.logreceiver.http.HTTPServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class LogReceiverApp {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogReceiverApp.class);

    // Package-visible so HTTPRequestHandler can synchronize on the same lock
    public static final String LOG_FILE_NAME = "remote_access.log";
    public static final Object FILE_LOCK = new Object();

    private static final ExecutorService THREAD_POOL = Executors.newCachedThreadPool();
    public static final ActiveSessionTracker sessionTracker = new ActiveSessionTracker();

    private static final int MAX_SIZE = 8192;

    private LogReceiverApp() {
        // hide constructor
    }

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("AiSafe UDP Log Receiver App");
        System.out.println(Application.COPYRIGHT);
        System.out.println("=====================================");

        int port = Application.settings().getRemoteLoggingServerListenPort();
        String listenIp = Application.settings().getRemoteLoggingServerListenIp();
        int httpPort = Application.settings().getRemoteLoggingHttpPort();

        // ── Launch HTTP server on a dedicated daemon thread ───────────────────
        // The HTTP server runs in parallel with the UDP receiver.
        // Using a daemon thread ensures it shuts down automatically when the
        // JVM exits (e.g. Ctrl+C on the UDP loop).
        final HTTPServer httpServer = new HTTPServer(httpPort);
        final Thread httpThread = new Thread(httpServer, "http-dashboard-thread");
        httpThread.setDaemon(true);
        httpThread.start();
        System.out.println("HTTP Dashboard started on http://" + listenIp + ":" + httpPort + "/");

        // ── UDP receiver loop (main thread) ───────────────────────────────────
        System.out.println("Starting UDP server to receive remote access logs...");
        System.out.println("Listening on UDP " + listenIp + ":" + port);
        System.out.println("Logs will be appended to: " + LOG_FILE_NAME);
        System.out.println("Press Ctrl+C to terminate the server.\n");

        try (DatagramSocket socket = new DatagramSocket(new InetSocketAddress(listenIp, port))) {
            while (true) {
                byte[] buffer = new byte[MAX_SIZE]; // New buffer per packet
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet); // Blocks until a packet is received

                // Process in a thread-pool thread so the UDP loop never blocks
                THREAD_POOL.submit(() -> {
                    String logLine = new String(packet.getData(), 0, packet.getLength());
                    logLine = sessionTracker.processAndTrackLogLine(logLine);
                    writeLogToFile(logLine);
                    System.out.println("Received Log: " + logLine);
                });
            }
        } catch (IOException e) {
            LOGGER.error("Failed to run the UDP server on port {}", port, e);
            System.err.println("CRITICAL ERROR: Failed to bind or read from UDP port " + port);
            System.exit(1);
        }
    }

    private static void writeLogToFile(String logLine) {
        // Synchronized to prevent interleaved characters from different threads
        synchronized (FILE_LOCK) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE_NAME, true))) {
                writer.write(logLine);
                writer.newLine(); // Ensure we have a newline after each log entry
            } catch (IOException e) {
                LOGGER.error("Failed to write to log file {}", LOG_FILE_NAME, e);
            }
        }
    }
}