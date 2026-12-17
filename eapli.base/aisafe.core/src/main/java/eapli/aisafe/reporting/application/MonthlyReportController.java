package eapli.aisafe.reporting.application;

import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.reporting.DTO.MonthlyReportResultDTO;
import eapli.aisafe.reporting.DTO.MonthlyStatisticsDTO;
import eapli.aisafe.reporting.domain.MonthlyReportAssembler;
import eapli.aisafe.reporting.domain.ReportDocument;
import eapli.aisafe.reporting.export.ReportFileWriter;
import eapli.aisafe.reporting.export.TextReportFileWriter;
import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.aisafe.simulationreport.repositories.FlightSimulationReportRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.time.Clock;
import java.time.YearMonth;
import java.util.Objects;

public class MonthlyReportController {

    private final AuthorizationService authz;
    private final FlightSimulationReportRepository reportRepository;
    private final MonthlyReportAssembler assembler;
    private final ReportFileWriter reportWriter;
    private final Clock clock;

    public MonthlyReportController(final AuthorizationService authz,
                                   final RepositoryFactory repositoryFactory) {

        this(authz,
                repositoryFactory.simulationReports(),
                new MonthlyReportAssembler(),
                new TextReportFileWriter(),
                Clock.systemDefaultZone());

    }

    //for tests
    public MonthlyReportController(final AuthorizationService authz,
                                   final FlightSimulationReportRepository reportRepository,
                                   final MonthlyReportAssembler assembler,
                                   final ReportFileWriter reportWriter,
                                   final Clock clock) {
        this.authz = Objects.requireNonNull(authz, "Authorization service cannot be null.");
        this.reportRepository = Objects.requireNonNull(
                reportRepository, "Report repository cannot be null.");
        this.assembler = Objects.requireNonNull(assembler, "Assembler cannot be null.");
        this.reportWriter = Objects.requireNonNull(reportWriter, "Report writer cannot be null.");
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null.");
    }

    public MonthlyReportResultDTO generateMonthlyReport() {

        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.FLIGHT_CONTROL_OPERATOR);

        final YearMonth period = YearMonth.now(clock);

        final Iterable<FlightSimulationReport> reports =
                reportRepository.findByDateAddedBetween(
                        period.atDay(1), period.atEndOfMonth());

        final MonthlyStatisticsDTO statistics = assembler.assemble(period, reports);

        final ReportDocument document = assembler.toReport(statistics);
        final String filePath = reportWriter.write(
                document, "monthly-statistics-" + period);

        return new MonthlyReportResultDTO(period, filePath);
    }
}
