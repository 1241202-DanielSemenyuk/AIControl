package eapli.aisafe.app.user.server.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

import java.util.function.Consumer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Generic TCP server that delegates message parsing and request handling
 * to injected dependencies.
 */
public class TCPServer {
    private static final Logger LOGGER = LogManager.getLogger(TCPServer.class);

    private static class ClientHandler extends Thread {
        private Socket clientSocket;
        private MessageParser parser;
        private final MessageParserFactory parserFactory;
        private final Consumer<ClientContext> onDisconnect;

        public ClientHandler(final Socket socket, final MessageParserFactory parserFactory, final Consumer<ClientContext> onDisconnect) {
            this.clientSocket = socket;
            this.parserFactory = parserFactory;
            this.onDisconnect = onDisconnect;
        }

        @Override
        public void run() {
            final var clientIP = clientSocket.getInetAddress();
            System.out.println("Accepted connection from " + clientIP.getHostAddress() + ":" + clientSocket.getPort());
            LOGGER.debug("Accepted connection from {}:{}", clientIP.getHostAddress(), clientSocket.getPort());

            ClientContext context = null;
            try (var out = new PrintWriter(clientSocket.getOutputStream(), true);
                    var in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    LOGGER.debug("Received message:----\n{}\n----", inputLine);

                    if (context == null) {
                        context = new ClientContext(clientIP.getHostAddress(), clientSocket.getPort());
                    }
                    if (parser == null) {
                        parser = parserFactory.getParser(inputLine);
                        context.setServiceType(parser.getServiceType());
                    }
                    final ProtocolRequest request = parser.parse(inputLine, context);
                    String response = request.execute();
                    if (response == null)
                        response = "ERROR: Empty response from server";

                    if (response.endsWith("\n")) {
                        out.print(response);
                        out.flush();
                    } else {
                        out.println(response);
                    }
                    LOGGER.debug("Sent message:----\n{}\n----", response);

                    if (request.isGoodbye()) {
                        break;
                    }
                }
            } catch (final IOException e) {
                LOGGER.error(e);
            } finally {
                try {
                    clientSocket.close();
                    LOGGER.debug("Closing client socket {}:{}", clientIP.getHostAddress(), clientSocket.getPort());

                    if (context != null && onDisconnect != null) {
                        onDisconnect.accept(context);
                    }
                } catch (final IOException e) {
                    LOGGER.error("While closing the client socket {}:{}", clientIP.getHostAddress(),
                            clientSocket.getPort(), e);
                }
                System.out
                        .println("Closed connection from " + clientIP.getHostAddress() + ":" + clientSocket.getPort());
                clientSocket = null;

                if (LOGGER.isDebugEnabled()) {
                    final int finalThreadCount = Thread.activeCount();
                    LOGGER.debug("Ending client thread - final thread count: {}", finalThreadCount);
                    final Thread[] t = new Thread[finalThreadCount];
                    final int n = Thread.enumerate(t);
                    for (var i = 0; i < n; i++) {
                        LOGGER.debug("T {}: {}", t[i].getId(), t[i].getName());
                    }
                }
            }
        }
    }

    private final MessageParserFactory parserFactory;
    private final Consumer<ClientContext> onDisconnect;

    public TCPServer(final MessageParserFactory parserFactory, final Consumer<ClientContext> onDisconnect) {
        if (parserFactory == null) {
            throw new NullPointerException("Parser factory cannot be null");
        }
        this.parserFactory = parserFactory;
        this.onDisconnect = onDisconnect;
    }

    @SuppressWarnings("java:S2189")
    private void listen(final String listenIp, final int port) {
        try (var serverSocket = new ServerSocket(port, 50, java.net.InetAddress.getByName(listenIp))) {
            while (true) {
                final var clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket, parserFactory, onDisconnect).start();
            }
        } catch (final IOException e) {
            LOGGER.error(e);
        }
    }

    public void start(final String listenIp, final int port, final boolean blocking) {
        if (blocking) {
            listen(listenIp, port);
        } else {
            new Thread(() -> listen(listenIp, port)).start();
        }
    }
}