package eapli.aisafe.app.user.server.pilotClientApp;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.server.ProtocolResponseBuilder;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.flight.application.InsertWeatherDataController;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class GetWeatherDataForAcaAndFlightPlanRequest implements ProtocolRequest {

    private final String rawInput;
    private final String[] arguments;

    public GetWeatherDataForAcaAndFlightPlanRequest(final String rawInput, final String[] arguments) {
        this.rawInput = rawInput;
        this.arguments = arguments;
    }

    @Override
    public String execute() {
        if (arguments.length < 2) {
            return ProtocolRequestUtils.buildBadRequest(rawInput,
                    "Usage: GET_WEATHER_FOR_ACA_AND_FP,acaCode,flightPlanId");
        }

        try {
            Long acaCode = Long.parseLong(arguments[0]);
            Long flightPlanId = Long.parseLong(arguments[1]);

            InsertWeatherDataController controller = new InsertWeatherDataController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories());

            Iterable<WeatherDataDTO> records = controller.getWeatherDataForAcaAndFlightPlan(acaCode, flightPlanId);

            ProtocolResponseBuilder builder = new ProtocolResponseBuilder();
            for (WeatherDataDTO r : records) {
                // weatherDataId,day,acaCode,windSpeed,windDirection,minLat,maxLat,minLon,maxLon,minElev,maxElev
                builder.addRow(String.format(java.util.Locale.US, "%d,%s,%d,%.2f,%.2f,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f",
                        r.weatherDataId, r.day.toString(), r.areaCode, r.windSpeed, r.windDirection,
                        r.minLatitude, r.maxLatitude, r.minLongitude, r.maxLongitude, r.minElevation, r.maxElevation));
            }
            return builder.build();

        } catch (NumberFormatException e) {
            return ProtocolRequestUtils.buildBadRequest(rawInput, "acaCode and flightPlanId must be numbers");
        } catch (Exception e) {
            return ProtocolRequestUtils.buildServerError(rawInput, e.getMessage());
        }
    }
}
