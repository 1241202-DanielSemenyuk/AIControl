package eapli.aisafe.usermanagement.application;

import java.util.Set;

import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.application.policies.UserPolicy;
import eapli.aisafe.usermanagement.application.policies.UserPolicyFactory;
import eapli.aisafe.util.TextNormalizer;

import java.util.Calendar;
import java.util.Objects;

import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.time.util.CurrentTimeCalendars;

/**
 * Application service with a single responsibility: validate registration
 * policy
 * and delegate user creation to the framework user service.
 */
public class SystemUserRegistrationService {

    private final UserPolicyFactory policyFactory;
    private final UserManagementService userManagementService;
    private final UserRepository userRepository;

    /**
     * Constructs a new SystemUserRegistrationService.
     *
     * @param policyFactory         the factory to resolve the appropriate user
     *                              registration policy
     * @param userManagementService the framework's user management service
     * @param userRepository        the framework user repository
     */
    public SystemUserRegistrationService(final UserPolicyFactory policyFactory,
            final UserManagementService userManagementService,
            final UserRepository userRepository) {
        this.policyFactory = Objects.requireNonNull(policyFactory,
                "Registration policy factory is required");
        this.userManagementService = Objects.requireNonNull(userManagementService,
                "User management service is required");
        this.userRepository = Objects.requireNonNull(userRepository,
                "User repository is required");
    }

    /**
     * Validates the registration details using the appropriate policy and delegates
     * the creation of the user to the underlying framework services.
     * Removes an inactive stale user before creating a fresh identity.
     *
     * @param userDTO the details of the user to be registered
     * @return the registered SystemUser
     * @throws IllegalStateException if the user already exists and is active
     */
    public SystemUser registerUser(final UserRegistryDTO userDTO) {
        final String normalizedUsername = normalizeToLowerCase(userDTO.username());
        final String normalizedEmail = normalizeToLowerCase(userDTO.email());

        final var existingByUsername = userManagementService
                .userOfIdentity(Username.valueOf(normalizedUsername));

        if (existingByUsername.isPresent()) {
            throw new IllegalStateException("User already exists and is active");
        }

        final Role role = Role.valueOf(userDTO.role());

        // Validate role-dependent policy before touching identity persistence.
        final UserPolicy policy = this.policyFactory.resolvePolicy(role);
        policy.ensure(userDTO);

        // Delegate identity persistence to framework service as required by US031.8.
        final Calendar now = CurrentTimeCalendars.now();
        return this.userManagementService.registerNewUser(
                normalizedUsername,
                userDTO.password(),
                userDTO.firstName(),
                userDTO.lastName(),
                normalizedEmail,
                Set.of(role),
                now);
    }

    private static String normalizeToLowerCase(final String value) {
        return TextNormalizer.lowerTrim(value);
    }
}
