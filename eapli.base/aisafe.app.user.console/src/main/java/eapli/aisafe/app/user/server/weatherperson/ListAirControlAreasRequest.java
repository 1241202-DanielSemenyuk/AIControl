package eapli.aisafe.app.user.server.weatherperson;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.consultweatherdata.application.ConsultWeatherDataController;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Arrays;
import java.util.List;

public class ListAirControlAreasRequest implements ProtocolRequest {
    private final String originalRequest;
    private final String[] arguments;
    private ConsultWeatherDataController controller;

    public ListAirControlAreasRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    private ConsultWeatherDataController getController() {
        if (controller == null) {
            controller = new ConsultWeatherDataController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories());
        }
        return controller;
    }

    @Override
    public String execute() {
        if (arguments.length != 0) {
            return ProtocolRequestUtils.buildBadRequest(
                    originalRequest, "Usage: LIST_AIR_CONTROL_AREAS");
        }

        try {
            final List<AirControlAreaDTO> areas = getController().getAirControlAreas();
            final StringBuilder response = new StringBuilder("AIR_CONTROL_AREA_LIST_START\n");
            for (final AirControlAreaDTO area : areas) {
                response.append(area.areaCode)
                        .append(',')
                        .append(area.name)
                        .append('\n');
            }
            return response.append("AIR_CONTROL_AREA_LIST_END").toString();
        } catch (final Exception e) {
            return ProtocolRequestUtils.buildServerError(
                    originalRequest, "Unable to list air control areas: " + e.getMessage());
        }
    }

    /**
     * For testing purposes.
     */
    public void setController(final ConsultWeatherDataController controller) {
        this.controller = controller;
    }
}
