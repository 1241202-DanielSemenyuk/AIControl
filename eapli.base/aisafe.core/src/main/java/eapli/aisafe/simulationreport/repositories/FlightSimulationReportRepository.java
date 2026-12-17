package eapli.aisafe.simulationreport.repositories;

import eapli.aisafe.simulationreport.domain.FlightSimulationReport;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.domain.repositories.LockableDomainRepository;

import java.time.LocalDate;

public interface FlightSimulationReportRepository
        extends DomainRepository<Long, FlightSimulationReport>, LockableDomainRepository<Long, FlightSimulationReport> {

    boolean findDuplicate(FlightSimulationReport report);

    Iterable<FlightSimulationReport> findByDateAddedBetween(LocalDate startDate, LocalDate endDate);
}
