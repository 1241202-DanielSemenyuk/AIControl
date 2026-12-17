package eapli.aisafe.simulationreport.exception;

public class SimulationParseException extends RuntimeException {
    public SimulationParseException(String message) {
        super(message);
    }

    public SimulationParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
