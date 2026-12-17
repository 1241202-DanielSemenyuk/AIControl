package eapli.aisafe.app.other.console.logreceiver.http;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP server for US091 — Remote Accesses Logging Visualization.
 *
 * <p>Listens on a configurable TCP port and dispatches each accepted connection
 * to an {@link HTTPRequestHandler} running on a dedicated thread-pool thread.
 * This ensures that slow HTTP clients never block the UDP log receiver loop.</p>
 *
 * <p>Designed to run on a daemon thread started by {@code LogReceiverApp.main()}.</p>
 */
public class HTTPServer implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(HTTPServer.class);

    // Thread pool for HTTP connection handlers — isolated from the UDP thread pool
    private static final ExecutorService HTTP_POOL = Executors.newCachedThreadPool();

    private final int port;

    public HTTPServer(final int port) {
        this.port = port;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            LOGGER.info("HTTP Dashboard listening on port {}", port);
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // accept() blocks until a browser connects
                    final Socket clientSocket = serverSocket.accept();
                    // Each browser connection is handled in its own thread-pool thread
                    HTTP_POOL.submit(new HTTPRequestHandler(clientSocket));
                } catch (IOException e) {
                    if (!Thread.currentThread().isInterrupted()) {
                        LOGGER.error("Error accepting HTTP connection", e);
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Failed to start HTTP server on port {}", port, e);
        }
    }
}