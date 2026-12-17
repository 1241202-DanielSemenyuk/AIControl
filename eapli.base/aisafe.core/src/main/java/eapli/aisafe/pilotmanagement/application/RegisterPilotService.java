package eapli.aisafe.pilotmanagement.application;

import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.aisafe.pilotmanagement.application.dto.PilotDTOMapper;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.usermanagement.application.UserRegistrationService;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.userprofilemanagement.domain.UserProfile;
import eapli.aisafe.userprofilemanagement.repositories.UserProfileRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Set;

/**
 * Application service responsible for the complex orchestration of identity creation and pilot aggregate registration.
 */
public class RegisterPilotService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegisterPilotService.class);

    private final UserRegistrationService userRegistrationService;
    private final RepositoryFactory repoFactory;

    public RegisterPilotService(final UserRegistrationService userRegistrationService,
                                final RepositoryFactory repoFactory) {
        this.userRegistrationService = userRegistrationService;
        this.repoFactory = repoFactory;
    }

    public PilotDTO registerPilot(final UserRegistryDTO dto, final Set<Long> selectedModelIds, final Long companyId) {
        if (companyId == null) {
            throw new IllegalArgumentException("Company ID is required.");
        }
        if (selectedModelIds == null || selectedModelIds.isEmpty()) {
            throw new IllegalArgumentException("At least one Aircraft Model certification is required.");
        }

        // Lazy instantiation of persistence resources as dictated by SD
        final TransactionalContext tx = repoFactory.newTransactionalContext();
        final UserProfileRepository userProfileRepo = repoFactory.userProfiles(tx);
        final PilotRepository pilotRepo = repoFactory.pilots(tx);
        final AirCraftModelRepository aircraftModelRepoTx = repoFactory.aircraftModels(tx);

        tx.beginTransaction();
        try {
            // Validation inside the transaction to prevent phantom deletes
            for (final Long modelId : selectedModelIds) {
                if (!aircraftModelRepoTx.containsOfIdentity(modelId)) {
                    throw new IllegalArgumentException("Aircraft Model with ID " + modelId + " does not exist.");
                }
            }

            // Identity creation (runs inside the monolithic transaction)
            SystemUser systemUser = userRegistrationService.registerUser(dto);

            UserProfile userProfile = null;
            // Fetch UserProfile (asynchronously created by the in-process event chain)
            final int maxAttempts = 25;
            final long delayMs = 200L;
            int attempts = 0;
            while (attempts < maxAttempts) {
                final Optional<UserProfile> optProfile = userProfileRepo.findByEmail(systemUser.email().toString());
                if (optProfile.isPresent()) {
                    userProfile = optProfile.get();
                    break;
                }
                try {
                    Thread.sleep(delayMs);
                } catch (final InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
                attempts++;
            }

            if (userProfile == null) {
                throw new IllegalStateException("UserProfile not found after registration. The event chain may have failed.");
            }

            // Create the Pilot aggregate root
            final EmailAddress userProfileId = EmailAddress.valueOf(userProfile.identity());
            final Pilot pilot = new Pilot(userProfileId, companyId, selectedModelIds);
            
            // Persist
            final Pilot savedPilot = pilotRepo.save(pilot);

            tx.commit();
            
            return PilotDTOMapper.toDTO(savedPilot);

        } catch (final Exception e) {
            LOGGER.error("Error registering pilot.", e);
            tx.rollback();
            throw e;
        } finally {
            tx.close();
        }
    }
}
