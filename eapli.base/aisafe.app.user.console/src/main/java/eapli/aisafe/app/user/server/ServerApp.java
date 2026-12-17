package eapli.aisafe.app.user.server;

import eapli.aisafe.Application;
import eapli.aisafe.app.common.console.BaseApp;
import eapli.aisafe.app.user.server.server.TCPServer;
import eapli.aisafe.app.user.server.server.UserAppMessageParserFactory;
import eapli.aisafe.app.user.server.server.ClientContext;
import eapli.aisafe.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aisafe.infrastructure.logging.UdpRemoteAccessLogger;
import eapli.aisafe.usermanagement.application.RemoteAuthController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import java.util.function.Consumer;
import eapli.aisafe.usermanagement.domain.events.UserProfileCreationFailedEvent;
import eapli.aisafe.usermanagement.domain.events.UserRegisteredEvent;
import eapli.aisafe.usermanagement.domain.policies.AiSafePasswordPolicy;
import eapli.aisafe.userprofilemanagement.application.eventhandlers.UserProfileCreationFailedWatchDog;
import eapli.aisafe.userprofilemanagement.application.eventhandlers.UserRegisteredWatchDog;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.pubsub.EventDispatcher;
import eapli.framework.infrastructure.pubsub.impl.inprocess.service.InProcessPubSub;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ServerApp extends BaseApp {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServerApp.class);
    private static final int PORT = Application.settings().getServerAppListenPort();

    private ServerApp() {
    }

    public static void main(final String[] args) {
        LOGGER.info("Starting AiSafe User Server App");
        System.out.println("=====================================");
        System.out.println("AiSafe User Server App");
        System.out.println(Application.COPYRIGHT);
        System.out.println("=====================================");

        AuthzRegistry.configure(PersistenceContext.repositories().users(), new AiSafePasswordPolicy(),
                new PlainTextEncoder());

        final EventDispatcher dispatcher = InProcessPubSub.dispatcher();
        dispatcher.subscribe(new UserRegisteredWatchDog(), UserRegisteredEvent.class);
        dispatcher.subscribe(new UserProfileCreationFailedWatchDog(), UserProfileCreationFailedEvent.class);

        int port = PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid port provided, using default port {}", PORT);
            }
        }

        UserAppMessageParserFactory parserFactory = new UserAppMessageParserFactory();

        Consumer<ClientContext> onDisconnect = ctx -> {
            if (ctx != null) {
                RemoteAuthController authController = new RemoteAuthController(
                        new UdpRemoteAccessLogger(Application.settings().getRemoteLoggingServerSendIp(),
                                Application.settings().getRemoteLoggingServerSendPort()),
                        new AuthenticationCredentialHandler(),
                        AuthzRegistry.authorizationService());
                authController.logDisconnect(ctx.getClientIp(), ctx.getClientPort(),
                        ctx.getServiceType());
            }
        };

        final TCPServer server = new TCPServer(parserFactory, onDisconnect);
        String listenIp = Application.settings().getServerAppListenIp();
        System.out.println("Server listening on " + listenIp + ":" + port);
        server.start(listenIp, port, true);

        System.out.println("Server shutting down.");
    }

    @Override
    protected void doMain(String[] args) {

    }

    @Override
    protected String appTitle() {
        return "Server App";
    }

    @Override
    protected String appGoodbye() {
        return "Server App";
    }

    @Override
    protected void doSetupEventHandlers(EventDispatcher dispatcher) {
        dispatcher.subscribe(new UserRegisteredWatchDog(), UserRegisteredEvent.class);
        dispatcher.subscribe(new UserProfileCreationFailedWatchDog(), UserProfileCreationFailedEvent.class);
    }
}
