package eapli.aisafe.app.user.atcClientApp.DTO;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;

public class PilotProxyDTO {

    public final String username;
    public final String password;
    public final String firstName;
    public final String lastName;
    public final String email;
    public final String phone;
    public final String clearanceDate;
    public final String[] modelIds;
    public final SkillAssessmentDTO[] skillAssessments;



    public PilotProxyDTO(String username, String password, String firstName, String lastName, String email, String phone, String clearanceDate, String[] modelIds, SkillAssessmentDTO[] skillAssessments) {
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.clearanceDate = clearanceDate;
        this.modelIds = modelIds;
        this.skillAssessments = skillAssessments;
    }
}
