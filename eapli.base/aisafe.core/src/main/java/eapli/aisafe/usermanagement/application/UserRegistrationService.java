package eapli.aisafe.usermanagement.application;

import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.events.UserRegisteredEvent;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.pubsub.EventPublisher;

import java.util.Objects;

/**
 * Service responsible for user registration operations.
 * It delegates the creation of the SystemUser to the SystemUserRegistrationService
 * and publishes a UserRegisteredEvent to trigger subsequent domain actions like profile creation.
 */
public class UserRegistrationService {
    private final SystemUserRegistrationService registrationService;
    private final EventPublisher dispatcher;

    /**
     * Constructs a new UserRegistrationService.
     *
     * @param registrationService the registration service for creating system users
     * @param dispatcher the event publisher for dispatching domain events
     */
    public UserRegistrationService(final SystemUserRegistrationService registrationService,
            final EventPublisher dispatcher) {
        this.registrationService = Objects.requireNonNull(registrationService,
                "System user registration service is required");
        this.dispatcher = Objects.requireNonNull(dispatcher, "Event dispatcher is required");
    }

    /**
     * Registers a new user based on the provided Data Transfer Object (DTO).
     * It uses the internal registration service and publishes an event upon success.
     *
     * @param userDTO the DTO containing the details for user registration
     * @return the registered SystemUser
     */
    public SystemUser registerUser(final UserRegistryDTO userDTO) {
        final SystemUser createdUser = registrationService.registerUser(userDTO);

        final UserRegisteredEvent event = new UserRegisteredEvent(
                createdUser,
                userDTO.phone(),
                userDTO.skillAssessments(),
                userDTO.securityClearanceDate());

        dispatcher.publish(event);
        return createdUser;
    }
}
