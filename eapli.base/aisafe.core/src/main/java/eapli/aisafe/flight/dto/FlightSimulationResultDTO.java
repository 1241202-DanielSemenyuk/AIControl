package eapli.aisafe.flight.dto;

public class FlightSimulationResultDTO {

    public final boolean success;
    public final String failureReason;
    public final boolean breguetPassed;
    public final double fuelConsumed;
    public final double fuelRemaining;
    public final double predictedFuelConsumed;
    public final double totalDistance;
    public final long totalTimeSeconds;

    public FlightSimulationResultDTO(boolean success, String failureReason, boolean breguetPassed,
                                     double fuelConsumed, double fuelRemaining,
                                     double predictedFuelConsumed, double totalDistance, long totalTimeSeconds) {
        this.success = success;
        this.failureReason = failureReason;
        this.breguetPassed = breguetPassed;
        this.fuelConsumed = fuelConsumed;
        this.fuelRemaining = fuelRemaining;
        this.predictedFuelConsumed = predictedFuelConsumed;
        this.totalDistance = totalDistance;
        this.totalTimeSeconds = totalTimeSeconds;
    }
}
