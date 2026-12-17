package eapli.aisafe.app.backoffice.console.presentation.collaborator;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.framework.visitor.Visitor;

public class AirControlAreaPrinter implements Visitor<AirControlArea> {
    @Override
    public void visit(final AirControlArea visitee) {
        System.out.printf("%-20s", visitee.identity());
    }
}