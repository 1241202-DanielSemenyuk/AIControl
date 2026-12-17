package eapli.aisafe.app.other.console.logreceiver;

import eapli.aisafe.usermanagement.domain.logging.RemoteAccessEventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service responsible for tracking active remote sessions.
 * Follows the Single Responsibility Principle (SRP) by extracting state
 * management
 * away from the main LogReceiverApp class.
 * Tracks users by IP:Port to support multiple clients behind the same NAT.
 */
public class ActiveSessionTracker {
    private static final Logger LOGGER = LoggerFactory.getLogger(ActiveSessionTracker.class);

    // Key: "IP:Port" (e.g. "127.0.0.1:5555"), Value: Username
    private final Map<String, String> activeUsersByIpPort = new ConcurrentHashMap<>();

    /**
     * Processes a log line, updates the tracking state, and returns the potentially
     * modified log line.
     * 
     * @param logLine the raw log line received via UDP
     * @return the processed log line to be written to the file
     */
    public String processAndTrackLogLine(String logLine) {
        try {
            String[] parts = logLine.split(" ");
            if (parts.length < 5)
                return logLine;

            String eventName = parts[2];
            RemoteAccessEventType eventType;
            try {
                eventType = RemoteAccessEventType.valueOf(eventName);
            } catch (IllegalArgumentException e) {
                return logLine;
            }

            if (eventType == RemoteAccessEventType.DISCONNECT && parts.length == 5) {
                // Format: [2024-05-18 10:30:00] DISCONNECT PILOT_APP (127.0.0.1:5555)
                String ipPortStr = parts[4];
                if (ipPortStr.startsWith("(") && ipPortStr.endsWith(")")) {
                    String ipPort = ipPortStr.substring(1, ipPortStr.length() - 1);
                    String knownUser = activeUsersByIpPort.get(ipPort);

                    if (knownUser != null) {
                        activeUsersByIpPort.remove(ipPort);
                    }
                }
            } else if (parts.length >= 6) {
                // Format: [2024-05-18 10:30:00] LOGIN_SUCCESSFUL user123 PILOT_APP
                // (127.0.0.1:5555)
                String user = parts[3];
                String ipPortStr = parts[5];

                if (ipPortStr.startsWith("(") && ipPortStr.endsWith(")")) {
                    String ipPort = ipPortStr.substring(1, ipPortStr.length() - 1);

                    switch (eventType) {
                        case LOGIN_SUCCESSFUL:
                            activeUsersByIpPort.put(ipPort, user);
                            break;
                        case LOGOUT:
                            activeUsersByIpPort.remove(ipPort);
                            break;
                        default:
                            break;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to process log line for IP tracking", e);
        }
        return logLine;
    }

    public Map<String, String> getActiveSessions() {
        return Map.copyOf(activeUsersByIpPort);
    }
}
