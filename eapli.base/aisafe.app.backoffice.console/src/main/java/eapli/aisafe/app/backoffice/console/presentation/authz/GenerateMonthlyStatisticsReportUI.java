package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.reporting.application.MonthlyReportController;
import eapli.aisafe.reporting.DTO.MonthlyReportResultDTO;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class GenerateMonthlyStatisticsReportUI extends AbstractUI {

    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH);

    private final MonthlyReportController controller = new MonthlyReportController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        try {
            final MonthlyReportResultDTO result = controller.generateMonthlyReport();
            System.out.printf("%n[SUCCESS] Monthly statistics report generated for %s.%n",
                    result.period().format(PERIOD_FORMAT));
            System.out.println("File Path: " + result.filePath());
        } catch (final Exception e) {
            System.out.println("\n[ERROR] The monthly statistics report could not be generated.");
        }
        return false;
    }

    @Override
    public String headline() {
        return "Generate Monthly Statistics Report";
    }
}
