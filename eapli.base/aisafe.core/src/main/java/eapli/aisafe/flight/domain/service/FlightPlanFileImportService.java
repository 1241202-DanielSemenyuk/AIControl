package eapli.aisafe.flight.domain.service;

import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.flight.imports.dto.FlightPlanDTO;
import eapli.aisafe.flight.imports.validation.FlightPlanSemanticValidator;
import eapli.aisafe.flight.imports.validation.ValidationResult;
import eapli.aisafe.flight.imports.importers.FlightPlanImporter;
import eapli.aisafe.flight.imports.importers.FlightPlanImporterFactory;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.domain.repositories.TransactionalContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Service to handle the import of a Flight Plan from a file.
 * Coordinates lexical, syntactic, and semantic validation,
 * as well as the creation of the underlying Flight if necessary.
 */
public class FlightPlanFileImportService {

    private final CreateFlightService createFlightService;
    private final CreateFlightPlanService createFlightPlanService;
    private final FlightRepository flightRepo;

    public FlightPlanFileImportService(FlightRepository flightRepo, FlightRouteRepository routeRepo,
            AircraftRepository aircraftRepo, PilotRepository pilotRepo, TransactionalContext tx) {
        this.flightRepo = flightRepo;
        this.createFlightService = new CreateFlightService(flightRepo, routeRepo, aircraftRepo, pilotRepo, tx);
        this.createFlightPlanService = new CreateFlightPlanService(flightRepo, tx);
    }

    public void importFlightPlan(String fileContent, FlightPlanContent.Type type, String aircraftRegistration,
            String pilotEmail) {
        try {
            FlightPlanImporter importer = FlightPlanImporterFactory.getImporter(type);
            FlightPlanDTO dto = importer.importPlan(fileContent);

            validateSemantic(dto);

            ensureFlightExists(dto, aircraftRegistration, pilotEmail);

            LocalDateTime departureDate = extractDepartureDate(dto);

            createFlightPlanService.createFlightPlan(dto.flightDesignator, fileContent, type, departureDate);

        } catch (Exception e) {
            throw new RuntimeException("Failed to import flight plan: " + e.getMessage(), e);
        }
    }

    private void validateSemantic(FlightPlanDTO dto) {
        FlightPlanSemanticValidator validator = new FlightPlanSemanticValidator();
        ValidationResult validationResult = validator.validate(dto);

        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Semantic validation failed:\n" +
                    validationResult.getErrors().stream()
                            .map(eapli.aisafe.flight.imports.validation.ValidationError::getMessage)
                            .collect(java.util.stream.Collectors.joining(",\n")));
        }
    }

    private void ensureFlightExists(FlightPlanDTO dto, String aircraftRegistration, String pilotEmail) {
        String designator = dto.flightDesignator;
        if (flightRepo.ofIdentity(new FlightDesignator(designator)).isEmpty()) {
            String routeCode = dto.route.routeCode;
            createFlightService.createFlight(designator, routeCode, aircraftRegistration, pilotEmail);
        }
    }

    // Converts the date to the specified format
    private LocalDateTime extractDepartureDate(FlightPlanDTO dto) {
        String dateStr = dto.route.departure.date.replace("\"", "").trim().replace(" ", "T");
        try {
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        }
    }
}