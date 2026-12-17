package eapli.aisafe.app.backoffice.console.presentation.collaborator;

import eapli.aisafe.registercollaborator.dto.CollaboratorDTO;
import eapli.framework.visitor.Visitor;

public class CollaboratorDTOPrinter implements Visitor<CollaboratorDTO> {
    @Override
    public void visit(final CollaboratorDTO visitee) {
        System.out.printf("%-25s | %-30s | %-20s\n",
                visitee.getName(),
                visitee.getEmail(),
                visitee.getRole());
    }
}