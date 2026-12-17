package eapli.aisafe.aircraft.DTO;

import eapli.aisafe.aircraft.domain.AircraftRegistration;

/**
 * Data Transfer Object (DTO) representing an Aircraft.
 * <p>
 * This DTO is used to transfer aircraft information from the application/domain
 * layers to the presentation layer, preventing domain entities from leaking into the UI.
 * It contains primitive representations of the aircraft's internal state.
 * </p>
 */
public class AircraftDTO {
    public final AircraftRegistration aircraftRegistration;
    public final int cabinConfiguration;
    public final String operationalStatus;
    public final String makerName;
    public final String modelName;
    public final int age;


    /**
     * Constructs an AircraftDTO with basic information.
     * Used primarily when full model/maker/age information is not required.
     *
     * @param aircraftRegistration the registration code of the aircraft.
     * @param cabinConfiguration the total passenger capacity.
     * @param operationalStatus the current status (e.g., active, inactive).
     */
    public AircraftDTO(final AircraftRegistration aircraftRegistration, final int cabinConfiguration, final String operationalStatus){
        this.aircraftRegistration = aircraftRegistration;
        this.cabinConfiguration = cabinConfiguration;
        this.operationalStatus = operationalStatus;
        this.makerName = "N/A";
        this.modelName = "N/A";
        this.age = -1;
    }

    /**
     * Constructs a fully populated AircraftDTO.
     *
     * @param aircraftRegistration the registration code of the aircraft.
     * @param cabinConfiguration the total passenger capacity.
     * @param operationalStatus the current status.
     * @param makerName the name of the manufacturer.
     * @param modelName the name of the model.
     * @param age the age of the aircraft.
     */
    public AircraftDTO(final AircraftRegistration aircraftRegistration, final int cabinConfiguration, 
                       final String operationalStatus, final String makerName, final String modelName, final int age) {
        this.aircraftRegistration = aircraftRegistration;
        this.cabinConfiguration = cabinConfiguration;
        this.operationalStatus = operationalStatus;
        this.makerName = makerName;
        this.modelName = modelName;
        this.age = age;
    }
}
