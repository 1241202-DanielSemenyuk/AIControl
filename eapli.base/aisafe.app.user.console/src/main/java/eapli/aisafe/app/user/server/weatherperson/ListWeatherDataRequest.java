package eapli.aisafe.app.user.server.weatherperson;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.consultweatherdata.application.ConsultWeatherDataController;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

public class ListWeatherDataRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private ConsultWeatherDataController controller;

    public ListWeatherDataRequest(final String originalRequest, final String[] arguments) {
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

    /**
     * For testing purposes.
     */
    public void setController(final ConsultWeatherDataController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (arguments.length != 2) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest,
                    "Usage: LIST_WEATHER_DATA,<date(YYYY-MM-DD)>,<airControlAreaCode>");
        }

        try {
            final LocalDate date = LocalDate.parse(arguments[0]);
            final long areaCode = Long.parseLong(arguments[1]);
            if (areaCode <= 0) {
                throw new IllegalArgumentException("Air control area code must be positive.");
            }

            final List<WeatherDataDTO> records = getController().consultWeatherData(date, areaCode);
            final StringBuilder response = new StringBuilder("WEATHER_DATA_LIST_START\n");
            for (final WeatherDataDTO record : records) {
                response.append(record.weatherDataId).append(',')
                        .append(record.day).append(',')
                        .append(record.areaCode).append(',')
                        .append(record.windSpeed).append(',')
                        .append(record.windDirection).append(',')
                        .append(record.minLatitude).append(',')
                        .append(record.maxLatitude).append(',')
                        .append(record.minLongitude).append(',')
                        .append(record.maxLongitude).append(',')
                        .append(record.minElevation).append(',')
                        .append(record.maxElevation).append('\n');
            }
            return response.append("WEATHER_DATA_LIST_END").toString();
        } catch (final DateTimeParseException e) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Date must use the YYYY-MM-DD format.");
        } catch (final NumberFormatException e) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, "Air control area code must be a valid integer.");
        } catch (final IllegalArgumentException e) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest, e.getMessage());
        } catch (final Exception e) {
            return ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
