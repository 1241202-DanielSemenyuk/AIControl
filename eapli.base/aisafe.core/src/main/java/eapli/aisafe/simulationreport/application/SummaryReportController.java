package eapli.aisafe.simulationreport.application;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.simulationreport.domain.service.SimulationSummaryService;
import eapli.aisafe.simulationreport.parsing.FileHandler;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;


public class SummaryReportController {

    private final FlightSimulationReportRepository reportRepo;
    private final TransactionalContext transaction;
    private final FileHandler fileHandler;
    private final AuthorizationService authz;

    public SummaryReportController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.transaction = repoFactory.newTransactionalContext();
        this.authz = authz;
        this.reportRepo = repoFactory.simulationReports(transaction);
        this.fileHandler = new FileHandler();

        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.FLIGHT_CONTROL_OPERATOR, AiSafeRoles.ADMIN);
    }


    public SummaryReportController(AuthorizationService authz, RepositoryFactory repoFactory, FileHandler fileHandler) {
        this.authz = authz;
        this.transaction       = repoFactory.newTransactionalContext();
        this.reportRepo  = repoFactory.simulationReports(transaction);
        this.fileHandler = fileHandler;
    } //to tests only

    public SimulationSummaryService buildService() { //also to tests only
        return new SimulationSummaryService(reportRepo, fileHandler);
    }


    public String generateSummary() {
        transaction.beginTransaction();

        try{
            SimulationSummaryService service = buildService();

            String summaryFilePath = service.processPendingReports();
            if(summaryFilePath != null){
                transaction.commit();
                return summaryFilePath;
            } else {
                transaction.rollback();
            }
        } catch (Exception e) {
            transaction.rollback();
            throw e;
        }finally {
            transaction.close();
        }

        return null;
    }
}