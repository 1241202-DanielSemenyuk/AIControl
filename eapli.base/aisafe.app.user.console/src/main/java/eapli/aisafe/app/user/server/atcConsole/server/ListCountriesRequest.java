package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.aircraft.application.AddAircraftController;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.countrymanagement.domain.Country;

public class ListCountriesRequest implements ProtocolRequest {

    private final String originalRequest;
    private AddAircraftController controller;

    public ListCountriesRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
    }

    private AddAircraftController getController() {
        if (controller == null) {
            controller = new AddAircraftController();
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final AddAircraftController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        try {
            final Iterable<Country> countries = getController().getAvailableCountries();
            final StringBuilder sb = new StringBuilder();
            sb.append("COUNTRY_LIST_START\n");
            for (final Country country : countries) {
                sb.append(String.format("%d,%s\n",
                        country.identity(),
                        country.name().toString()));
            }
            sb.append("COUNTRY_LIST_END");
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
