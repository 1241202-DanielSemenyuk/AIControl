package eapli.aisafe.userprofilemanagement.domain.events;

import eapli.framework.domain.events.DomainEvent;
import eapli.framework.domain.events.DomainEventBase;
import eapli.framework.infrastructure.authz.domain.model.Username;

public class UserProfileCreatedEvent extends DomainEventBase implements DomainEvent {

    private static final long serialVersionUID = 1L;

    private final String email;
    private final Username username;

    public UserProfileCreatedEvent(final String email, final Username username) {
        this.email = email;
        this.username = username;
    }

    public String email() {
        return email;
    }

    public Username username() {
        return username;
    }
}
