package eapli.aisafe.usermanagement.domain.events;

import eapli.framework.domain.events.DomainEvent;
import eapli.framework.domain.events.DomainEventBase;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;

public class UserProfileCreationFailedEvent extends DomainEventBase implements DomainEvent {

    private static final long serialVersionUID = 1L;

    private final SystemUser systemUser;

    public UserProfileCreationFailedEvent(final SystemUser systemUser) {
        this.systemUser = systemUser;
    }

    public SystemUser systemUser() {
        return systemUser;
    }


}
