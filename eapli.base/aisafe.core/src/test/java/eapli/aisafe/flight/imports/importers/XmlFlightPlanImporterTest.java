package eapli.aisafe.flight.imports.importers;

import eapli.aisafe.flight.imports.dto.FlightPlanDTO;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class XmlFlightPlanImporterTest {

    private final XmlFlightPlanImporter importer = new XmlFlightPlanImporter();

    @Test
    public void shouldImportValidXmlFlightPlan() throws IOException {
        // Arrange
        String content = Files.readString(Path.of("DSL/demo/valid_plan.xml"));

        // Act
        FlightPlanDTO dto = importer.importPlan(content);

        // Assert
        assertNotNull(dto);
        assertEquals("TP1234", dto.flightDesignator);
        assertEquals("regular", dto.type);
    }

    @Test
    public void shouldThrowExceptionWhenImportingInvalidXml() throws IOException {
        // Arrange
        String content = Files.readString(Path.of("DSL/demo/syntax_error.xml"));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> importer.importPlan(content));
        assertTrue(exception.getMessage().contains("Lexical/Syntactic errors in XML"));
    }

    @Test
    public void shouldThrowExceptionWhenParsingFailsToGenerateTree() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> importer.importPlan(""));
    }
}
