package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.framework.actions.Action;

public class TestFlightPlanAction implements Action {

    @Override
    public boolean execute() {
        return new TestFlightPlanUI().show();
    }
}
