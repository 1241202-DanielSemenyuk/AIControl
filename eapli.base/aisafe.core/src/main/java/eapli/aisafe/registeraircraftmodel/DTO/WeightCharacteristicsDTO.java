package eapli.aisafe.registeraircraftmodel.DTO;

public class WeightCharacteristicsDTO {

    public final double dragCoefficient;
    public final double liftCoefficient;
    public final double wingArea;
    public final double aspectRatio;
    public final double serviceCeiling;
    public final double cruiseSpeed;
    public final String motorizationType;

    public WeightCharacteristicsDTO(double dragCoefficient, double liftCoefficient, double wingArea, double aspectRatio, double serviceCeiling, double cruiseSpeed, String motorizationType) {
        this.dragCoefficient = dragCoefficient;
        this.liftCoefficient = liftCoefficient;
        this.wingArea = wingArea;
        this.aspectRatio = aspectRatio;
        this.serviceCeiling = serviceCeiling;
        this.cruiseSpeed = cruiseSpeed;
        this.motorizationType = motorizationType;
    }

}
