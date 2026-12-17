package eapli.aisafe.atcClient.application;

import eapli.aisafe.app.user.atcClientApp.DTO.PilotProxyDTO;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyPilotController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import net.bytebuddy.asm.Advice;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ATCProxyPilotControllerTest {

    private ATCClient client;
    private ATCProxyPilotController controller;

    @Before
    public void setUp() {
        client = mock(ATCClient.class);
        controller = new ATCProxyPilotController(client);
    }

    @Test
    public void ensureGetAircraftModelsReturnsListOnSuccess() throws IOException {
        // Arrange
        List<String> expectedModels = Arrays.asList("1 - Boeing 737", "2 - Airbus A320");
        when(client.receiveList("MODEL_LIST_START", "MODEL_LIST_END")).thenReturn(expectedModels);

        // Act
        List<String> result = controller.getAircraftModels();

        // Assert
        assertEquals(expectedModels, result);
        verify(client).send("LIST_AIRCRAFT_MODELS");
    }

    @Test
    public void ensureGetAircraftModelsReturnsNullOnIOException() throws IOException {
        // Arrange
        doThrow(new IOException("Timeout")).when(client).send(anyString());

        // Act
        List<String> result = controller.getAircraftModels();

        // Assert
        assertNull(result);
    }

    @Test
    public void ensureAddPilotSendsCorrectCommandAndReturnsResponse() throws IOException {
        // Arrange
        String username = "jdoe";
        String password = "Password1";
        String firstName = "John";
        String lastName = "Doe";
        String email = "jdoe@aisafe.com";
        String phone = "+351911222333";
        String clearanceDate = "2025-12-31";

        SkillAssessmentDTO skillAssessmentDTO =
                new SkillAssessmentDTO("Muita Skill",
                        LocalDate.parse("2020-01-01"));

        SkillAssessmentDTO[] assessments = {skillAssessmentDTO};

        String model1 = "1";
        String model2 = "2";
        String[] models = {model1, model2};

        String expectedResponse = "SUCCESS: Pilot added";

        when(client.receive()).thenReturn(expectedResponse);

        PilotProxyDTO pilotProxyDTO = new PilotProxyDTO(
                username,
                password,
                firstName,
                lastName,
                email,
                phone,
                clearanceDate,
                models,
                assessments);

        // Act
        String result = controller.addPilot(pilotProxyDTO);

        // Assert
        assertEquals(expectedResponse, result);

        String expectedCommand =
                "ADD_PILOT," +
                        username + "," +
                        password + "," +
                        firstName + "," +
                        lastName + "," +
                        email + "," +
                        phone + "," +
                        clearanceDate +
                        ",MODELS," +
                        model1 + "," +
                        model2 +
                        ",SKILLS," +
                        "Muita Skill," +
                        "2020-01-01";

        verify(client).send(expectedCommand);
    }

    @Test
    public void ensureListPilotsSendsCorrectCommandAndReturnsList() throws IOException {
        List<String> expectedPilots = Arrays.asList("pilot1@test.com,1,[1, 2]", "pilot2@test.com,1,[1]");
        when(client.receiveList("PILOTS_LIST_START", "PILOTS_LIST_END")).thenReturn(expectedPilots);

        List<String> result = controller.listPilots(0, 10);

        assertEquals(expectedPilots, result);
        verify(client).send("LIST_PILOTS,0,10");
    }

    @Test
    public void ensureGetActivePilotsSendsCorrectCommandAndReturnsList() throws IOException {
        List<String> expectedPilots = Arrays.asList("pilot1@test.com,1", "pilot2@test.com,1");
        when(client.receiveList("ACTIVE_PILOTS_START", "ACTIVE_PILOTS_END")).thenReturn(expectedPilots);

        List<String> result = controller.getActivePilots();

        assertEquals(expectedPilots, result);
        verify(client).send("GET_ACTIVE_PILOTS");
    }

    @Test
    public void ensureDeactivatePilotSendsCorrectCommandAndReturnsResponse() throws IOException {
        String expectedResponse = "SUCCESS: Pilot pilot1@test.com deactivated.";
        when(client.receive()).thenReturn(expectedResponse);

        String result = controller.deactivatePilot("pilot1@test.com");

        assertEquals(expectedResponse, result);
        verify(client).send("DEACTIVATE_PILOT,pilot1@test.com");
    }
}
