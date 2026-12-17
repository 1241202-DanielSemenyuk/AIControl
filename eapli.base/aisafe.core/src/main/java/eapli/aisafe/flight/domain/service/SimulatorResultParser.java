package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.dto.FlightSimulationResultDTO;

public class SimulatorResultParser {


    public static FlightSimulationResultDTO parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("Simulation output is empty.");
        }

        boolean breguetPassed = extractBoolean(json, "\"passed\":");
        double predictedFuelConsumed = extractDouble(json, "\"predicted_fuel_consumed_kg\":");

        boolean success = extractBoolean(json, "\"success\":");
        String failureReason = extractString(json, "\"failure_reason\":");
        long totalTime = (long) extractDouble(json, "\"total_time_seconds\":");
        double totalDistance = extractDouble(json, "\"total_distance_m\":");
        double fuelConsumed = extractDouble(json, "\"fuel_consumed_kg\":");
        double fuelRemaining = extractDouble(json, "\"fuel_remaining_kg\":");

        return new FlightSimulationResultDTO(success, failureReason, breguetPassed, fuelConsumed, fuelRemaining,
                predictedFuelConsumed, totalDistance, totalTime);
    }

    private static boolean extractBoolean(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1)
            return false;
        idx += key.length();
        int endIdx = json.indexOf(",", idx);
        if (endIdx == -1)
            endIdx = json.indexOf("}", idx);
        if (endIdx == -1)
            return false;
        String val = json.substring(idx, endIdx).trim();
        return Boolean.parseBoolean(val);
    }

    private static double extractDouble(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1)
            return 0.0;
        idx += key.length();
        int endIdx = json.indexOf(",", idx);
        if (endIdx == -1)
            endIdx = json.indexOf("}", idx);
        if (endIdx == -1)
            return 0.0;
        String val = json.substring(idx, endIdx).trim();
        try {
            return Double.parseDouble(val);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private static String extractString(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1)
            return "";
        idx += key.length();
        int startQuote = json.indexOf("\"", idx);
        if (startQuote == -1)
            return "";
        int endQuote = json.indexOf("\"", startQuote + 1);
        if (endQuote == -1)
            return "";
        return json.substring(startQuote + 1, endQuote);
    }
}
