package eapli.aisafe.app.user.server.weatherperson;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registerweatherdata.DTO.AirControlAreaDTO;
import eapli.aisafe.registerweatherdata.application.RegisterWeatherDataController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

public class RegisterWeatherDataRequest implements ProtocolRequest {

    private static final int EXPECTED_ARGUMENTS = 8;

    private final String originalRequest;
    private final String[] arguments;
    private RegisterWeatherDataController controller;

    public RegisterWeatherDataRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    private RegisterWeatherDataController getController() {
        if (controller == null) {
            controller = new RegisterWeatherDataController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories());
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final RegisterWeatherDataController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (arguments.length != EXPECTED_ARGUMENTS) {
            return ProtocolRequestUtils.buildBadRequest(originalRequest,
                    "Usage: REGISTER_WEATHER_DATA,<windSpeed>,<windDirection>,<date(YYYY-MM-DD)>,"
                            + "<airControlAreaCode>,<lat1>,<lon1>,<lat2>,<lon2>");
        }

        try {
            final double windSpeed = parseFiniteDouble(arguments[0], "wind speed");
            final double windDirection = parseFiniteDouble(arguments[1], "wind direction");
            final LocalDate date = LocalDate.parse(arguments[2]);
            final long areaCode = Long.parseLong(arguments[3]);
            final double lat1 = parseFiniteDouble(arguments[4], "latitude 1");
            final double lon1 = parseFiniteDouble(arguments[5], "longitude 1");
            final double lat2 = parseFiniteDouble(arguments[6], "latitude 2");
            final double lon2 = parseFiniteDouble(arguments[7], "longitude 2");

            if (areaCode <= 0) {
                throw new IllegalArgumentException("Air control area code must be positive.");
            }

            final boolean registered = getController().registerWeatherData(
                    windSpeed, windDirection, date, new AirControlAreaDTO(areaCode),
                    lat1, lon1, lat2, lon2);

            return registered
                    ? "SUCCESS: Weather data registered."
                    : "ERROR: Weather data was not registered.";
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

    private double parseFiniteDouble(final String rawValue, final String fieldName) {
        try {
            final double value = Double.parseDouble(rawValue);
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(fieldName + " must be finite.");
            }
            return value;
        } catch (final NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }
}
