package eapli.aisafe.flight.application;

import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.flight.domain.service.FlightPlanFileImportService;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.Arrays;

public class CreateFlightPlanFromFileController {

    private final AuthorizationService authz;
    private final FlightPlanFileImportService importService;

    public CreateFlightPlanFromFileController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        TransactionalContext tx = repoFactory.newTransactionalContext();
        this.importService = new FlightPlanFileImportService(repoFactory.flights(tx),
                repoFactory.flightRoutes(tx), repoFactory.aircrafts(tx),
                repoFactory.pilots(tx), tx
        );
    }

    public Iterable<FlightPlanContent.Type> getFlightPlanTypes() {
        return Arrays.asList(FlightPlanContent.Type.values());
    }

    public void createFlightPlanFromFile(String aircraftRegistration, String fileContent, FlightPlanContent.Type type) {
        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
        
        String pilotEmail = authz.session().get().authenticatedUser().email().toString();
        
        importService.importFlightPlan(fileContent, type, aircraftRegistration.trim(), pilotEmail.trim());
    }
}
