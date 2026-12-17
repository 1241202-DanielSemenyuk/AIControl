package eapli.aisafe.pilotmanagement.application.dto;

import eapli.aisafe.pilotmanagement.domain.Pilot;

import java.util.ArrayList;
import java.util.List;

public class PilotDTOMapper {

    /**
     * Converts a {@link Pilot} aggregate root to a {@link PilotDTO} carrying only raw identifiers.
     *
     * <p><b>Contract:</b> {@code companyName} will be {@code null} and {@code certifiedModelNames}
     * will be an empty set. This overload is intended for write-confirmation responses (e.g., US075)
     * where human-readable names are not required. Use
     * {@link #toDTO(Pilot, String, eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository)}
     * for listing scenarios that require resolved names (e.g., US076).</p>
     *
     * @param pilot the Pilot aggregate root to convert; must not be {@code null}
     * @return an immutable {@link PilotDTO} with {@code companyName == null} and empty {@code certifiedModelNames}
     * @throws IllegalArgumentException if {@code pilot} is {@code null}
     */
    public static PilotDTO toDTO(Pilot pilot) {

        if (pilot == null) {
            throw new IllegalArgumentException("Pilot cannot be null");
        }
        return new PilotDTO(pilot.userProfileId().toString(), pilot.companyId(), null, pilot.certifiedAircraftModelIds(), java.util.Collections.emptySet());
    }

    public static PilotDTO toDTO(Pilot pilot, String companyName, eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository modelRepository) {
        if (pilot == null) {
            throw new IllegalArgumentException("Pilot cannot be null");
        }
        java.util.Set<String> modelNames = new java.util.HashSet<>();
        if (modelRepository != null) {
            Iterable<eapli.aisafe.registeraircraftmodel.domain.AircraftModel> models = modelRepository.findAllByIds(pilot.certifiedAircraftModelIds());
            for (eapli.aisafe.registeraircraftmodel.domain.AircraftModel model : models) {
                modelNames.add(model.modelName().value());
            }
        }
        return new PilotDTO(pilot.userProfileId().toString(), pilot.companyId(), companyName, pilot.certifiedAircraftModelIds(), modelNames);
    }

    public static Iterable<PilotDTO> toDTOs(Iterable<Pilot> pilots) {
        if (pilots == null) {
            throw new IllegalArgumentException("Pilots iterable cannot be null");
        }
        List<PilotDTO> dtos = new ArrayList<>();
        for (Pilot p : pilots) {
            dtos.add(toDTO(p));
        }
        return dtos;
    }
}
