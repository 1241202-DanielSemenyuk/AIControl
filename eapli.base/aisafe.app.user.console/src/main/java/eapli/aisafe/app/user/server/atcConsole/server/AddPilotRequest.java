package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.pilotmanagement.application.AddPilotController;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;

import java.time.LocalDate;
import java.util.*;

public class AddPilotRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private AddPilotController controller;

    public AddPilotRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
        this.arguments = arguments;
    }

    private AddPilotController getController() {
        if (controller == null) {
            controller = new AddPilotController();
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final AddPilotController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        if (arguments.length < 8) {
            return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest,
                    "Usage: ADD_PILOT,<username>,<password>,<firstName>,<lastName>,<email>,<phone>, <clearanceDate(YYYY-MM-DD)>,<modelIds...>, <skill assessments...>,");
        }

        try {
            final String username = arguments[0].trim();
            final String password = arguments[1].trim();
            final String firstName = arguments[2].trim();
            final String lastName = arguments[3].trim();
            final String email = arguments[4].trim();
            final String phone = arguments[5].trim();
            final LocalDate clearanceDate = LocalDate.parse(arguments[6].trim());

            int modelsIndex = -1;
            int skillsIndex = -1;

            for (int i = 7; i < arguments.length; i++) {
                if ("MODELS".equals(arguments[i])) {
                    modelsIndex = i;
                } else if ("SKILLS".equals(arguments[i])) {
                    skillsIndex = i;
                }
            }

            if (modelsIndex == -1 || skillsIndex == -1) {
                throw new IllegalArgumentException("Invalid protocol format.");
            }

            Set<Long> modelIds = new HashSet<>();

            for (int i = modelsIndex + 1; i < skillsIndex; i++) {
                modelIds.add(Long.parseLong(arguments[i].trim()));
            }

            List<SkillAssessmentDTO> skillAssessmentDTOList = new ArrayList<>();

            for (int i = skillsIndex + 1; i < arguments.length; i += 2) {

                String skill = arguments[i].trim();

                if (i + 1 >= arguments.length) {
                    throw new IllegalArgumentException(
                            "Missing renewal date for skill: " + skill);
                }

                LocalDate renewalDate =
                        LocalDate.parse(arguments[i + 1].trim());

                skillAssessmentDTOList.add(
                        new SkillAssessmentDTO(skill, renewalDate));
            }

            final UserRegistryDTO userDto = new UserRegistryDTO(username, password, firstName, lastName, email,
                    AiSafeRoles.PILOT.toString(), phone, skillAssessmentDTOList, clearanceDate);

            getController().addPilot(userDto, modelIds);
            return "SUCCESS: Pilot " + username + " added.";
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
