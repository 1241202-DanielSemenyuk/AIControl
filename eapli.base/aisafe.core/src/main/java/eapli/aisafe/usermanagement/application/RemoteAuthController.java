package eapli.aisafe.usermanagement.application;

import eapli.aisafe.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aisafe.infrastructure.logging.UdpRemoteAccessLogger;
import eapli.aisafe.usermanagement.domain.logging.RemoteAccessLogEvent;
import eapli.aisafe.usermanagement.domain.logging.RemoteAccessEventType;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.time.LocalDateTime;

public class RemoteAuthController {

    private final RemoteAccessLogPublisher logPublisher;
    private final AuthenticationCredentialHandler authHandler;
    private final AuthorizationService authz;

    public RemoteAuthController(RemoteAccessLogPublisher logPublisher, AuthenticationCredentialHandler authHandler,
            AuthorizationService authz) {
        this.authz = authz;
        this.logPublisher = logPublisher;
        this.authHandler = authHandler;
    }

    public boolean authenticate(String username, String password, Role requiredRole, String clientIp, int clientPort,
            String serviceType) {
        boolean success = authHandler.authenticated(username, password, requiredRole);

        RemoteAccessEventType statusEvent = success ? RemoteAccessEventType.LOGIN_SUCCESSFUL
                : RemoteAccessEventType.LOGIN_FAILED;

        RemoteAccessLogEvent event = new RemoteAccessLogEvent(
                LocalDateTime.now(),
                username,
                clientIp,
                clientPort,
                serviceType,
                statusEvent);
        logPublisher.publish(event);

        return success;
    }

    public void logDisconnect(String clientIp, int clientPort, String serviceType) {
        RemoteAccessLogEvent event = new RemoteAccessLogEvent(
                LocalDateTime.now(),
                null,
                clientIp,
                clientPort,
                serviceType,
                RemoteAccessEventType.DISCONNECT);
        logPublisher.publish(event);
    }

    public void logout(String username, String clientIp, int clientPort, String serviceType) {
        if (authz.hasSession()) {
            authz.clearSession();
        }

        RemoteAccessLogEvent event = new RemoteAccessLogEvent(
                LocalDateTime.now(),
                username,
                clientIp,
                clientPort,
                serviceType,
                RemoteAccessEventType.LOGOUT);
        logPublisher.publish(event);
    }
}
