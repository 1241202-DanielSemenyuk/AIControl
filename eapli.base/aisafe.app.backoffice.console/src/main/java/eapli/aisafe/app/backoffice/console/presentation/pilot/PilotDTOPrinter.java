package eapli.aisafe.app.backoffice.console.presentation.pilot;

import eapli.aisafe.pilotmanagement.application.dto.PilotDTO;
import eapli.framework.visitor.Visitor;

public class PilotDTOPrinter implements Visitor<PilotDTO> {

    @Override
    public void visit(final PilotDTO visitee) {
        String modelsStr = visitee.certifiedModelNames() == null || visitee.certifiedModelNames().isEmpty() ? 
                "" : String.join(", ", visitee.certifiedModelNames());
        
        System.out.printf("%-30s | %-10s | %-30s%n", 
                visitee.email(), 
                visitee.companyName(), 
                modelsStr);
    }
}
