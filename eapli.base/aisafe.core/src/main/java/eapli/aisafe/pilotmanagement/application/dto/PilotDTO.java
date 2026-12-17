package eapli.aisafe.pilotmanagement.application.dto;

import java.util.Set;

/**
 * Data Transfer Object representing a Pilot.
 */
public class PilotDTO {
    private final String email;
    private final Long companyId;
    private final String companyName;
    private final Set<Long> certifiedAircraftModelIds;
    private final Set<String> certifiedModelNames;

    public PilotDTO(final String email, final Long companyId, final String companyName, final Set<Long> certifiedAircraftModelIds, final Set<String> certifiedModelNames) {
        this.email = email;
        this.companyId = companyId;
        this.companyName = companyName;
        this.certifiedAircraftModelIds = certifiedAircraftModelIds;
        this.certifiedModelNames = certifiedModelNames;
    }

    public String email() {
        return email;
    }

    public Long companyId() {
        return companyId;
    }

    public String companyName() {
        return companyName;
    }

    public Set<Long> certifiedAircraftModelIds() {
        return certifiedAircraftModelIds;
    }

    public Set<String> certifiedModelNames() {
        return certifiedModelNames;
    }
}
