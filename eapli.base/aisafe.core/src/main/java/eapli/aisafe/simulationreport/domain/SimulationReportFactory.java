package eapli.aisafe.simulationreport.domain;

import eapli.aisafe.simulationreport.DTO.SimulationDataDTO;
import eapli.framework.domain.model.DomainFactory;

public class SimulationReportFactory implements DomainFactory<FlightSimulationReport> {
    SimulationDataDTO dto;

    public SimulationReportFactory(SimulationDataDTO dto){
        this.dto = dto;
    }

    @Override
    public FlightSimulationReport build() {
        return new FlightSimulationReport(
                dto.dateAdded(),
                dto.numberOfFlights(),
                dto.executionStatuses(),
                dto.trajectory(),
                dto.decision());
    }
}
