package eapli.aisafe.atcClient.application;

import eapli.aisafe.app.user.atcClientApp.DTO.AircraftProxyDTO;
import eapli.aisafe.app.user.atcClientApp.application.ATCProxyAircraftController;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ATCProxyAircraftControllerTest {

    private ATCClient client;
    private ATCProxyAircraftController controller;

    @Before
    public void setUp() {
        client = mock(ATCClient.class);
        controller = new ATCProxyAircraftController(client);
    }

    @Test
    public void ensureAddAircraftSendsCorrectCommand() throws IOException {
        // Arrange
        when(client.receive()).thenReturn("SUCCESS: Aircraft added");

        AircraftProxyDTO dto = new AircraftProxyDTO("CS-TPA", 10, 20, 150, "2020-01-01", "787", "Boeing", "GEnx", "GE", "Portugal");
        // Act
        String result = controller.addAircraft(dto);

        // Assert
        assertEquals("SUCCESS: Aircraft added", result);
        verify(client).send("ADD_AIRCRAFT,CS-TPA,10,20,150,2020-01-01,787,Boeing,GEnx,GE,Portugal");
    }

    @Test
    public void ensureDecommissionAircraftSendsCorrectCommand() throws IOException {
        // Arrange
        when(client.receive()).thenReturn("SUCCESS: Decommissioned");

        // Act
        String result = controller.decommissionAircraft("CS-TPA");

        // Assert
        assertEquals("SUCCESS: Decommissioned", result);
        verify(client).send("DECOMMISSION_AIRCRAFT,CS-TPA");
    }

    @Test
    public void ensureGetAircraftModelsSendsCorrectCommand() throws IOException {
        // Arrange
        List<String> list = Arrays.asList("M1", "M2");
        when(client.receiveList("MODEL_LIST_START", "MODEL_LIST_END")).thenReturn(list);

        // Act
        List<String> result = controller.getAircraftModels();

        // Assert
        assertEquals(list, result);
        verify(client).send("LIST_AIRCRAFT_MODELS");
    }

    @Test
    public void ensureGetManufacturersSendsCorrectCommand() throws IOException {
        // Arrange
        List<String> list = Arrays.asList("B", "A");
        when(client.receiveList("MANUFACTURER_LIST_START", "MANUFACTURER_LIST_END")).thenReturn(list);

        // Act
        List<String> result = controller.getManufacturers();

        // Assert
        assertEquals(list, result);
        verify(client).send("LIST_MANUFACTURERS");
    }

    @Test
    public void ensureGetCountriesSendsCorrectCommand() throws IOException {
        // Arrange
        List<String> list = Arrays.asList("PT", "ES");
        when(client.receiveList("COUNTRY_LIST_START", "COUNTRY_LIST_END")).thenReturn(list);

        // Act
        List<String> result = controller.getCountries();

        // Assert
        assertEquals(list, result);
        verify(client).send("LIST_COUNTRIES");
    }

    @Test
    public void ensureGetEngineModelsSendsCorrectCommand() throws IOException {
        // Arrange
        List<String> list = Arrays.asList("E1", "E2");
        when(client.receiveList("ENGINE_LIST_START", "ENGINE_LIST_END")).thenReturn(list);

        // Act
        List<String> result = controller.getEngineModels(123L);

        // Assert
        assertEquals(list, result);
        verify(client).send("LIST_ENGINE_MODELS,123");
    }

    @Test
    public void ensureListAircraftFleetSendsCorrectCommandWithFilter() throws IOException {
        // Arrange
        List<String> list = Arrays.asList("A1", "A2");
        when(client.receiveList("FLEET_LIST_START", "FLEET_LIST_END")).thenReturn(list);

        // Act
        List<String> result = controller.listAircraftFleet("MODEL", "Boeing 737");

        // Assert
        assertEquals(list, result);
        verify(client).send("LIST_FLEET,MODEL,Boeing 737");
    }

    @Test
    public void ensureListAircraftFleetNoArgsSendsAllFilter() throws IOException {
        // Arrange
        List<String> list = Arrays.asList("A1", "A2");
        when(client.receiveList("FLEET_LIST_START", "FLEET_LIST_END")).thenReturn(list);

        // Act
        List<String> result = controller.listAircraftFleet();

        // Assert
        assertEquals(list, result);
        verify(client).send("LIST_FLEET,ALL");
    }
}
