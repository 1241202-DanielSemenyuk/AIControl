package eapli.aisafe.app.user.server.server;

import eapli.aisafe.infrastructure.authz.AuthenticationCredentialHandler;
import eapli.aisafe.infrastructure.logging.UdpRemoteAccessLogger;
import eapli.aisafe.usermanagement.application.RemoteAuthController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class CommonLogoutRequest implements ProtocolRequest {

    private final String originalRequest;
    private final ClientContext context;
    private final String serviceType;

    private final String serverIp;
    private final int serverPort;

    public CommonLogoutRequest(final String originalRequest, ClientContext context, String serviceType, String serverIp,
            int serverPort) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.context = context;
        this.serviceType = serviceType;

        this.serverIp = serverIp;
        this.serverPort = serverPort;
    }

    @Override
    public String execute() {
        final RemoteAuthController authController = new RemoteAuthController(
                new UdpRemoteAccessLogger(serverIp, serverPort),
                new AuthenticationCredentialHandler(), AuthzRegistry.authorizationService());
        authController.logout(context.getUsername(), context.getClientIp(), context.getClientPort(), serviceType);

        return "LOGOUT_SUCCESS\n";
    }

    @Override
    public boolean isGoodbye() {
        return false;
    }
}
