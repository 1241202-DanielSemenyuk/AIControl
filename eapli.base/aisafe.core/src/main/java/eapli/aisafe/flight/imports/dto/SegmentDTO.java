package eapli.aisafe.flight.imports.dto;

public class SegmentDTO {
    public final String mode;
    public final CoordinateDTO start;
    public final CoordinateDTO end;

    public SegmentDTO(String mode, CoordinateDTO start, CoordinateDTO end) {
        this.mode = mode;
        this.start = start;
        this.end = end;
    }
}
