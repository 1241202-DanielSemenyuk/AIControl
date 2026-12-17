package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.aircraft.application.AddAircraftController;
import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.app.user.server.server.ProtocolRequest;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

public class AddAircraftRequest implements ProtocolRequest {

    private final AddAircraftController controller;
    private final String originalRequest;
    private final String[] arguments;

    public AddAircraftRequest() {
        this("", new String[0]);
    }

    public AddAircraftRequest(final String originalRequest, final String[] arguments) {
        this.controller = new AddAircraftController();
        this.originalRequest = originalRequest == null ? "" : originalRequest;
        this.arguments = arguments == null ? new String[0] : Arrays.copyOf(arguments, arguments.length);
    }

    @Override
    public String execute() {
        if (arguments.length < 10) {
            return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest,
                    "Expected: ADD_AIRCRAFT,<registration>,<firstClassSeats>,<businessClassSeats>,<economyClassSeats>,"
                            + "<manufacturingDate>,<modelName>,<manufacturerName>,<engineName>,<engineManufacturerName>,<countryName>");
        }

        try {
            final String registration = arguments[0].trim();
            final int firstClassSeats = parseSeatCount(arguments[1], "first class seats");
            final int businessClassSeats = parseSeatCount(arguments[2], "business class seats");
            final int economyClassSeats = parseSeatCount(arguments[3], "economy class seats");
            final LocalDate manufacturingDate = LocalDate.parse(arguments[4].trim());
            final String modelName = arguments[5].trim();
            final String manufacturerName = arguments[6].trim();
            final String engineName = arguments[7].trim();
            final String engineManufacturerName = arguments[8].trim();
            final String countryName = arguments[9].trim();

            final AircraftModel selectedModel = resolveAircraftModel(modelName, manufacturerName);
            final EngineModel selectedEngine = resolveCompatibleEngine(selectedModel, engineName, engineManufacturerName);
            final Country selectedCountry = resolveCountry(countryName);

            final Aircraft aircraft = controller.addAircraft(registration, firstClassSeats, businessClassSeats,
                    economyClassSeats, manufacturingDate, selectedModel, selectedEngine, selectedCountry);

            return "SUCCESS: Aircraft " + aircraft.identity() + " added successfully.";
        } catch (final DateTimeParseException | IllegalArgumentException | IllegalStateException e) {
            return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, e.getMessage());
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }

    private int parseSeatCount(final String value, final String fieldName) {
        try {
            final int parsed = Integer.parseInt(value.trim());
            if (parsed < 0) {
                throw new IllegalArgumentException(fieldName + " cannot be negative.");
            }
            return parsed;
        } catch (final NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer.");
        }
    }

    private AircraftModel resolveAircraftModel(final String modelName, final String manufacturerName) {
        for (final AircraftModel model : controller.getAvailableModels()) {
            if (model != null
                    && model.modelName() != null
                    && model.manufacturer() != null
                    && model.modelName().toString().equalsIgnoreCase(modelName)
                    && model.manufacturer().name().toString().equalsIgnoreCase(manufacturerName)) {
                return model;
            }
        }
        throw new IllegalStateException("Aircraft model not found: " + manufacturerName + " / " + modelName);
    }

    private EngineModel resolveCompatibleEngine(final AircraftModel model, final String engineName,
                                                final String engineManufacturerName) {
        for (final EngineModel engine : controller.getCompatibleEnginesForModel(model)) {
            if (engine != null
                    && engine.name() != null
                    && engine.manufacturer() != null
                    && engine.name().toString().equalsIgnoreCase(engineName)
                    && engine.manufacturer().name().toString().equalsIgnoreCase(engineManufacturerName)) {
                return engine;
            }
        }
        throw new IllegalStateException("Compatible engine not found: " + engineManufacturerName + " / " + engineName);
    }

    private Country resolveCountry(final String countryName) {
        for (final Country country : controller.getAvailableCountries()) {
            if (country != null && country.name() != null && country.name().toString().equalsIgnoreCase(countryName)) {
                return country;
            }
        }
        throw new IllegalStateException("Country not found: " + countryName);
    }
}
