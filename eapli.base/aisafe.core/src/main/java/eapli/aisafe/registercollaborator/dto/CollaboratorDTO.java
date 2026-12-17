package eapli.aisafe.registercollaborator.dto;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pure Data Transfer Object (DTO) to transfer Collaborator data
 * (ATCCollaborator or FlightControlOperator) from the Application layer to the UI.
 */
@DTO
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CollaboratorDTO {

    public String name;
    public String email;
    public String role;
}