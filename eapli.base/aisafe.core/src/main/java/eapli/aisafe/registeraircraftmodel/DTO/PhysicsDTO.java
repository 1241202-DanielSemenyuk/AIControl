package eapli.aisafe.registeraircraftmodel.DTO;

public class PhysicsDTO {

    public final double emptyWeight;
    public final double maxTakeOffWeight;
    public final double maxZeroFuelWeight;
    public final double maxFuelCapacity;
    public final int maxPassengerCapacity;

    public PhysicsDTO(double emptyWeight, double maxTakeOffWeight, double maxZeroFuelWeight, double maxFuelCapacity,
                      int maxPassengerCapacity) {
        this.emptyWeight = emptyWeight;
        this.maxTakeOffWeight = maxTakeOffWeight;
        this.maxZeroFuelWeight = maxZeroFuelWeight;
        this.maxFuelCapacity = maxFuelCapacity;
        this.maxPassengerCapacity = maxPassengerCapacity;
    }

}
