package eapli.aisafe.app.user.atcClientApp.application;

import eapli.aisafe.app.user.atcClientApp.DTO.PilotProxyDTO;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ATCProxyPilotController {
    private final ATCClient client;

    public ATCProxyPilotController(ATCClient client) {
        this.client = client;
    }

    public List<String> getAircraftModels() {
        try {
            client.send("LIST_AIRCRAFT_MODELS");
            return client.receiveList("MODEL_LIST_START", "MODEL_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing models: " + e.getMessage());
            return null;
        }
    }

    public String addPilot(PilotProxyDTO pilotProxyDTO) {
        try {
            StringBuilder sb = new StringBuilder("ADD_PILOT");
            sb.append(",").append(pilotProxyDTO.username)
              .append(",").append(pilotProxyDTO.password)
              .append(",").append(pilotProxyDTO.firstName)
              .append(",").append(pilotProxyDTO.lastName)
              .append(",").append(pilotProxyDTO.email)
              .append(",").append(pilotProxyDTO.phone)
              .append(",").append(pilotProxyDTO.clearanceDate);

            sb.append(",MODELS");
            
            for (String modelId : pilotProxyDTO.modelIds) {
                sb.append(",").append(modelId);
            }

            sb.append(",SKILLS");
            for(SkillAssessmentDTO skillAssessment : pilotProxyDTO.skillAssessments) {
                sb.append(",").append(skillAssessment.skill());
                sb.append(",").append(skillAssessment.lastRenewalDate());

            }
            
            client.send(sb.toString());
            return client.receive();
        } catch (IOException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public List<String> listPilots(int page, int pageSize) {
        try {
            client.send("LIST_PILOTS," + page + "," + pageSize);
            return client.receiveList("PILOTS_LIST_START", "PILOTS_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing pilots: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<String> getActivePilots() {
        try {
            client.send("GET_ACTIVE_PILOTS");
            return client.receiveList("ACTIVE_PILOTS_START", "ACTIVE_PILOTS_END");
        } catch (IOException e) {
            System.err.println("Error getting active pilots: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public String deactivatePilot(String email) {
        try {
            client.send("DEACTIVATE_PILOT," + email);
            return client.receive();
        } catch (IOException e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
