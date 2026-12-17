package eapli.aisafe.usermanagement.application.policies;

import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.util.TextNormalizer;

import eapli.aisafe.usermanagement.repositories.AISafeDomainRepository;

import java.util.Objects;

/**
 * Validation policy used for internal AISafe users.
 */
public class InternalUserPolicy implements UserPolicy {

    private final AISafeDomainRepository domainRepository;

    /**
     * Constructs a new InternalUserPolicy.
     *
     * @param domainRepository the repository used to check against bootstrapped AISafe domains
     */
    public InternalUserPolicy(final AISafeDomainRepository domainRepository) {
        this.domainRepository = Objects.requireNonNull(domainRepository,
                "Internal policy requires access to the domain repository");
    }

    /**
     * Ensures that the registration data is valid for an internal user.
     * Specifically checks if the email domain matches a predefined AISafe domain.
     *
     * @param registrationDTO the DTO containing registration details
     * @throws IllegalArgumentException if the domain is not in the allowed list
     */
    @Override
    public void ensure(final UserRegistryDTO registrationDTO) {
        final String domain = extractDomain(registrationDTO.email());
        if (domain == null || !domainRepository.containsDomain(domain)) {
            throw new IllegalArgumentException(
                    "Internal user email domain is not in the bootstrapped AISafe domain list");
        }
    }

    private String extractDomain(final String email) {
        if (email == null) {
            return null;
        }

        final int atIndex = email.lastIndexOf('@');
        if (atIndex <= 0 || atIndex == email.length() - 1) {
            return null;
        }

        return TextNormalizer.lowerTrim(email.substring(atIndex + 1));
    }
}
