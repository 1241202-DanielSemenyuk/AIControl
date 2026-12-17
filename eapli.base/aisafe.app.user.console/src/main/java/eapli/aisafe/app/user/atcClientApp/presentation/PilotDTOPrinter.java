package eapli.aisafe.app.user.atcClientApp.presentation;

import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.framework.visitor.Visitor;

public class PilotDTOPrinter implements Visitor<PilotDTO> {

    @Override
    public void visit(final PilotDTO visitee) {
        System.out.printf("%-30s | %-10s | %-30s%n", 
                visitee.email(), 
                visitee.companyId(), 
                visitee.certifiedAircraftModelIds().toString());
    }
}
