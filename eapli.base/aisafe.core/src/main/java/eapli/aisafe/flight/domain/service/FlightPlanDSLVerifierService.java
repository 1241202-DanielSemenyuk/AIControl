package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.domain.FlightPlanContent;
import eapli.aisafe.flight.imports.dto.FlightPlanDTO;
import eapli.aisafe.flight.imports.importers.FlightPlanImporter;
import eapli.aisafe.flight.imports.importers.FlightPlanImporterFactory;
import eapli.aisafe.flight.imports.validation.FlightPlanSemanticValidator;
import eapli.aisafe.flight.imports.validation.ValidationResult;
import eapli.framework.domain.services.DomainService;

@DomainService
public class FlightPlanDSLVerifierService {

    public FlightPlanDTO verifyFlightPlanContent(String dsl, FlightPlanContent.Type type) throws Exception {

        FlightPlanImporter importer = FlightPlanImporterFactory.getImporter(type);
        FlightPlanDTO dto = importer.importPlan(dsl);

        FlightPlanSemanticValidator validator = new FlightPlanSemanticValidator();
        ValidationResult validationResult = validator.validate(dto);

        if (!validationResult.isValid()) {
            throw new IllegalArgumentException("Semantic validation failed: " +
                    validationResult.getErrors().stream()
                            .map(eapli.aisafe.flight.imports.validation.ValidationError::getMessage)
                            .reduce((a, b) -> a + ", " + b).orElse("Unknown error"));
        }

        return dto;
    }
}
