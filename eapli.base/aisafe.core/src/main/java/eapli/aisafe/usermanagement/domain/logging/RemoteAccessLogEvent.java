package eapli.aisafe.usermanagement.domain.logging;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RemoteAccessLogEvent {
    private final LocalDateTime timestamp;
    private final String username;
    private final String clientIp;
    private final int clientPort;
    private final String serviceType;
    private final RemoteAccessEventType statusEvent;

    public RemoteAccessLogEvent(LocalDateTime timestamp, String username, String clientIp, int clientPort,
            String serviceType, RemoteAccessEventType statusEvent) {
        this.timestamp = timestamp;
        this.username = username;
        this.clientIp = clientIp;
        this.clientPort = clientPort;
        this.serviceType = serviceType;
        this.statusEvent = statusEvent;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = timestamp != null ? timestamp.format(formatter) : "UNKNOWN";
        String eventName = statusEvent != null ? statusEvent.name() : "UNKNOWN";
        String service = serviceType != null ? serviceType : "UNKNOWN";

        if (statusEvent == RemoteAccessEventType.DISCONNECT) {
            return String.format("[%s] %s %s (%s:%d)", 
                    formattedDate, eventName, service, clientIp, clientPort);
        }

        String user = (username != null && !username.isEmpty()) ? username : "UNKNOWN";
        return String.format("[%s] %s %s %s (%s:%d)", 
                formattedDate, eventName, user, service, clientIp, clientPort);
    }
}
