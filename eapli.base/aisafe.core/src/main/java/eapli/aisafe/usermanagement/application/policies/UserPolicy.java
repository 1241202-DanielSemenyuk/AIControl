package eapli.aisafe.usermanagement.application.policies;

import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;

/**
 * Strategy abstraction for role-dependent registration validation rules.
 */
public interface UserPolicy {

    void ensure(UserRegistryDTO registrationDTO);
}
