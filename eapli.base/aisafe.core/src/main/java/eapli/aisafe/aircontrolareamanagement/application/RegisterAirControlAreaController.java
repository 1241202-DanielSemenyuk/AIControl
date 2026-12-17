package eapli.aisafe.aircontrolareamanagement.application;

import eapli.aisafe.aircontrolareamanagement.DTO.CoordinateInputDTO;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlAreaFactory;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.domain.services.AirControlAreaService;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.List;

/**
 * Controller for registering an Air Control Area.
 */
public class RegisterAirControlAreaController {

    private final AuthorizationService authz;
    private final AirControlAreaFactory factory;
    private final AirControlAreaRepository acaRepo;
    private final TransactionalContext transaction;

    public RegisterAirControlAreaController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.transaction = repoFactory.newTransactionalContext();
        this.acaRepo = repoFactory.airControlAreas(transaction);
        this.authz = authz;
        this.factory = new AirControlAreaFactory();
    }

    /**
     * Registers a new Air Control Area.
     *
     * @param coordInputs coordinates input data.
     * @return the registered Air Control Area.
     */
    public boolean registerAirControlArea(final List<CoordinateInputDTO> coordInputs) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);

        transaction.beginTransaction();

        try {
            Boundaries boundaries = factory.buildBoundaries(coordInputs);
            AirControlAreaService service = new AirControlAreaService(acaRepo);

            if (!service.findOverlappingCoordinates(boundaries)) {

                acaRepo.save(factory.createAirControlArea(boundaries));

                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }
    }

    /**
     * Returns all persisted Air Control Areas so the UI can let the user choose one.
     */
    @SuppressWarnings("unused")
    public Iterable<AirControlArea> availableAirControlAreas() {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
        return acaRepo.findAll();
    }

    public AirControlArea registerAirControlAreaForCollaborator(final List<CoordinateInputDTO> coordInputs) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);

        transaction.beginTransaction();

        try {
            Boundaries boundaries = factory.buildBoundaries(coordInputs);
            AirControlAreaService service = new AirControlAreaService(acaRepo);

             if (!service.findOverlappingCoordinates(boundaries)) {

                 final AirControlArea airControlArea = factory.createAirControlArea(boundaries);
                 final AirControlArea savedAirControlArea = acaRepo.save(airControlArea);
                 // Flush to ensure the generated ID is synchronized with the database
                 acaRepo.flush();

                 transaction.commit();
                 return savedAirControlArea;

             } else {
                 transaction.rollback();
                 return null;
             }
         } catch (Exception e) {
             transaction.rollback();
             throw e;
         } finally {
             transaction.close();
         }
    }



}
