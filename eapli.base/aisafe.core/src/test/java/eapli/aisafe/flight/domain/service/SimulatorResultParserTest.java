package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimulatorResultParserTest {

    @Test
    public void testParseValidSuccessfulJson() {
        // Arrange
        String json = "{\n" +
                "  \"success\": true,\n" +
                "  \"failure_reason\": \"\",\n" +
                "  \"passed\": true,\n" +
                "  \"predicted_fuel_consumed_kg\": 1234.5,\n" +
                "  \"total_time_seconds\": 3600.0,\n" +
                "  \"total_distance_m\": 500000.0,\n" +
                "  \"fuel_consumed_kg\": 1200.0,\n" +
                "  \"fuel_remaining_kg\": 8800.0\n" +
                "}";
        // Act
        FlightSimulationResultDTO result = SimulatorResultParser.parse(json);

        // Assert
        assertTrue(result.success);
        assertEquals("", result.failureReason);
        assertTrue(result.breguetPassed);
        assertEquals(1234.5, result.predictedFuelConsumed, 0.01);
        assertEquals(3600L, result.totalTimeSeconds);
        assertEquals(500000.0, result.totalDistance, 0.01);
        assertEquals(1200.0, result.fuelConsumed, 0.01);
        assertEquals(8800.0, result.fuelRemaining, 0.01);
    }

    @Test
    public void testParseFailedSimulationJson() {
        // Arrange
        String json = "{\n" +
                "  \"success\": false,\n" +
                "  \"failure_reason\": \"Crashed due to bad weather\",\n" +
                "  \"passed\": false,\n" +
                "  \"predicted_fuel_consumed_kg\": 0.0,\n" +
                "  \"total_time_seconds\": 120.0,\n" +
                "  \"total_distance_m\": 15000.0,\n" +
                "  \"fuel_consumed_kg\": 500.0,\n" +
                "  \"fuel_remaining_kg\": 9500.0\n" +
                "}";
        // Act
        FlightSimulationResultDTO result = SimulatorResultParser.parse(json);

        // Assert
        assertFalse(result.success);
        assertEquals("Crashed due to bad weather", result.failureReason);
        assertFalse(result.breguetPassed);
        assertEquals(120L, result.totalTimeSeconds);
    }

    @Test
    public void testParseIncompleteJsonDefaultsToSafeValues() {
        // Arrange
        // JSON missing success, passed, and total_time
        String json = "{\n" +
                "  \"fuel_consumed_kg\": 100.5\n" +
                "}";
        // Act
        FlightSimulationResultDTO result = SimulatorResultParser.parse(json);

        // Assert
        assertFalse(result.success); // Default boolean is false
        assertEquals("", result.failureReason); // Default string is ""
        assertFalse(result.breguetPassed);
        assertEquals(0L, result.totalTimeSeconds); // Default double/long is 0
        assertEquals(100.5, result.fuelConsumed, 0.01);
    }

    @Test
    public void testParseEmptyJsonThrowsException() {
        // Arrange
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> SimulatorResultParser.parse("   \n  "));
        assertThrows(IllegalArgumentException.class, () -> SimulatorResultParser.parse(null));
    }
}
