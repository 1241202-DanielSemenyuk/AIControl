package eapli.aisafe.app.backoffice.console.presentation.collaborator;

import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.framework.visitor.Visitor;

public class AirTransportCompanyPrinter implements Visitor<AirTransportCompany> {
    @Override
    public void visit(final AirTransportCompany visitee) {
        System.out.printf("%-10s %-30s", visitee.identity(), visitee.name());
    }
}