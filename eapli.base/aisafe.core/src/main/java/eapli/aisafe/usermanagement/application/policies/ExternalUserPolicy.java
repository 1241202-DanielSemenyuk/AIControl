package eapli.aisafe.usermanagement.application.policies;

import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;

/**
 * Validation policy for external users where domain ownership cannot be
 * enforced by business rule.
 */
public class ExternalUserPolicy implements UserPolicy {

    /**
     * Ensures that the registration data is valid for an external user.
     * External users are primarily validated by the framework (syntax and uniqueness),
     * so this method currently performs no operation.
     *
     * @param registrationDTO the DTO containing registration details
     */
    @Override
    public void ensure(final UserRegistryDTO registrationDTO) {
        // External users are validated by the framework for syntax/uniqueness only.
    }
}
