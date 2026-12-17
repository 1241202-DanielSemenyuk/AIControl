package eapli.aisafe.app.user.server.server;

import eapli.aisafe.AppSettings;
import eapli.aisafe.Application;
import eapli.aisafe.usermanagement.application.RemoteAccessLogPublisher;
import eapli.aisafe.usermanagement.application.RemoteAuthController;
import eapli.aisafe.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aisafe.infrastructure.logging.UdpRemoteAccessLogger;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Role;

public class CommonAuthRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String username;
    private final String password;
    private final ClientContext context;
    private final Role requiredRole;
    private final String serviceType;

    public CommonAuthRequest(final String originalRequest, final String[] arguments, ClientContext context,
            Role requiredRole, String serviceType) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.context = context;
        this.requiredRole = requiredRole;
        this.serviceType = serviceType;

        if (arguments != null && arguments.length >= 2) {
            this.username = arguments[0].trim();
            this.password = arguments[1];
        } else {
            this.username = null;
            this.password = null;
        }
    }

    @Override
    public String execute() {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            String command = originalRequest.split(",")[0].trim();
            return ProtocolRequestUtils.buildBadRequest(originalRequest,
                    "Usage: " + command + ",<username>,<password>");
        }

        RemoteAccessLogPublisher publisher = new UdpRemoteAccessLogger(
                Application.settings().getRemoteLoggingServerSendIp(),
                Application.settings().getRemoteLoggingServerSendPort());
        final RemoteAuthController authController = new RemoteAuthController(publisher,
                new AuthenticationCredentialHandler(), AuthzRegistry.authorizationService());

        boolean success = authController.authenticate(
                username, password, requiredRole, context.getClientIp(), context.getClientPort(), serviceType);

        if (success) {
            context.setServiceType(serviceType);
            context.setUsername(username);
            return "SUCCESS: Authenticated as " + username + "\n";
        }

        return "ERROR: Authentication failed for " + username + "\n";
    }
}
