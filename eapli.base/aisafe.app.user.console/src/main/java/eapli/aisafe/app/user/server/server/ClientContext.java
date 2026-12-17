package eapli.aisafe.app.user.server.server;

public class ClientContext {
    private String clientIp;
    private int clientPort;
    private String serviceType = "UNKNOWN";
    private String username;

    public ClientContext(String clientIp, int clientPort) {
        this.clientIp = clientIp;
        this.clientPort = clientPort;
    }

    public String getClientIp() {
        return clientIp;
    }

    public int getClientPort() {
        return clientPort;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public void setClientPort(int clientPort) {
        this.clientPort = clientPort;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
