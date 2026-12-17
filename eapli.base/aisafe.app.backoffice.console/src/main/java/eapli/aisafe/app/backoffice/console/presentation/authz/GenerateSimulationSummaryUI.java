package eapli.aisafe.app.backoffice.console.presentation.authz;


import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.simulationreport.application.SummaryReportController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



public class GenerateSimulationSummaryUI extends AbstractUI {
    private static final Logger LOGGER = LogManager.getLogger(GenerateSimulationSummaryUI.class);

    private final SummaryReportController ctrl = new SummaryReportController(AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        System.out.println("Gathering pending simulation files from the reports directory...");

        try {

            String summaryFilePath = ctrl.generateSummary();

            if (summaryFilePath != null && !summaryFilePath.isEmpty()) {
                System.out.println("\n[SUCCESS] Batch processing completed.");
                System.out.println("The consolidated summary has been generated.");
                System.out.println("File Path: " + summaryFilePath);
            } else {
                System.out.println("\n[INFO] No pending simulation reports were found to process.");
            }

        } catch (final Exception e) {
            System.out.println("\n[ERROR] An unexpected error occurred during the process.");
            LOGGER.error("Error generating simulation summary", e);
        }


        return false;
    }

    @Override
    public String headline() {
        return "Generate Simulation Summary Report";
    }
}
