package eapli.aisafe.usermanagement.application.policies;

import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Composition-root factory for registration policies.
 */
public class UserPolicyFactory {

    private final Map<Role, UserPolicy> policiesByRole;

    /**
     * Constructs a new UserPolicyFactory.
     * Initializes internal and external policies with the provided domain repository.
     *
     * @param domainRepository the repository used to validate internal user email domains
     */
    public UserPolicyFactory(final AISafeDomainRepository domainRepository) {
        Objects.requireNonNull(domainRepository, "Domain repository is required");
        final UserPolicy internalPolicy = new InternalUserPolicy(domainRepository);
        final UserPolicy externalPolicy = new ExternalUserPolicy();
        this.policiesByRole = Map.copyOf(buildPoliciesByRole(internalPolicy, externalPolicy));
    }

    /**
     * Resolves the appropriate registration policy based on the user's role.
     *
     * @param role the role of the user
     * @return the corresponding UserPolicy
     * @throws IllegalArgumentException if no policy is configured for the given role
     */
    public UserPolicy resolvePolicy(final Role role) {
        final UserPolicy policy = policiesByRole.get(role);
        if (policy == null) {
            throw new IllegalArgumentException("No registration policy configured for role " + role);
        }
        return policy;
    }

    private Map<Role, UserPolicy> buildPoliciesByRole(final UserPolicy internalPolicy,
            final UserPolicy externalPolicy) {
        final Map<Role, UserPolicy> policies = new HashMap<>();

        register(policies, internalPolicy,
                AiSafeRoles.ADMIN,
                AiSafeRoles.BACKOFFICE_OPERATOR,
                AiSafeRoles.FLIGHT_CONTROL_OPERATOR,
                AiSafeRoles.FLIGHT_CONTROL_ENTITY);

        register(policies, externalPolicy,
                AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR,
                AiSafeRoles.PILOT,
                AiSafeRoles.WEATHER_PERSON);

        return policies;
    }

    private void register(final Map<Role, UserPolicy> policiesByRole, final UserPolicy policy,
            final Role... roles) {
        for (final Role role : roles) {
            policiesByRole.put(role, policy);
        }
    }
}
