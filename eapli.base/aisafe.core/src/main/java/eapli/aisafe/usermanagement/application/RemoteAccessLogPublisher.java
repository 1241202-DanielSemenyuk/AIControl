package eapli.aisafe.usermanagement.application;

import eapli.aisafe.usermanagement.domain.logging.RemoteAccessLogEvent;

public interface RemoteAccessLogPublisher {
    void publish(RemoteAccessLogEvent event);
}
